package fr.tgv.livraison.ui.fragment;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import fr.tgv.livraison.R;
import fr.tgv.livraison.donnees.Colis;
import fr.tgv.livraison.donnees.DonneesExemple;
import fr.tgv.livraison.donnees.DonneesExemple.Algo;
import fr.tgv.livraison.ui.MainActivity;
import fr.tgv.livraison.ui.adapter.BoucleManuelleAdapter;

/**
 * Choix du trajet (cahier des charges 2.2.1 et 2.3) :
 * - Manuelle : boucle proposée selon le poids, le chauffeur permute les colis de même poids ;
 * - Optimisée : choix de l'algorithme (exact, exact bibliothèque, approché) avec estimation de
 *   la difficulté, puis calcul « sur le serveur ».
 * « Voir le trajet » ouvre l'aperçu (carte + ordre de chargement) avant validation.
 * Démonstration : le calcul est simulé localement (TODO : requête Volley vers l'API).
 */
public class BoucleFragment extends Fragment {

    private static final long DUREE_CALCUL_SIMULE_MS = 1200;
    // Clés de sauvegarde de l'état (changement d'orientation portrait / paysage)
    private static final String ETAT_BOUCLE = "boucleManuelle";
    private static final String ETAT_ALGO = "algo";
    private static final String ETAT_RESULTAT = "resultat";
    private static final String ETAT_TEMPS = "tempsCalcul";
    private static final String ETAT_MODE_MANUEL = "modeManuel";
    private static final String ETAT_CALCUL_EN_COURS = "calculEnCours";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private List<Colis> boucleManuelle;
    private Algo algoChoisi = Algo.APPROCHEE;
    private List<Colis> resultat;
    private double tempsCalcul;
    private boolean modeManuel;
    private boolean calculEnCours;

    private MaterialCardView carteExact;
    private MaterialCardView carteBibliotheque;
    private MaterialCardView carteApproche;
    private View carteResultat;
    private View groupeCalcul;
    private MaterialButton btnCalculer;

