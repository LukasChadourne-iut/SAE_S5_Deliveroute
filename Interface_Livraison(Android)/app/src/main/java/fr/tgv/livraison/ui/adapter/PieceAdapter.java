package fr.tgv.livraison.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import fr.tgv.livraison.R;
import fr.tgv.livraison.donnees.DonneesExemple;
import fr.tgv.livraison.donnees.Piece;

/** Pièces emballées dans un colis (item_piece). */
public class PieceAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface Ecouteur {
        void onPiece(Piece piece);
    }

    private final List<Piece> pieces;
    private final Ecouteur ecouteur;

    public PieceAdapter(List<Piece> pieces, Ecouteur ecouteur) {
        this.pieces = pieces;
        this.ecouteur = ecouteur;
    }

    @Override
    public int getItemCount() {
        return pieces.size();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_piece, parent, false);
        return new RecyclerView.ViewHolder(v) { };
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Piece p = pieces.get(position);
        View v = holder.itemView;
        ((TextView) v.findViewById(R.id.tvNumeroPiece)).setText(p.numero + " · " + p.designation);
        ((TextView) v.findViewById(R.id.tvPoidsPiece)).setText(
                DonneesExemple.poids(p.poids) + " · " + p.commande);
        ((TextView) v.findViewById(R.id.tvEtatPiece)).setText(p.libelleEtat());
        v.setOnClickListener(x -> ecouteur.onPiece(p));
    }
}
