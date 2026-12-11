package fr.tgv.livraison.ui.fragment;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.tabs.TabLayout;

import org.osmdroid.views.MapView;

import java.util.List;
import java.util.Locale;

import fr.tgv.livraison.R;
import fr.tgv.livraison.donnees.Colis;
import fr.tgv.livraison.donnees.DonneesExemple;
import fr.tgv.livraison.ui.CarteTrajet;
import fr.tgv.livraison.ui.MainActivity;
import fr.tgv.livraison.ui.adapter.ArretAdapter;
import fr.tgv.livraison.ui.adapter.ChargementAdapter;

/**
 * Écran « Tournée » : résumé, carte OpenStreetMap avec les points de livraison de la boucle
 * validée, onglets Itinéraire / Chargement.
 * Avant le départ : « Saisir la boucle » ouvre le choix du trajet, « Démarrer la tournée »
 * affiche l'avertissement du jeudi. Pendant la tournée : « Terminer la tournée ».
 * Données : DonneesExemple (TODO : tournée chargée depuis l'API).
 */
public class TourneeFragment extends Fragment {

    private static final String ETAT_ONGLET = "onglet";

    private MapView carte;
    /** Onglet affiché (0 = Itinéraire, 1 = Chargement), conservé lors d'une rotation. */
    private int onglet;

    public TourneeFragment() {
        super(R.layout.fragment_tournee);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            onglet = savedInstanceState.getInt(ETAT_ONGLET);
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(ETAT_ONGLET, onglet);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        DonneesExemple d = DonneesExemple.get();
        List<Colis> boucle = d.boucle();
        boolean enCours = d.etat == DonneesExemple.Etat.EN_COURS;

        // Résumé
        ((TextView) view.findViewById(R.id.tvEnCours)).setText(enCours
                ? R.string.tournee_en_cours
                : d.etat == DonneesExemple.Etat.TERMINEE ? R.string.tournee_terminee : R.string.tournee_prevue);
        ((TextView) view.findViewById(R.id.tvNomTournee)).setText(d.nomTournee);
        ((TextView) view.findViewById(R.id.tvNbArrets)).setText(
                DonneesExemple.pluriel(boucle.size(), "arrêt", "arrêts"));
        ((TextView) view.findViewById(R.id.tvDistance)).setText(DonneesExemple.km(d.distanceKm(boucle)));
        ((TextView) view.findViewById(R.id.tvDuree)).setText(DonneesExemple.duree(d.dureeMinutes(boucle)));
        int traites = d.nbTraites();
        int pourcentage = boucle.isEmpty() ? 0 : traites * 100 / boucle.size();
        ((TextView) view.findViewById(R.id.tvProgression)).setText(
                getString(R.string.progression, traites, boucle.size()));
        ((TextView) view.findViewById(R.id.tvPourcentage)).setText(
                String.format(Locale.FRANCE, "%d%%", pourcentage));
        ((LinearProgressIndicator) view.findViewById(R.id.progressTournee)).setProgress(pourcentage);
        ((TextView) view.findViewById(R.id.tvAlgoUtilise)).setText(d.algo.libelle);

        // Carte : points de livraison dans l'ordre de la boucle validée
        carte = view.findViewById(R.id.mapTournee);
        CarteTrajet.initialiser(carte);
        CarteTrajet.afficher(carte, boucle, true);
        view.findViewById(R.id.fabMaPosition).setOnClickListener(v -> {
            // Démonstration : position simulée sur le prochain arrêt (MyLocationNewOverlay à brancher)
            Colis prochain = d.prochainColis();
            carte.getController().animateTo(CarteTrajet.point(
                    prochain != null && enCours ? prochain.client : d.atelier), 13.0, 600L);
        });

        // Onglets Itinéraire / Chargement
        RecyclerView rv = view.findViewById(R.id.rvTournee);
        View bandeauChargement = view.findViewById(R.id.bandeauChargement);
        ArretAdapter itineraire = new ArretAdapter(boucle, true,
                c -> ((MainActivity) requireActivity()).ouvrir(DetailColisFragment.nouveau(c.id)));
        ChargementAdapter chargement = new ChargementAdapter(boucle);
        rv.setAdapter(itineraire);
        TabLayout onglets = view.findViewById(R.id.tabOnglets);
        onglets.addOnTabSelectedListener(
                new TabLayout.OnTabSelectedListener() {
                    @Override
                    public void onTabSelected(TabLayout.Tab tab) {
                        onglet = tab.getPosition();
                        boolean ongletChargement = onglet == 1;
                        rv.setAdapter(ongletChargement ? chargement : itineraire);
                        bandeauChargement.setVisibility(ongletChargement ? View.VISIBLE : View.GONE);
                    }

                    @Override
                    public void onTabUnselected(TabLayout.Tab tab) {
                    }

                    @Override
                    public void onTabReselected(TabLayout.Tab tab) {
                    }
                });
        TabLayout.Tab ongletInitial = onglets.getTabAt(onglet);
        if (onglet != 0 && ongletInitial != null) {
            ongletInitial.select();
        }

        // Boutons
        MaterialButton btnSaisir = view.findViewById(R.id.btnSaisirBoucle);
        MaterialButton btnNavigation = view.findViewById(R.id.btnNavigation);
        btnSaisir.setEnabled(d.etat == DonneesExemple.Etat.PREVUE);
        btnSaisir.setOnClickListener(v -> ((MainActivity) requireActivity()).ouvrir(new BoucleFragment()));
        if (d.etat == DonneesExemple.Etat.PREVUE) {
            btnNavigation.setText(R.string.btn_navigation);
            btnNavigation.setOnClickListener(v -> MainActivity.avertissementJour(requireContext(), () -> {
                d.etat = DonneesExemple.Etat.EN_COURS;
                ((MainActivity) requireActivity()).afficherOnglet(R.id.nav_tournee);
            }));
        } else {
            btnNavigation.setText(R.string.btn_terminer_tournee);
            btnNavigation.setEnabled(enCours);
            btnNavigation.setOnClickListener(v ->
                    ((MainActivity) requireActivity()).ouvrir(new FinTourneeFragment()));
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (carte != null) {
            carte.onResume();
        }
    }

    @Override
    public void onPause() {
        if (carte != null) {
            carte.onPause();
        }
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        carte = null;
        super.onDestroyView();
    }
}
