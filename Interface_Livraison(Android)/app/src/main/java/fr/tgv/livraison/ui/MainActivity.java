package fr.tgv.livraison.ui;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import fr.tgv.livraison.R;
import fr.tgv.livraison.donnees.DonneesExemple;
import fr.tgv.livraison.ui.fragment.BonsFragment;
import fr.tgv.livraison.ui.fragment.ColisFragment;
import fr.tgv.livraison.ui.fragment.PlusFragment;
import fr.tgv.livraison.ui.fragment.TourneeFragment;

/**
 * Activité principale : en-tête, conteneur de fragments et barre de navigation
 * (Tournée / Colis / Bons / Plus). Les écrans de détail (boucle, aperçu du trajet, colis,
 * signature, fin de tournée) s'empilent au-dessus de l'onglet courant ; la flèche de
 * l'en-tête les referme.
 */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        DonneesExemple d = DonneesExemple.get();

        TextView tvDate = findViewById(R.id.tvDate);
        String date = new SimpleDateFormat("EEEE d MMMM", Locale.FRANCE).format(new Date());
        tvDate.setText(date.substring(0, 1).toUpperCase(Locale.FRANCE) + date.substring(1));
        ((TextView) findViewById(R.id.tvTitreEntete)).setText(getString(R.string.bonjour, d.prenomChauffeur));
        ((TextView) findViewById(R.id.tvAvatar)).setText(
                (d.prenomChauffeur.substring(0, 1) + d.nomChauffeur.substring(0, 1)).toUpperCase(Locale.FRANCE));

        View btnRetour = findViewById(R.id.btnRetour);
        btnRetour.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        FragmentManager fm = getSupportFragmentManager();
        fm.addOnBackStackChangedListener(this::majEntete);

        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            montrerOnglet(item.getItemId());
            return true;
        });
        bottomNav.setOnItemReselectedListener(item -> montrerOnglet(item.getItemId()));

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_tournee);
        }
        // Après une rotation, la pile d'écrans est restaurée : l'en-tête doit la refléter
        majEntete();
    }

    /** Flèche retour (écran de détail ouvert) ou logo, et bandeau hors connexion. */
    private void majEntete() {
        boolean detail = getSupportFragmentManager().getBackStackEntryCount() > 0;
        findViewById(R.id.btnRetour).setVisibility(detail ? View.VISIBLE : View.GONE);
        findViewById(R.id.imgLogo).setVisibility(detail ? View.GONE : View.VISIBLE);
        majBandeauHorsLigne();
    }

    /** Ouvre un écran de détail par-dessus l'onglet courant. */
    public void ouvrir(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainer, fragment)
                .addToBackStack(null)
                .commit();
    }

    /** Ferme tous les écrans de détail et affiche l'onglet demandé. */
    public void afficherOnglet(int idOnglet) {
        if (bottomNav.getSelectedItemId() == idOnglet) {
            montrerOnglet(idOnglet);
        } else {
            bottomNav.setSelectedItemId(idOnglet);
        }
    }

    private void montrerOnglet(int id) {
        Fragment fragment;
        if (id == R.id.nav_colis) {
            fragment = new ColisFragment();
        } else if (id == R.id.nav_bons) {
            fragment = new BonsFragment();
        } else if (id == R.id.nav_plus) {
            fragment = new PlusFragment();
        } else {
            fragment = new TourneeFragment();
        }
        FragmentManager fm = getSupportFragmentManager();
        fm.popBackStackImmediate(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        fm.beginTransaction().replace(R.id.fragmentContainer, fragment).commit();
    }

    /**
     * Bandeau « Hors connexion » (annexe 2.3, remarque 3) : affiché tant que des bons n'ont pas
     * pu être envoyés.
     */
    public void majBandeauHorsLigne() {
        int n = DonneesExemple.get().nbBonsEnAttente();
        findViewById(R.id.bandeauHorsLigne).setVisibility(n > 0 ? View.VISIBLE : View.GONE);
        ((TextView) findViewById(R.id.tvOperationsEnAttente))
                .setText(getString(R.string.operations_en_attente, n));
    }

    /** Popup imposé par l'annexe 2.3, remarque 1, avant une opération du jeudi. */
    public static void avertissementJour(Context ctx, Runnable siOui) {
        new MaterialAlertDialogBuilder(ctx)
                .setTitle(R.string.avertissement_titre)
                .setMessage(R.string.avertissement_jour)
                .setNegativeButton(R.string.non, null)
                .setPositiveButton(R.string.oui, (dlg, w) -> siOui.run())
                .show();
    }
}
