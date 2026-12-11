package fr.tgv.livraison.ui.fragment;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import fr.tgv.livraison.R;
import fr.tgv.livraison.donnees.DonneesExemple;
import fr.tgv.livraison.ui.MainActivity;
import fr.tgv.livraison.ui.adapter.ArretAdapter;

/**
 * Fin de tournée : compteurs, ordre des points de livraison et retour à l'atelier, communiqués
 * à l'atelier (annexe 2.3 précision 4). TODO : envoi du récapitulatif à l'API.
 */
public class FinTourneeFragment extends Fragment {

    public FinTourneeFragment() {
        super(R.layout.fragment_fin_tournee);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        DonneesExemple d = DonneesExemple.get();
        int aLivrer = d.boucle().size() - d.nbTraites();

        ((TextView) view.findViewById(R.id.tvNomTourneeFin)).setText(d.nomTournee);
        ((TextView) view.findViewById(R.id.tvNbLivres)).setText(String.valueOf(d.nbLivres()));
        // Les colis jamais présentés au client sont aussi rapportés à l'atelier
        ((TextView) view.findViewById(R.id.tvNbNonLivres)).setText(String.valueOf(d.nbNonLivres() + aLivrer));
        ((TextView) view.findViewById(R.id.tvNbBonsAttente)).setText(String.valueOf(d.nbBonsEnAttente()));
        view.findViewById(R.id.bandeauBonsAttente)
                .setVisibility(d.nbBonsEnAttente() > 0 ? View.VISIBLE : View.GONE);

        RecyclerView rv = view.findViewById(R.id.rvOrdrePoints);
        rv.setAdapter(new ArretAdapter(d.boucle(), true, null));

        view.findViewById(R.id.btnConfirmerFinTournee).setOnClickListener(v ->
                MainActivity.avertissementJour(requireContext(), () -> {
                    d.etat = DonneesExemple.Etat.TERMINEE;
                    Toast.makeText(requireContext(), R.string.recapitulatif_envoye, Toast.LENGTH_LONG).show();
                    ((MainActivity) requireActivity()).afficherOnglet(R.id.nav_tournee);
                }));
    }
}
