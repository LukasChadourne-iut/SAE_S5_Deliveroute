package fr.tgv.livraison.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import fr.tgv.livraison.R;
import fr.tgv.livraison.donnees.Colis;
import fr.tgv.livraison.donnees.DonneesExemple;

/** Liste des colis (item_colis), dans l'ordre fourni. */
public class ColisAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface Ecouteur {
        void onColis(Colis colis);
    }

    private final List<Colis> colis;
    private final Ecouteur ecouteur;

    public ColisAdapter(List<Colis> colis, Ecouteur ecouteur) {
        this.colis = colis;
        this.ecouteur = ecouteur;
    }

    @Override
    public int getItemCount() {
        return colis.size();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_colis, parent, false);
        return new RecyclerView.ViewHolder(v) { };
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Colis c = colis.get(position);
        View v = holder.itemView;
        ((TextView) v.findViewById(R.id.tvOrdreColis)).setText(String.valueOf(position + 1));
        ((TextView) v.findViewById(R.id.tvIdColis)).setText(c.id);
        ((TextView) v.findViewById(R.id.tvClientColis)).setText(c.client.nomComplet() + " · " + c.client.ville);
        ((TextView) v.findViewById(R.id.tvPoidsColis)).setText(DonneesExemple.poids(c.poids()));
        ((TextView) v.findViewById(R.id.tvNbPieces)).setText(
                DonneesExemple.pluriel(c.pieces.size(), "pièce", "pièces"));
        v.findViewById(R.id.separateurColis)
                .setVisibility(position == colis.size() - 1 ? View.GONE : View.VISIBLE);
        View ligne = v.findViewById(R.id.ligneColis);
        ligne.setOnClickListener(ecouteur == null ? null : x -> ecouteur.onColis(c));
        ligne.setClickable(ecouteur != null);
    }
}
