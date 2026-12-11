package fr.tgv.livraison.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import fr.tgv.livraison.R;
import fr.tgv.livraison.donnees.Colis;
import fr.tgv.livraison.donnees.DonneesExemple;

/**
 * Colis non livré (annexe 2.3, remarque 2) : client absent ou refus. Le colis reste dans le
 * camion et sera déchargé au retour à l'atelier.
 */
public class NonLivreBottomSheet extends BottomSheetDialogFragment {

    public static final String RESULTAT = "nonLivre";
    private static final String ARG_COLIS = "colis";

    public static NonLivreBottomSheet nouveau(String idColis) {
        NonLivreBottomSheet f = new NonLivreBottomSheet();
        Bundle args = new Bundle();
        args.putString(ARG_COLIS, idColis);
        f.setArguments(args);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_non_livre, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        DonneesExemple d = DonneesExemple.get();
        Colis c = d.colisParId(requireArguments().getString(ARG_COLIS));
        ((TextView) view.findViewById(R.id.tvColisNonLivre)).setText(
                c.id + " · " + c.client.nomComplet() + " · " + DonneesExemple.poids(c.poids()));

        // D'autres colis du même client restent livrables séparément
        boolean autres = false;
        for (Colis x : d.colis) {
            if (x != c && x.client == c.client && x.resultat == Colis.Resultat.A_LIVRER) {
                autres = true;
            }
        }
        view.findViewById(R.id.bandeauAutresColis).setVisibility(autres ? View.VISIBLE : View.GONE);

        RadioGroup rg = view.findViewById(R.id.rgMotif);
        rg.check(R.id.rbMotifAbsent);
        view.findViewById(R.id.btnAnnulerNonLivre).setOnClickListener(v -> dismiss());
        view.findViewById(R.id.btnConfirmerNonLivre).setOnClickListener(v -> {
            int id = rg.getCheckedRadioButtonId();
            String motif = getString(id == R.id.rbMotifRefus ? R.string.motif_refus
                    : id == R.id.rbMotifAutre ? R.string.motif_autre : R.string.motif_absent);
            d.nonLivrer(c, motif);
            getParentFragmentManager().setFragmentResult(RESULTAT, new Bundle());
            dismiss();
        });
    }
}
