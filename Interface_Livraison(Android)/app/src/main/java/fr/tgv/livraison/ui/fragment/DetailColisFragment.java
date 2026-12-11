package fr.tgv.livraison.ui.fragment;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import fr.tgv.livraison.R;
import fr.tgv.livraison.donnees.Colis;
import fr.tgv.livraison.donnees.DonneesExemple;
import fr.tgv.livraison.ui.MainActivity;
import fr.tgv.livraison.ui.adapter.PieceAdapter;

/**
 * Détail d'un colis : position de chargement, client destinataire, pièces emballées
 * (cahier des charges 2.2.1, consultation des pièces à livrer).
 */
public class DetailColisFragment extends Fragment {

    private static final String ARG_COLIS = "colis";

    public DetailColisFragment() {
        super(R.layout.fragment_detail_colis);
    }

    public static DetailColisFragment nouveau(String idColis) {
        DetailColisFragment f = new DetailColisFragment();
        Bundle args = new Bundle();
        args.putString(ARG_COLIS, idColis);
        f.setArguments(args);
        return f;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        DonneesExemple d = DonneesExemple.get();
        Colis c = d.colisParId(requireArguments().getString(ARG_COLIS));
        List<Colis> chargement = DonneesExemple.ordreChargement(d.boucle());
        int position = chargement.indexOf(c) + 1;
        String niveau = position == 1 ? " · bas de la pile"
                : position == chargement.size() ? " · haut de la pile" : "";

        texte(view, R.id.tvIdColisDetail, c.id);
        texte(view, R.id.tvPoidsColisDetail, DonneesExemple.poids(c.poids()) + " · "
                + DonneesExemple.pluriel(c.pieces.size(), "pièce", "pièces") + " · " + c.commande);
        texte(view, R.id.tvPositionChargement, getString(R.string.position_chargement, position) + niveau);
        texte(view, R.id.tvInitialesClient, c.client.initiales());
        texte(view, R.id.tvNomClient, c.client.nomComplet());
        texte(view, R.id.tvAdresseClient, c.client.adresseComplete());
        // La base ne stocke pas de téléphone client : contact et appel masqués
        view.findViewById(R.id.tvContactClient).setVisibility(View.GONE);
        view.findViewById(R.id.tvTelephoneClient).setVisibility(View.GONE);
        view.findViewById(R.id.btnAppelerClient).setVisibility(View.GONE);

        RecyclerView rv = view.findViewById(R.id.rvPieces);
        rv.setAdapter(new PieceAdapter(c.pieces,
                p -> PieceBottomSheet.nouveau(c.id, p.numero).show(getChildFragmentManager(), "piece")));

        view.findViewById(R.id.btnVoirCarte).setOnClickListener(v ->
                ((MainActivity) requireActivity()).afficherOnglet(R.id.nav_tournee));
    }

    private static void texte(View racine, int id, String texte) {
        ((TextView) racine.findViewById(id)).setText(texte);
    }
}
