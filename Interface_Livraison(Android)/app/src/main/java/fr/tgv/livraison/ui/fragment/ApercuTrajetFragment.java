package fr.tgv.livraison.ui.fragment;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayout;

import org.osmdroid.views.MapView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import fr.tgv.livraison.R;
import fr.tgv.livraison.donnees.Colis;
import fr.tgv.livraison.donnees.DonneesExemple;
import fr.tgv.livraison.donnees.DonneesExemple.Algo;
import fr.tgv.livraison.ui.CarteTrajet;
import fr.tgv.livraison.ui.MainActivity;
import fr.tgv.livraison.ui.adapter.ArretAdapter;
import fr.tgv.livraison.ui.adapter.ChargementAdapter;

/**
 * Aperçu du trajet choisi avant validation : étapes de livraison sur la carte, ordre de
 * chargement (cahier des charges 2.2.1). « Valider ce trajet » enregistre la boucle
 * (TODO : envoi à l'API) et revient à l'écran Tournée.
 */
public class ApercuTrajetFragment extends Fragment {

    // Trajet proposé par BoucleFragment (données d'exemple en mémoire)
    private static List<Colis> boucleProposee = new ArrayList<>();
    private static Algo algoPropose = Algo.MANUELLE;
    private static double tempsCalculPropose;

    private MapView carte;

    public ApercuTrajetFragment() {
        super(R.layout.fragment_apercu_trajet);
    }

    public static void proposer(List<Colis> boucle, Algo algo, double tempsCalcul) {
        boucleProposee = new ArrayList<>(boucle);
        algoPropose = algo;
        tempsCalculPropose = tempsCalcul;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        DonneesExemple d = DonneesExemple.get();
        List<Colis> boucle = boucleProposee;

        String algo = algoPropose.libelle;
        if (algoPropose != Algo.MANUELLE) {
            algo += String.format(Locale.FRANCE, " · calculé en %.2f s", tempsCalculPropose);
        }
        ((TextView) view.findViewById(R.id.tvAlgoApercu)).setText(algo);
        ((TextView) view.findViewById(R.id.tvDistanceApercu)).setText(DonneesExemple.km(d.distanceKm(boucle)));
        ((TextView) view.findViewById(R.id.tvDureeApercu)).setText(DonneesExemple.duree(d.dureeMinutes(boucle)));
        ((TextView) view.findViewById(R.id.tvArretsApercu)).setText(String.valueOf(boucle.size()));

        carte = view.findViewById(R.id.mapApercu);
        CarteTrajet.initialiser(carte);
        CarteTrajet.afficher(carte, boucle, false);

        RecyclerView rv = view.findViewById(R.id.rvApercu);
        TextView tvAide = view.findViewById(R.id.tvAideApercu);
        ArretAdapter itineraire = new ArretAdapter(boucle, false, null);
        ChargementAdapter chargement = new ChargementAdapter(boucle);
        rv.setAdapter(itineraire);
        tvAide.setText(R.string.apercu_aide_itineraire);
        ((TabLayout) view.findViewById(R.id.tabOngletsApercu)).addOnTabSelectedListener(
                new TabLayout.OnTabSelectedListener() {
                    @Override
                    public void onTabSelected(TabLayout.Tab tab) {
                        boolean onglet = tab.getPosition() == 1;
                        rv.setAdapter(onglet ? chargement : itineraire);
                        tvAide.setText(onglet ? R.string.chargement_aide : R.string.apercu_aide_itineraire);
                    }

                    @Override
                    public void onTabUnselected(TabLayout.Tab tab) {
                    }

                    @Override
                    public void onTabReselected(TabLayout.Tab tab) {
                    }
                });

        view.findViewById(R.id.btnModifierTrajet).setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());
        view.findViewById(R.id.btnValiderTrajet).setOnClickListener(v -> {
            d.validerBoucle(boucle, algoPropose);
            Toast.makeText(requireContext(), R.string.boucle_validee, Toast.LENGTH_SHORT).show();
            ((MainActivity) requireActivity()).afficherOnglet(R.id.nav_tournee);
        });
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
