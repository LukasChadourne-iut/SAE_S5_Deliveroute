package fr.tgv.livraison.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;

import androidx.core.content.ContextCompat;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.views.CustomZoomButtonsController;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;

import java.util.ArrayList;
import java.util.List;

import fr.tgv.livraison.R;
import fr.tgv.livraison.donnees.Client;
import fr.tgv.livraison.donnees.Colis;
import fr.tgv.livraison.donnees.DonneesExemple;

/**
 * Affiche une boucle sur une carte OpenStreetMap (TECH005) : atelier, points de livraison
 * numérotés dans l'ordre de passage, et tracé atelier → arrêts → atelier (à vol d'oiseau :
 * l'application n'est pas un GPS).
 */
public final class CarteTrajet {

    private CarteTrajet() {
    }

    public static void initialiser(MapView carte) {
        // Les serveurs de tuiles OpenStreetMap refusent les requêtes sans User-Agent
        Configuration.getInstance().setUserAgentValue(carte.getContext().getPackageName());
        carte.setTileSource(TileSourceFactory.MAPNIK);
        carte.setMultiTouchControls(true);
        carte.setTilesScaledToDpi(true);
        // Zoom au pincement uniquement : les boutons +/- masqueraient les points
        carte.getZoomController().setVisibility(CustomZoomButtonsController.Visibility.NEVER);
    }

    public static void afficher(MapView carte, List<Colis> ordre, boolean suivi) {
        Context ctx = carte.getContext();
        DonneesExemple d = DonneesExemple.get();
        carte.getOverlays().clear();

        List<GeoPoint> points = new ArrayList<>();
        points.add(point(d.atelier));
        for (Colis c : ordre) {
            points.add(point(c.client));
        }
        points.add(point(d.atelier));

        Polyline trace = new Polyline(carte);
        trace.setPoints(points);
        trace.getOutlinePaint().setColor(ContextCompat.getColor(ctx, R.color.vert_texte));
        trace.getOutlinePaint().setStrokeWidth(6f);
        carte.getOverlays().add(trace);

        Marker atelier = new Marker(carte);
        atelier.setPosition(point(d.atelier));
        atelier.setTitle(d.atelier.nom);
        atelier.setSnippet(d.atelier.adresseComplete());
        atelier.setIcon(pastille(ctx, "A", R.color.citron, R.color.vert_fonce));
        atelier.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER);
        carte.getOverlays().add(atelier);

        for (int i = ordre.size() - 1; i >= 0; i--) {   // le 1er arrêt dessiné en dernier, au-dessus
            Colis c = ordre.get(i);
            int fond = R.color.vert_fonce;
            if (suivi && c.resultat == Colis.Resultat.LIVRE) {
                fond = R.color.vert_statut;
            } else if (suivi && c.resultat == Colis.Resultat.NON_LIVRE) {
                fond = R.color.rouge_erreur;
            }
            Marker m = new Marker(carte);
            m.setPosition(point(c.client));
            m.setTitle((i + 1) + ". " + c.client.nomComplet());
            m.setSnippet(c.id + " · " + DonneesExemple.poids(c.poids()) + "<br>"
                    + c.client.adresseComplete());
            m.setIcon(pastille(ctx, String.valueOf(i + 1), fond, R.color.blanc));
            m.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER);
            carte.getOverlays().add(m);
        }

        // Cadrage sur tous les points, une fois la carte mesurée
        BoundingBox zone = BoundingBox.fromGeoPoints(points);
        int marge = Math.round(28 * ctx.getResources().getDisplayMetrics().density);
        carte.post(() -> carte.zoomToBoundingBox(zone, false, marge));
        carte.invalidate();
    }

    public static GeoPoint point(Client c) {
        return new GeoPoint(c.latitude, c.longitude);
    }

    /** Pastille ronde numérotée pour les marqueurs. */
    private static Drawable pastille(Context ctx, String texte, int fond, int couleurTexte) {
        float dp = ctx.getResources().getDisplayMetrics().density;
        int taille = Math.round(26 * dp);
        Bitmap bmp = Bitmap.createBitmap(taille, taille, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(ContextCompat.getColor(ctx, R.color.blanc));
        canvas.drawCircle(taille / 2f, taille / 2f, taille / 2f, p);
        p.setColor(ContextCompat.getColor(ctx, fond));
        canvas.drawCircle(taille / 2f, taille / 2f, taille / 2f - 2 * dp, p);
        p.setColor(ContextCompat.getColor(ctx, couleurTexte));
        p.setTextSize(12 * dp);
        p.setFakeBoldText(true);
        p.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(texte, taille / 2f, taille / 2f - (p.descent() + p.ascent()) / 2, p);
        return new BitmapDrawable(ctx.getResources(), bmp);
    }
}
