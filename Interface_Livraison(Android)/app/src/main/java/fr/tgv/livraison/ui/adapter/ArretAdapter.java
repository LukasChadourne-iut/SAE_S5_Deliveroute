package fr.tgv.livraison.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.List;

import fr.tgv.livraison.R;
import fr.tgv.livraison.donnees.Colis;
import fr.tgv.livraison.donnees.DonneesExemple;

/**
 * Boucle de livraison (onglet Itinéraire, aperçu du trajet, fin de tournée) :
 * un item_arret par colis, puis item_retour_atelier.
 */
public class ArretAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface Ecouteur {
        void onArret(Colis colis);
    }

    private static final int TYPE_ARRET = 0;
    private static final int TYPE_RETOUR = 1;

    private final List<Colis> ordre;
    private final boolean suivi;
    private final Ecouteur ecouteur;

    /**
     * @param suivi true pendant la tournée : arrêts livrés, prochain arrêt, colis non livrés.
     */
    public ArretAdapter(List<Colis> ordre, boolean suivi, Ecouteur ecouteur) {
        this.ordre = ordre;
        this.suivi = suivi;
        this.ecouteur = ecouteur;
    }

    @Override
    public int getItemCount() {
        return ordre.size() + 1;
    }

    @Override
    public int getItemViewType(int position) {
        return position < ordre.size() ? TYPE_ARRET : TYPE_RETOUR;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = viewType == TYPE_ARRET ? R.layout.item_arret : R.layout.item_retour_atelier;
        View v = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
        return new RecyclerView.ViewHolder(v) { };
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        DonneesExemple d = DonneesExemple.get();
        View v = holder.itemView;
        if (position == ordre.size()) {
            ((TextView) v.findViewById(R.id.tvHeureRetour)).setText(d.heurePrevue(ordre, ordre.size()));
            int nonLivres = suivi ? d.nbNonLivres() : 0;
            ((TextView) v.findViewById(R.id.tvDetailRetour)).setText(nonLivres > 0
                    ? R.string.retour_atelier_detail : R.string.retour_atelier_fin);
            TextView tvColisRetour = v.findViewById(R.id.tvColisRetour);
            tvColisRetour.setVisibility(nonLivres > 0 ? View.VISIBLE : View.GONE);
            tvColisRetour.setText(DonneesExemple.pluriel(nonLivres, "non livré", "non livrés"));
            return;
        }

        Colis c = ordre.get(position);
        TextView tvNumero = v.findViewById(R.id.tvNumeroArret);
        TextView tvHeure = v.findViewById(R.id.tvHeureArret);
        MaterialCardView carte = v.findViewById(R.id.carteArret);
        View coche = v.findViewById(R.id.ivCocheArret);
        View badgeProchain = v.findViewById(R.id.tvProchainArret);

        ((TextView) v.findViewById(R.id.tvEntreprise)).setText(c.client.nomComplet());
        ((TextView) v.findViewById(R.id.tvAdresseArret)).setText(c.client.adresseCourte());
        ((TextView) v.findViewById(R.id.tvColisArret)).setText(
                c.id + " · " + DonneesExemple.pluriel(c.pieces.size(), "pièce", "pièces")
                        + " · " + DonneesExemple.poids(c.poids()));

        // État par défaut : arrêt à venir
        tvNumero.setText(String.valueOf(position + 1));
        tvNumero.setBackgroundResource(R.drawable.bg_arret_a_venir);
        tvNumero.setTextColor(couleur(v, R.color.arret_texte));
        coche.setVisibility(View.GONE);
        badgeProchain.setVisibility(View.GONE);
        carte.setStrokeColor(couleur(v, R.color.gris_bordure));
        tvHeure.setTextColor(couleur(v, R.color.texte_secondaire));
        tvHeure.setText(v.getContext().getString(R.string.heure_prevue, d.heurePrevue(ordre, position)));

        if (suivi && c.resultat == Colis.Resultat.LIVRE) {
            tvNumero.setText("");
            tvNumero.setBackgroundResource(R.drawable.bg_arret_livre);
            coche.setVisibility(View.VISIBLE);
            tvHeure.setText(v.getContext().getString(R.string.livree_a, c.heureLivraison));
            tvHeure.setTextColor(couleur(v, R.color.arret_livre_texte));
        } else if (suivi && c.resultat == Colis.Resultat.NON_LIVRE) {
            tvHeure.setText(v.getContext().getString(R.string.non_livre_motif, c.motifNonLivre));
            tvHeure.setTextColor(couleur(v, R.color.rouge_erreur));
        } else if (suivi && d.etat == DonneesExemple.Etat.EN_COURS && c == d.prochainColis()) {
            tvNumero.setBackgroundResource(R.drawable.bg_arret_prochain);
            tvNumero.setTextColor(couleur(v, R.color.arret_prochain));
            carte.setStrokeColor(couleur(v, R.color.bordure_active));
            badgeProchain.setVisibility(View.VISIBLE);
        }

        carte.setOnClickListener(ecouteur == null ? null : x -> ecouteur.onArret(c));
        carte.setClickable(ecouteur != null);
    }

    private static int couleur(View v, int id) {
        return ContextCompat.getColor(v.getContext(), id);
    }
}
