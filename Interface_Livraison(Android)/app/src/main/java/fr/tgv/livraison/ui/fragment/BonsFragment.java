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
import fr.tgv.livraison.donnees.Colis;
import fr.tgv.livraison.donnees.DonneesExemple;
import fr.tgv.livraison.ui.MainActivity;
import fr.tgv.livraison.ui.adapter.BonAdapter;

/**
 * Écran « Bons » : un bon de livraison par colis, dans l'ordre de la boucle.
 * Toucher un bon à livrer ouvre la signature (tournée démarrée).
 */
public class BonsFragment extends Fragment {

    public BonsFragment() {
        super(R.layout.fragment_bons);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        DonneesExemple d = DonneesExemple.get();
        int aLivrer = d.boucle().size() - d.nbTraites();
        String resume = getString(R.string.resume_bons, d.nbLivres(), aLivrer);
        if (d.nbNonLivres() > 0) {
            resume += " · " + DonneesExemple.pluriel(d.nbNonLivres(), "non livré", "non livrés");
        }
        ((TextView) view.findViewById(R.id.tvResumeBons)).setText(resume);

        RecyclerView rv = view.findViewById(R.id.rvBons);
        rv.setAdapter(new BonAdapter(d.boucle(), c -> {
            if (c.resultat != Colis.Resultat.A_LIVRER) {
                Toast.makeText(requireContext(), c.resultat == Colis.Resultat.LIVRE
                        ? R.string.bon_deja_signe : R.string.bon_non_livre, Toast.LENGTH_SHORT).show();
            } else if (d.etat != DonneesExemple.Etat.EN_COURS) {
                Toast.makeText(requireContext(), R.string.tournee_pas_demarree, Toast.LENGTH_SHORT).show();
            } else {
                ((MainActivity) requireActivity()).ouvrir(SignatureBonFragment.nouveau(c.id));
            }
        }));
    }
}
