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

/** Ordre de chargement (item_chargement) : 1 = chargé en premier, en bas de la pile. */
public class ChargementAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private final List<Colis> chargement;
    private final List<Colis> boucle;

    public ChargementAdapter(List<Colis> boucle) {
        this.boucle = boucle;
        this.chargement = DonneesExemple.ordreChargement(boucle);
    }

    @Override
    public int getItemCount() {
        return chargement.size();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chargement, parent, false);
        return new RecyclerView.ViewHolder(v) { };
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Colis c = chargement.get(position);
        View v = holder.itemView;
        ((TextView) v.findViewById(R.id.tvOrdreChargement)).setText(String.valueOf(position + 1));
        ((TextView) v.findViewById(R.id.tvIdColisChargement)).setText(c.id);
        ((TextView) v.findViewById(R.id.tvClientChargement)).setText(
                c.client.nomComplet() + " · arrêt " + (boucle.indexOf(c) + 1));
        ((TextView) v.findViewById(R.id.tvPoidsChargement)).setText(DonneesExemple.poids(c.poids()));
    }
}