    public BoucleFragment() {
        super(R.layout.fragment_boucle);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Rotation de l'écran : le fragment est recréé, on restaure les choix du chauffeur
        if (savedInstanceState != null && savedInstanceState.containsKey(ETAT_BOUCLE)) {
            boucleManuelle = colisDepuisIds(savedInstanceState.getStringArrayList(ETAT_BOUCLE));
            resultat = savedInstanceState.containsKey(ETAT_RESULTAT)
                    ? colisDepuisIds(savedInstanceState.getStringArrayList(ETAT_RESULTAT)) : null;
            algoChoisi = Algo.valueOf(savedInstanceState.getString(ETAT_ALGO));
            tempsCalcul = savedInstanceState.getDouble(ETAT_TEMPS);
            modeManuel = savedInstanceState.getBoolean(ETAT_MODE_MANUEL);
            calculEnCours = savedInstanceState.getBoolean(ETAT_CALCUL_EN_COURS);
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (boucleManuelle == null) {
            return;
        }
        outState.putStringArrayList(ETAT_BOUCLE, idsDesColis(boucleManuelle));
        if (resultat != null) {
            outState.putStringArrayList(ETAT_RESULTAT, idsDesColis(resultat));
        }
        outState.putString(ETAT_ALGO, algoChoisi.name());
        outState.putDouble(ETAT_TEMPS, tempsCalcul);
        outState.putBoolean(ETAT_MODE_MANUEL, modeManuel);
        outState.putBoolean(ETAT_CALCUL_EN_COURS, calculEnCours);
    }

    private static ArrayList<String> idsDesColis(List<Colis> colis) {
        ArrayList<String> ids = new ArrayList<>();
        for (Colis c : colis) {
            ids.add(c.id);
        }
        return ids;
    }

    private static List<Colis> colisDepuisIds(List<String> ids) {
        List<Colis> colis = new ArrayList<>();
        for (String id : ids) {
            colis.add(DonneesExemple.get().colisParId(id));
        }
        return colis;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        DonneesExemple d = DonneesExemple.get();

        // L'état (ordre manuel, algorithme, résultat) est conservé au retour de l'aperçu
        if (boucleManuelle == null) {
            boucleManuelle = d.algo == Algo.MANUELLE ? new ArrayList<>(d.boucle()) : d.boucleParPoids();
            algoChoisi = d.algo == Algo.MANUELLE ? Algo.APPROCHEE : d.algo;
            modeManuel = d.algo == Algo.MANUELLE;
        }

        // ----- Mode manuel
        TextView tvDistanceManuelle = view.findViewById(R.id.tvDistanceManuelle);
        Runnable majDistance = () -> tvDistanceManuelle.setText(
                getString(R.string.distance_estimee, DonneesExemple.km(d.distanceKm(boucleManuelle))));
        BoucleManuelleAdapter adapter = new BoucleManuelleAdapter(boucleManuelle, majDistance::run);
        RecyclerView rv = view.findViewById(R.id.rvBoucleManuelle);
        adapter.attacher(rv);
        majDistance.run();
        view.findViewById(R.id.btnReinitialiserBoucle).setOnClickListener(v -> {
            boucleManuelle.clear();
            boucleManuelle.addAll(d.boucleParPoids());
            adapter.notifyItemRangeChanged(0, boucleManuelle.size());
            majDistance.run();
        });

        // ----- Mode optimisé : taille du problème (m colis pour n clients) et difficulté
        Set<String> clients = new HashSet<>();
        for (Colis c : d.colis) {
            clients.add(c.client.nomComplet());
        }
        int m = d.colis.size();
        ((TextView) view.findViewById(R.id.tvTailleProbleme)).setText(
                getString(R.string.taille_probleme, m, clients.size()));
        // Estimations fournies par le serveur selon m (valeurs d'exemple)
        texte(view, R.id.tvTempsAlgoExact, getString(R.string.temps_estime, "~ 0,5 s"));
        texte(view, R.id.tvDifficulteAlgoExact, getString(R.string.difficulte_moyenne));
        texte(view, R.id.tvTempsAlgoBibliotheque, getString(R.string.temps_estime, "~ 0,2 s"));
        texte(view, R.id.tvDifficulteAlgoBibliotheque, getString(R.string.difficulte_faible));
        texte(view, R.id.tvTempsAlgoApproche, getString(R.string.temps_estime, "< 0,1 s"));
        texte(view, R.id.tvDifficulteAlgoApproche, getString(R.string.difficulte_tres_faible));

        carteExact = view.findViewById(R.id.carteAlgoExact);
        carteBibliotheque = view.findViewById(R.id.carteAlgoBibliotheque);
        carteApproche = view.findViewById(R.id.carteAlgoApproche);
        carteExact.setOnClickListener(v -> choisir(Algo.EXACTE));
        carteBibliotheque.setOnClickListener(v -> choisir(Algo.EXACTE_BIBLIOTHEQUE));
        carteApproche.setOnClickListener(v -> choisir(Algo.APPROCHEE));

        carteResultat = view.findViewById(R.id.carteResultat);
        groupeCalcul = view.findViewById(R.id.groupeCalculEnCours);
        btnCalculer = view.findViewById(R.id.btnCalculer);
        btnCalculer.setOnClickListener(v -> calculer(view));
        cocher(algoChoisi);
        if (calculEnCours) {
            calculer(view); // calcul interrompu par une rotation : on le relance
        } else if (resultat != null) {
            afficherResultat(view);
        }

        // ----- Bascule Manuelle / Optimisée
        View groupeManuel = view.findViewById(R.id.groupeManuel);
        View groupeOptimise = view.findViewById(R.id.groupeOptimise);
        MaterialButtonToggleGroup toggle = view.findViewById(R.id.toggleModeBoucle);
        toggle.addOnButtonCheckedListener((g, id, coche) -> {
            if (!coche) {
                return;
            }
            modeManuel = id == R.id.btnModeManuel;
            groupeManuel.setVisibility(modeManuel ? View.VISIBLE : View.GONE);
            groupeOptimise.setVisibility(modeManuel ? View.GONE : View.VISIBLE);
        });
        boolean manuelInitial = modeManuel;
        toggle.check(manuelInitial ? R.id.btnModeManuel : R.id.btnModeOptimise);
        groupeManuel.setVisibility(manuelInitial ? View.VISIBLE : View.GONE);
        groupeOptimise.setVisibility(manuelInitial ? View.GONE : View.VISIBLE);

        // ----- Voir le trajet (aperçu avant validation)
        MaterialButton btnValider = view.findViewById(R.id.btnValiderBoucle);
        btnValider.setText(R.string.btn_voir_trajet);
        btnValider.setOnClickListener(v -> {
            boolean manuel = modeManuel;
            if (!manuel && resultat == null) {
                Toast.makeText(requireContext(), R.string.lancer_calcul_avant, Toast.LENGTH_SHORT).show();
                return;
            }
            ApercuTrajetFragment.proposer(manuel ? boucleManuelle : resultat,
                    manuel ? Algo.MANUELLE : algoChoisi, manuel ? 0 : tempsCalcul);
            ((MainActivity) requireActivity()).ouvrir(new ApercuTrajetFragment());
        });
    }

    /** Sélection exclusive d'un algorithme : le résultat précédent n'est plus valable. */
    private void choisir(Algo algo) {
        if (algo != algoChoisi) {
            resultat = null;
            carteResultat.setVisibility(View.GONE);
        }
        algoChoisi = algo;
        cocher(algo);
    }

    private void cocher(Algo algo) {
        carteExact.setChecked(algo == Algo.EXACTE);
        carteBibliotheque.setChecked(algo == Algo.EXACTE_BIBLIOTHEQUE);
        carteApproche.setChecked(algo == Algo.APPROCHEE);
    }

    /** Simule l'appel à l'API : indicateur de calcul, puis résultat. */
    private void calculer(View view) {
        DonneesExemple d = DonneesExemple.get();
        calculEnCours = true;
        btnCalculer.setEnabled(false);
        carteResultat.setVisibility(View.GONE);
        groupeCalcul.setVisibility(View.VISIBLE);
        handler.postDelayed(() -> {
            if (getView() == null) {
                return;
            }
            calculEnCours = false;
            resultat = d.boucleOptimisee(algoChoisi);
            tempsCalcul = algoChoisi == Algo.EXACTE ? 0.4 : algoChoisi == Algo.EXACTE_BIBLIOTHEQUE ? 0.2 : 0.05;
            groupeCalcul.setVisibility(View.GONE);
            btnCalculer.setEnabled(true);
            afficherResultat(view);
        }, DUREE_CALCUL_SIMULE_MS);
    }

    private void afficherResultat(View view) {
        DonneesExemple d = DonneesExemple.get();
        carteResultat.setVisibility(View.VISIBLE);
        double distance = d.distanceKm(resultat);
        double gain = d.distanceKm(d.boucleParPoids()) - distance;
        texte(view, R.id.tvResultatDistance, DonneesExemple.km(distance));
        texte(view, R.id.tvResultatDuree, DonneesExemple.duree(d.dureeMinutes(resultat)));
        texte(view, R.id.tvResultatTempsCalcul, String.format(Locale.FRANCE, "%.2f s", tempsCalcul));
        texte(view, R.id.tvResultatGain, gain >= 0.5
                ? getString(R.string.gain_estime, DonneesExemple.km(gain))
                : getString(R.string.gain_nul));
    }

    private static void texte(View racine, int id, String texte) {
        ((TextView) racine.findViewById(id)).setText(texte);
    }

    @Override
    public void onDestroyView() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroyView();
    }
}
