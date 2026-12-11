package fr.tgv.livraison.ui.fragment;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;

import fr.tgv.livraison.R;
import fr.tgv.livraison.donnees.Colis;
import fr.tgv.livraison.donnees.DonneesExemple;
import fr.tgv.livraison.ui.MainActivity;
import fr.tgv.livraison.ui.adapter.ColisAdapter;
import fr.tgv.livraison.ui.view.SignatureView;

/**
 * Validation d'un bon de livraison (un bon par colis, annexe 2.3 précision 6) : signature du
 * client puis envoi au serveur, avec message de confirmation ou d'échec.
 * Démonstration : l'envoi est simulé (le 2e envoi échoue faute de connexion).
 */
public class SignatureBonFragment extends Fragment {

    private static final String ARG_COLIS = "colis";

    /** Popup de résultat d'envoi affiché (refermé puis réaffiché lors d'une rotation). */
    @Nullable
    private AlertDialog dialogueResultat;

    public SignatureBonFragment() {
        super(R.layout.fragment_signature_bon);
    }

    public static SignatureBonFragment nouveau(String idColis) {
        SignatureBonFragment f = new SignatureBonFragment();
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
        String maintenant = new SimpleDateFormat("EEEE d MMMM · HH:mm", Locale.FRANCE).format(new Date());

        ((TextView) view.findViewById(R.id.tvNumeroBonSignature)).setText(c.numeroBon);
        ((TextView) view.findViewById(R.id.tvClientBon)).setText(c.client.nomComplet());
        ((TextView) view.findViewById(R.id.tvAdresseBon)).setText(c.client.adresseComplete());
        ((TextView) view.findViewById(R.id.tvHeureBon)).setText(
                maintenant.substring(0, 1).toUpperCase(Locale.FRANCE) + maintenant.substring(1));
        RecyclerView rv = view.findViewById(R.id.rvColisBon);
        rv.setAdapter(new ColisAdapter(Collections.singletonList(c), null));

        SignatureView signature = view.findViewById(R.id.signatureView);
        TextView tvErreur = view.findViewById(R.id.tvErreurSignature);
        TextInputLayout tilNom = view.findViewById(R.id.tilNomSignataire);
        TextInputEditText etNom = view.findViewById(R.id.etNomSignataire);
        etNom.setText(c.client.nomComplet());
        view.findViewById(R.id.btnEffacerSignature).setOnClickListener(v -> signature.effacer());

        view.findViewById(R.id.btnNonLivre).setOnClickListener(v ->
                NonLivreBottomSheet.nouveau(c.id).show(getChildFragmentManager(), "nonLivre"));
        getChildFragmentManager().setFragmentResultListener(NonLivreBottomSheet.RESULTAT, this,
                (cle, res) -> requireActivity().getSupportFragmentManager().popBackStack());

        view.findViewById(R.id.btnValiderBon).setOnClickListener(v -> {
            boolean nomVide = TextUtils.isEmpty(etNom.getText());
            tilNom.setError(nomVide ? getString(R.string.champ_obligatoire) : null);
            String erreur = signature.estVide() ? getString(R.string.signature_obligatoire) : null;
            tvErreur.setText(erreur);
            tvErreur.setVisibility(erreur == null ? View.GONE : View.VISIBLE);
            if (nomVide || erreur != null) {
                return;
            }
            String heure = new SimpleDateFormat("HH:mm", Locale.FRANCE).format(new Date());
            afficherResultatEnvoi(c, d.livrer(c, heure));
            ((MainActivity) requireActivity()).majBandeauHorsLigne();
        });

        // Après une rotation, le bon est déjà validé : on réaffiche le résultat de l'envoi
        if (savedInstanceState != null && c.resultat == Colis.Resultat.LIVRE) {
            afficherResultatEnvoi(c, c.envoi);
        }
    }

    @Override
    public void onDestroyView() {
        if (dialogueResultat != null) {
            dialogueResultat.dismiss();
            dialogueResultat = null;
        }
        super.onDestroyView();
    }

    /** Message de confirmation ou d'échec de l'envoi du bon (dialog_resultat_envoi). */
    private void afficherResultatEnvoi(Colis c, Colis.Envoi envoi) {
        View contenu = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_resultat_envoi, null);
        AlertDialog dialogue = new MaterialAlertDialogBuilder(requireContext())
                .setView(contenu)
                .setCancelable(false)
                .create();
        dialogueResultat = dialogue;
        ((TextView) contenu.findViewById(R.id.tvNumeroBonResultat)).setText(c.numeroBon);
        View btnReessayer = contenu.findViewById(R.id.btnReessayerEnvoi);
        if (envoi == Colis.Envoi.EN_ATTENTE) {
            ImageView icone = contenu.findViewById(R.id.ivResultatEnvoi);
            icone.setImageResource(R.drawable.ic_hors_ligne);
            icone.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.orange_clair));
            icone.setImageTintList(ContextCompat.getColorStateList(requireContext(), R.color.orange_texte));
            ((TextView) contenu.findViewById(R.id.tvTitreResultatEnvoi)).setText(R.string.envoi_echec_titre);
            ((TextView) contenu.findViewById(R.id.tvMessageResultatEnvoi)).setText(R.string.envoi_echec_pas_connexion);
            btnReessayer.setVisibility(View.VISIBLE);
            btnReessayer.setOnClickListener(v -> {
                dialogue.dismiss();
                DonneesExemple.get().synchroniser();
                afficherResultatEnvoi(c, Colis.Envoi.ENVOYE);
            });
        } else {
            btnReessayer.setVisibility(View.GONE);
        }
        contenu.findViewById(R.id.btnOkResultatEnvoi).setOnClickListener(v -> {
            dialogue.dismiss();
            dialogueResultat = null;
            ((MainActivity) requireActivity()).majBandeauHorsLigne();
            requireActivity().getSupportFragmentManager().popBackStack();
        });
        dialogue.show();
    }
}
