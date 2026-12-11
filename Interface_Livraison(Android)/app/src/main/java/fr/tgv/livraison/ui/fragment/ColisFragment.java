package fr.tgv.livraison.ui.fragment;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import fr.tgv.livraison.R;
import fr.tgv.livraison.donnees.Colis;
import fr.tgv.livraison.donnees.DonneesExemple;
import fr.tgv.livraison.ui.MainActivity;
import fr.tgv.livraison.ui.adapter.ColisAdapter;

/**
 * Écran « Colis » : colis à charger, dans l'ordre de chargement (masse décroissante).
 * Données : DonneesExemple (TODO : API).
 */
public class ColisFragment extends Fragment {

    public ColisFragment() {
        super(R.layout.fragment_colis);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        DonneesExemple d = DonneesExemple.get();
        List<Colis> chargement = DonneesExemple.ordreChargement(d.boucle());

        double total = 0;
        Set<String> clients = new HashSet<>();
        for (Colis c : chargement) {
            total += c.poids();
            clients.add(c.client.nomComplet());
        }
        ((TextView) view.findViewById(R.id.tvNbColis)).setText(
                DonneesExemple.pluriel(chargement.size(), "colis", "colis"));
        ((TextView) view.findViewById(R.id.tvPoidsTotal)).setText(getString(R.string.poids_total,
                DonneesExemple.poids(total), DonneesExemple.pluriel(clients.size(), "client", "clients")));

        RecyclerView rv = view.findViewById(R.id.rvColis);
        rv.setAdapter(new ColisAdapter(chargement,
                c -> ((MainActivity) requireActivity()).ouvrir(DetailColisFragment.nouveau(c.id))));
    }
}
