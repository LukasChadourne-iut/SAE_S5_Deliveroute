package fr.tgv.livraison.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import fr.tgv.livraison.R;
import fr.tgv.livraison.donnees.Colis;
import fr.tgv.livraison.donnees.DonneesExemple;
import fr.tgv.livraison.donnees.Piece;

/** Fiche d'une pièce : caractéristiques et client associé (bottom_sheet_piece). */
public class PieceBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_COLIS = "colis";
    private static final String ARG_PIECE = "piece";

    public static PieceBottomSheet nouveau(String idColis, String numeroPiece) {
        PieceBottomSheet f = new PieceBottomSheet();
        Bundle args = new Bundle();
        args.putString(ARG_COLIS, idColis);
        args.putString(ARG_PIECE, numeroPiece);
        f.setArguments(args);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_piece, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Colis c = DonneesExemple.get().colisParId(requireArguments().getString(ARG_COLIS));
        String numero = requireArguments().getString(ARG_PIECE);
        Piece p = c.pieces.get(0);
        for (Piece x : c.pieces) {
            if (x.numero.equals(numero)) {
                p = x;
            }
        }
        texte(view, R.id.tvNumeroPieceFiche, p.numero + " · " + p.designation);
        texte(view, R.id.tvEtatPieceFiche, p.libelleEtat() + " le " + p.dateFabrication);
        texte(view, R.id.tvPoidsPieceFiche, DonneesExemple.poids(p.poids));
        texte(view, R.id.tvCommandePieceFiche, p.commande);
        texte(view, R.id.tvDatePieceFiche, c.datePrevue);
        texte(view, R.id.tvColisPieceFiche, c.id);
        texte(view, R.id.tvClientPieceFiche, c.client.nomComplet());
        view.findViewById(R.id.tvContactPieceFiche).setVisibility(View.GONE);
        texte(view, R.id.tvAdressePieceFiche, c.client.adresseComplete());
    }

    private static void texte(View racine, int id, String texte) {
        ((TextView) racine.findViewById(id)).setText(texte);
    }
}
