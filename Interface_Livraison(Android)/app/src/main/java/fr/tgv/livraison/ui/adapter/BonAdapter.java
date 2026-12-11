package fr.tgv.livraison.ui.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.widget.TextViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import fr.tgv.livraison.R;
import fr.tgv.livraison.donnees.Colis;
import fr.tgv.livraison.donnees.DonneesExemple;

/** Bons de livraison de la tournée (item_bon) : un bon par colis, dans l'ordre de la boucle. */
public class BonAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface Ecouteur {
        void onBon(Colis colis);
    }

    private final List<Colis> boucle;
    private final Ecouteur ecouteur;

    public BonAdapter(List<Colis> boucle, Ecouteur ecouteur) {
        this.boucle = boucle;
        this.ecouteur = ecouteur;
    }

    @Override
    public int getItemCount() {
        return boucle.size();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_bon, parent, false);
        return new RecyclerView.ViewHolder(v) { };
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Colis c = boucle.get(position);
        DonneesExemple d = DonneesExemple.get();
        View v = holder.itemView;
        Context ctx = v.getContext();

        ((TextView) v.findViewById(R.id.tvNumeroBon)).setText(c.numeroBon);
        boolean prochain = d.etat == DonneesExemple.Etat.EN_COURS && c == d.prochainColis();
        ((TextView) v.findViewById(R.id.tvInfoBon)).setText(c.client.nomComplet() + " · " + c.id
                + (prochain ? " · " + ctx.getString(R.string.prochain_arret) : ""));

        TextView tvStatut = v.findViewById(R.id.tvStatutBon);
        TextView tvEnvoi = v.findViewById(R.id.tvEnvoiBon);
        tvEnvoi.setVisibility(View.GONE);
        if (c.resultat == Colis.Resultat.LIVRE) {
            statut(tvStatut, R.string.statut_signe, R.color.vert_statut, R.color.vert_statut_fond);
            boolean envoye = c.envoi == Colis.Envoi.ENVOYE;
            int couleurEnvoi = ContextCompat.getColor(ctx, envoye ? R.color.vert_statut : R.color.orange_texte);
            tvEnvoi.setVisibility(View.VISIBLE);
            tvEnvoi.setText(envoye ? R.string.statut_envoye : R.string.statut_envoi_attente);
            tvEnvoi.setTextColor(couleurEnvoi);
            tvEnvoi.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    envoye ? R.drawable.ic_envoi : R.drawable.ic_hors_ligne, 0, 0, 0);
            TextViewCompat.setCompoundDrawableTintList(tvEnvoi, ColorStateList.valueOf(couleurEnvoi));
        } else if (c.resultat == Colis.Resultat.NON_LIVRE) {
            statut(tvStatut, R.string.statut_non_livre, R.color.rouge_erreur, R.color.rouge_fond);
        } else if (prochain) {
            statut(tvStatut, R.string.statut_a_signer, R.color.orange_texte, R.color.orange_clair);
        } else {
            statut(tvStatut, R.string.statut_a_venir, R.color.gris_statut, R.color.gris_statut_fond);
        }
        v.setOnClickListener(x -> ecouteur.onBon(c));
    }

    private static void statut(TextView tv, int texte, int couleur, int fond) {
        Context ctx = tv.getContext();
        tv.setText(texte);
        tv.setTextColor(ContextCompat.getColor(ctx, couleur));
        tv.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(ctx, fond)));
    }
}
