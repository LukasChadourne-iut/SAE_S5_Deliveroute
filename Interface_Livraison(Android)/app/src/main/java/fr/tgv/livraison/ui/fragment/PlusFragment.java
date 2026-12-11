package fr.tgv.livraison.ui.fragment;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import fr.tgv.livraison.R;
import fr.tgv.livraison.donnees.DonneesExemple;
import fr.tgv.livraison.ui.ConnexionActivity;
import fr.tgv.livraison.ui.MainActivity;

/**
 * Écran « Plus » : profil du chauffeur connecté, synchronisation des opérations faites hors
 * connexion, déconnexion.
 */
public class PlusFragment extends Fragment {

    public PlusFragment() {
        super(R.layout.fragment_plus);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        DonneesExemple d = DonneesExemple.get();
        ((TextView) view.findViewById(R.id.tvAvatarProfil)).setText(
                d.prenomChauffeur.substring(0, 1) + d.nomChauffeur.substring(0, 1));
        ((TextView) view.findViewById(R.id.tvNomChauffeur)).setText(d.prenomChauffeur + " " + d.nomChauffeur);
        ((TextView) view.findViewById(R.id.tvVehicule)).setText(d.camion);
        majSynchro(view);

        view.findViewById(R.id.optSynchro).setOnClickListener(v -> {
            int n = d.synchroniser();
            Toast.makeText(requireContext(), n == 0 ? getString(R.string.rien_a_synchroniser)
                    : getString(R.string.synchro_terminee, n), Toast.LENGTH_SHORT).show();
            majSynchro(view);
            ((MainActivity) requireActivity()).majBandeauHorsLigne();
        });

        view.findViewById(R.id.optDeconnexion).setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), ConnexionActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void majSynchro(View view) {
        int n = DonneesExemple.get().nbBonsEnAttente();
        ((TextView) view.findViewById(R.id.tvSynchroDesc)).setText(n == 0
                ? getString(R.string.opt_synchro_desc)
                : getString(R.string.synchro_en_attente, n));
        view.findViewById(R.id.pointSynchro).setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(requireContext(), n == 0 ? R.color.synchro_ok : R.color.orange_texte)));
    }
}
