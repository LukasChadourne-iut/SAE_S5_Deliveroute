package fr.tgv.livraison.ui.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Vue personnalisée permettant au client de signer le bon de livraison au doigt.
 * Utilisée dans fragment_signature_bon.xml.
 * La signature est conservée lors d'un changement d'orientation (portrait / paysage) : les
 * points sont sauvegardés puis remis à l'échelle de la nouvelle zone, sans déformation.
 */
public class SignatureView extends View {

    private static final int COULEUR_TRAIT = 0xFF163326;
    private static final float EPAISSEUR_DP = 3f;
    private static final String ETAT_PARENT = "parent";
    private static final String ETAT_POINTS = "points";
    private static final String ETAT_LARGEUR = "largeur";
    private static final String ETAT_HAUTEUR = "hauteur";

    private final Paint pinceau = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path trace = new Path();
    /** Points saisis (x, y) ; un couple (NaN, NaN) marque le début d'un nouveau trait. */
    private final List<Float> points = new ArrayList<>();
    /** Taille de la zone dans laquelle les points sont exprimés. */
    private float largeurPoints;
    private float hauteurPoints;

    public SignatureView(Context context) {
        this(context, null);
    }

    public SignatureView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        pinceau.setColor(COULEUR_TRAIT);
        pinceau.setStyle(Paint.Style.STROKE);
        pinceau.setStrokeCap(Paint.Cap.ROUND);
        pinceau.setStrokeJoin(Paint.Join.ROUND);
        pinceau.setStrokeWidth(EPAISSEUR_DP * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawPath(trace, pinceau);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                // Empêche le ScrollView parent de défiler pendant la signature
                getParent().requestDisallowInterceptTouchEvent(true);
                if (points.isEmpty()) {
                    largeurPoints = getWidth();
                    hauteurPoints = getHeight();
                }
                ajouter(Float.NaN, Float.NaN);
                ajouter(x, y);
                trace.moveTo(x, y);
                break;
            case MotionEvent.ACTION_MOVE:
                for (int i = 0; i < event.getHistorySize(); i++) {
                    ajouter(event.getHistoricalX(i), event.getHistoricalY(i));
                    trace.lineTo(event.getHistoricalX(i), event.getHistoricalY(i));
                }
                ajouter(x, y);
                trace.lineTo(x, y);
                break;
            case MotionEvent.ACTION_UP:
                performClick();
                getParent().requestDisallowInterceptTouchEvent(false);
                break;
            case MotionEvent.ACTION_CANCEL:
                getParent().requestDisallowInterceptTouchEvent(false);
                break;
            default:
                return false;
        }
        invalidate();
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    private void ajouter(float x, float y) {
        points.add(x);
        points.add(y);
    }

    /** Efface la signature. */
    public void effacer() {
        points.clear();
        trace.reset();
        invalidate();
    }

    /** @return true si le client n’a encore rien signé. */
    public boolean estVide() {
        return points.isEmpty();
    }

    // ----- Changement d'orientation

    @Override
    protected void onSizeChanged(int w, int h, int ancienneLargeur, int ancienneHauteur) {
        super.onSizeChanged(w, h, ancienneLargeur, ancienneHauteur);
        adapterALaTaille(w, h);
    }

    /** Remet les points à l'échelle de la zone (même facteur en x et en y, signature centrée). */
    private void adapterALaTaille(int w, int h) {
        if (points.isEmpty() || w == 0 || h == 0 || largeurPoints == 0 || hauteurPoints == 0
                || (w == largeurPoints && h == hauteurPoints)) {
            return;
        }
        float echelle = Math.min(w / largeurPoints, h / hauteurPoints);
        float dx = (w - largeurPoints * echelle) / 2;
        float dy = (h - hauteurPoints * echelle) / 2;
        for (int i = 0; i < points.size(); i += 2) {
            if (!Float.isNaN(points.get(i))) {
                points.set(i, points.get(i) * echelle + dx);
                points.set(i + 1, points.get(i + 1) * echelle + dy);
            }
        }
        largeurPoints = w;
        hauteurPoints = h;
        reconstruireTrace();
    }

    private void reconstruireTrace() {
        trace.reset();
        boolean nouveauTrait = true;
        for (int i = 0; i < points.size(); i += 2) {
            float x = points.get(i);
            float y = points.get(i + 1);
            if (Float.isNaN(x)) {
                nouveauTrait = true;
            } else if (nouveauTrait) {
                trace.moveTo(x, y);
                nouveauTrait = false;
            } else {
                trace.lineTo(x, y);
            }
        }
        invalidate();
    }

    @Nullable
    @Override
    protected Parcelable onSaveInstanceState() {
        Bundle etat = new Bundle();
        etat.putParcelable(ETAT_PARENT, super.onSaveInstanceState());
        float[] tableau = new float[points.size()];
        for (int i = 0; i < tableau.length; i++) {
            tableau[i] = points.get(i);
        }
        etat.putFloatArray(ETAT_POINTS, tableau);
        etat.putFloat(ETAT_LARGEUR, largeurPoints);
        etat.putFloat(ETAT_HAUTEUR, hauteurPoints);
        return etat;
    }

    @Override
    protected void onRestoreInstanceState(Parcelable state) {
        if (!(state instanceof Bundle)) {
            super.onRestoreInstanceState(state);
            return;
        }
        Bundle etat = (Bundle) state;
        super.onRestoreInstanceState(etat.getParcelable(ETAT_PARENT));
        points.clear();
        float[] tableau = etat.getFloatArray(ETAT_POINTS);
        if (tableau != null) {
            for (float v : tableau) {
                points.add(v);
            }
        }
        largeurPoints = etat.getFloat(ETAT_LARGEUR);
        hauteurPoints = etat.getFloat(ETAT_HAUTEUR);
        reconstruireTrace();
        // Si la vue est déjà mesurée, on adapte tout de suite ; sinon onSizeChanged s'en charge
        adapterALaTaille(getWidth(), getHeight());
    }

    /**
     * Exporte la signature (fond blanc) pour l’enregistrer dans un fichier local
     * puis l’envoyer à l’API avec le bon de livraison.
     *
     * @return le bitmap de la signature, ou null si la vue n’est pas encore mesurée
     */
    @Nullable
    public Bitmap versBitmap() {
        if (getWidth() == 0 || getHeight() == 0) {
            return null;
        }
        Bitmap bitmap = Bitmap.createBitmap(getWidth(), getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(Color.WHITE);
        canvas.drawPath(trace, pinceau);
        return bitmap;
    }
}
