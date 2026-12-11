package fr.tgv.livraison.ui.adapter;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Collections;
import java.util.List;

import fr.tgv.livraison.R;
import fr.tgv.livraison.donnees.Colis;
import fr.tgv.livraison.donnees.DonneesExemple;

/**
 * Boucle manuelle (item_arret_deplacable). L'ordre suit le poids ; seuls les colis de même
 * poids peuvent être permutés, avec la poignée (annexe 2.3 précision 2).
 */
public class BoucleManuelleAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface Ecouteur {
        void onOrdreModifie();
    }

    private final List<Colis> ordre;
    private final Ecouteur ecouteur;
    private ItemTouchHelper glisser;

    public BoucleManuelleAdapter(List<Colis> ordre, Ecouteur ecouteur) {
        this.ordre = ordre;
        this.ecouteur = ecouteur;
    }

    /** Branche le glisser-déposer sur la liste. */
    public void attacher(RecyclerView rv) {
        rv.setAdapter(this);
        glisser = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(
                ItemTouchHelper.UP | ItemTouchHelper.DOWN, 0) {
            @Override
            public boolean isLongPressDragEnabled() {
                return false;
            }

            @Override
            public boolean onMove(@NonNull RecyclerView r, @NonNull RecyclerView.ViewHolder de,
                                  @NonNull RecyclerView.ViewHolder vers) {
                int a = de.getBindingAdapterPosition();
                int b = vers.getBindingAdapterPosition();
                if (ordre.get(a).poids() != ordre.get(b).poids()) {
                    return false;   // l'ordre des masses doit être respecté
                }
                Collections.swap(ordre, a, b);
                notifyItemMoved(a, b);
                return true;
            }

            @Override
            public void clearView(@NonNull RecyclerView r, @NonNull RecyclerView.ViewHolder vh) {
                super.clearView(r, vh);
                notifyItemRangeChanged(0, ordre.size());
                ecouteur.onOrdreModifie();
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int direction) {
                // pas de balayage
            }
        });
        glisser.attachToRecyclerView(rv);
    }

    @Override
    public int getItemCount() {
        return ordre.size();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_arret_deplacable, parent, false);
        return new RecyclerView.ViewHolder(v) { };
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Colis c = ordre.get(position);
        View v = holder.itemView;
        boolean permutable = false;
        for (Colis autre : ordre) {
            if (autre != c && autre.poids() == c.poids()) {
                permutable = true;
                break;
            }
        }
        ((TextView) v.findViewById(R.id.tvOrdreArret)).setText(String.valueOf(position + 1));
        ((TextView) v.findViewById(R.id.tvEntrepriseArret)).setText(c.client.nomComplet());
        ((TextView) v.findViewById(R.id.tvVilleArret)).setText(c.id + " · " + c.client.ville);
        ((TextView) v.findViewById(R.id.tvPoidsArret)).setText(DonneesExemple.poids(c.poids()));
        v.findViewById(R.id.tvPoidsIdentique).setVisibility(permutable ? View.VISIBLE : View.GONE);
        View poignee = v.findViewById(R.id.ivPoignee);
        poignee.setVisibility(permutable ? View.VISIBLE : View.INVISIBLE);
        poignee.setOnTouchListener(permutable ? (x, e) -> {
            if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
                glisser.startDrag(holder);
            }
            return false;
        } : null);
    }
}
