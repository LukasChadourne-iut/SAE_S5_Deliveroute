package fr.tgv.livraison.donnees;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Données d'exemple pour présenter les vues, en attendant les appels à l'API (Volley).
 * Tout est en mémoire : l'état est perdu à la fermeture de l'application.
 *
 * Contenu : 6 colis (≤ 50 kg) pour 5 clients autour de Strasbourg. Julie Meyer est livrée
 * deux fois (annexe 2.1 §4) ; COL-102 et COL-103 ont le même poids, ce sont les seuls que le
 * chauffeur peut permuter en saisie manuelle (annexe 2.3 précision 2).
 *
 * Simulation : le 2e envoi de bon échoue (« pas de connexion ») pour montrer le mode hors ligne ;
 * la synchronisation (écran Plus) renvoie ensuite les bons en attente.
 */
public final class DonneesExemple {

    /** Algorithme ayant produit la boucle (tournee.algorithmeOpti). */
    public enum Algo {
        MANUELLE("Boucle manuelle"),
        EXACTE("Résolution exacte"),
        EXACTE_BIBLIOTHEQUE("Résolution exacte (bibliothèque)"),
        APPROCHEE("Résolution approchée");

        public final String libelle;

        Algo(String libelle) {
            this.libelle = libelle;
        }
    }

    public enum Etat { PREVUE, EN_COURS, TERMINEE }

    private static final double VITESSE_KMH = 55;
    private static final int MINUTES_PAR_ARRET = 10;
    private static final int HEURE_DEPART_MINUTES = 8 * 60;
    /** Facteur entre la distance à vol d'oiseau et la distance par la route. */
    private static final double FACTEUR_ROUTE = 1.3;

    private static DonneesExemple instance;

    public final String prenomChauffeur = "Thomas";
    public final String nomChauffeur = "Muller";
    public final String camion = "Camion AB-123-CD · 8 colis max";
    public final String nomTournee = "Tournée du 10/12";
    public final Client atelier = new Client("", "Atelier T.G.V", "15 rue de l’Industrie",
            "67400", "Illkirch-Graffenstaden", 48.5296, 7.7149);
    public final List<Colis> colis = new ArrayList<>();

    private List<Colis> boucle;
    public Algo algo;
    public Etat etat = Etat.PREVUE;
    private int nbEnvois;

    public static DonneesExemple get() {
        if (instance == null) {
            instance = new DonneesExemple();
        }
        return instance;
    }

    private DonneesExemple() {
        Client meyer = new Client("Julie", "Meyer", "4 rue de la Paix", "67300", "Schiltigheim",
                48.6066, 7.7489);
        Client klein = new Client("Sophie", "Klein", "8 avenue de la Gare", "67500", "Haguenau",
                48.8156, 7.7906);
        Client weber = new Client("Lucas", "Weber", "3 place du Marché", "67210", "Obernai",
                48.4623, 7.4818);
        Client roth = new Client("Claire", "Roth", "21 quai des Bateliers", "67000", "Strasbourg",
                48.5802, 7.7522);
        Client schmitt = new Client("Marc", "Schmitt", "12 rue du Port", "67170", "Brumath",
                48.7322, 7.7104);
        String jeudi = "10/12/2026";

        colis.add(new Colis("COL-101", "BL-2026-0101", meyer, "CMD-2481", jeudi,
                new Piece("P-0201", "Support moteur", 8, "CMD-2481", "07/12/2026"),
                new Piece("P-0202", "Bride de fixation", 4, "CMD-2481", "07/12/2026")));
        colis.add(new Colis("COL-102", "BL-2026-0102", weber, "CMD-2483", jeudi,
                new Piece("P-0207", "Carter de protection", 12, "CMD-2483", "08/12/2026"),
                new Piece("P-0208", "Poulie", 6, "CMD-2483", "08/12/2026")));
        colis.add(new Colis("COL-103", "BL-2026-0103", klein, "CMD-2486", jeudi,
                new Piece("P-0210", "Arbre de transmission", 18, "CMD-2486", "25/11/2026")));
        colis.add(new Colis("COL-104", "BL-2026-0104", roth, "CMD-2488", jeudi,
                new Piece("P-0214", "Arbre de transmission", 18, "CMD-2488", "03/12/2026"),
                new Piece("P-0215", "Poulie", 6, "CMD-2488", "03/12/2026")));
        colis.add(new Colis("COL-105", "BL-2026-0105", meyer, "CMD-2490", jeudi,
                new Piece("P-0219", "Carter de protection", 12, "CMD-2490", "09/12/2026"),
                new Piece("P-0220", "Carter de protection", 12, "CMD-2490", "09/12/2026"),
                new Piece("P-0221", "Axe de rotation", 9, "CMD-2490", "09/12/2026"),
                new Piece("P-0222", "Bride de fixation", 4, "CMD-2490", "09/12/2026")));
        colis.add(new Colis("COL-106", "BL-2026-0106", schmitt, "CMD-2492", jeudi,
                new Piece("P-0225", "Arbre de transmission", 18, "CMD-2492", "01/12/2026"),
                new Piece("P-0226", "Arbre de transmission", 18, "CMD-2492", "01/12/2026"),
                new Piece("P-0227", "Axe de rotation", 9, "CMD-2492", "02/12/2026")));

        // Boucle de départ : celle proposée selon le poids (à optimiser depuis « Saisir la boucle »)
        boucle = boucleParPoids();
        algo = Algo.MANUELLE;
    }

    // ------------------------------------------------------------------ Boucle

    /** Boucle validée : ordre de livraison (du dessus de la pile vers le bas). */
    public List<Colis> boucle() {
        return boucle;
    }

    public void validerBoucle(List<Colis> nouvelleBoucle, Algo algoUtilise) {
        boucle = new ArrayList<>(nouvelleBoucle);
        algo = algoUtilise;
    }

    /** Boucle proposée en saisie manuelle : du plus léger au plus lourd, sans optimisation. */
    public List<Colis> boucleParPoids() {
        List<Colis> l = new ArrayList<>(colis);
        l.sort(Comparator.comparingDouble(Colis::poids).thenComparing(c -> c.id));
        return l;
    }

    /**
     * Simule le calcul du serveur : l'ordre par poids est imposé, seuls les colis de même poids
     * sont réordonnés. Exact : meilleure permutation de chaque groupe ; approché : plus proche
     * voisin.
     */
    public List<Colis> boucleOptimisee(Algo algoChoisi) {
        List<Colis> parPoids = boucleParPoids();
        List<Colis> resultat = new ArrayList<>();
        int i = 0;
        while (i < parPoids.size()) {
            int j = i;
            while (j < parPoids.size() && parPoids.get(j).poids() == parPoids.get(i).poids()) {
                j++;
            }
            List<Colis> groupe = new ArrayList<>(parPoids.subList(i, j));
            Client precedent = resultat.isEmpty() ? atelier : resultat.get(resultat.size() - 1).client;
            Client suivant = j < parPoids.size() ? parPoids.get(j).client : atelier;
            resultat.addAll(algoChoisi == Algo.APPROCHEE
                    ? plusProcheVoisin(groupe, precedent)
                    : meilleurePermutation(groupe, precedent, suivant));
            i = j;
        }
        return resultat;
    }

    private static List<Colis> plusProcheVoisin(List<Colis> groupe, Client depart) {
        List<Colis> reste = new ArrayList<>(groupe);
        List<Colis> ordre = new ArrayList<>();
        Client courant = depart;
        while (!reste.isEmpty()) {
            final Client c = courant;
            Colis proche = Collections.min(reste,
                    Comparator.comparingDouble(x -> distanceKm(c, x.client)));
            ordre.add(proche);
            reste.remove(proche);
            courant = proche.client;
        }
        return ordre;
    }

    private static List<Colis> meilleurePermutation(List<Colis> groupe, Client avant, Client apres) {
        List<Colis> meilleure = new ArrayList<>(groupe);
        double[] meilleureDistance = {Double.MAX_VALUE};
        permuter(new ArrayList<>(groupe), 0, avant, apres, meilleure, meilleureDistance);
        return meilleure;
    }

    private static void permuter(List<Colis> l, int k, Client avant, Client apres,
                                 List<Colis> meilleure, double[] meilleureDistance) {
        if (k == l.size()) {
            double d = 0;
            Client courant = avant;
            for (Colis c : l) {
                d += distanceKm(courant, c.client);
                courant = c.client;
            }
            d += distanceKm(courant, apres);
            if (d < meilleureDistance[0]) {
                meilleureDistance[0] = d;
                meilleure.clear();
                meilleure.addAll(l);
            }
            return;
        }
        for (int i = k; i < l.size(); i++) {
            Collections.swap(l, k, i);
            permuter(l, k + 1, avant, apres, meilleure, meilleureDistance);
            Collections.swap(l, k, i);
        }
    }

    /** Ordre de chargement : inverse de la boucle (1 = chargé en premier, en bas de la pile). */
    public static List<Colis> ordreChargement(List<Colis> ordreLivraison) {
        List<Colis> l = new ArrayList<>(ordreLivraison);
        Collections.reverse(l);
        return l;
    }

    // ------------------------------------------------------------------ Distances et horaires

    public static double distanceKm(Client a, Client b) {
        double r = 6371;
        double dLat = Math.toRadians(b.latitude - a.latitude);
        double dLon = Math.toRadians(b.longitude - a.longitude);
        double h = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(a.latitude)) * Math.cos(Math.toRadians(b.latitude))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return FACTEUR_ROUTE * 2 * r * Math.asin(Math.sqrt(h));
    }

    /** Distance de la boucle complète : atelier → arrêts → atelier. */
    public double distanceKm(List<Colis> ordre) {
        double d = 0;
        Client courant = atelier;
        for (Colis c : ordre) {
            d += distanceKm(courant, c.client);
            courant = c.client;
        }
        return d + distanceKm(courant, atelier);
    }

    public int dureeMinutes(List<Colis> ordre) {
        return (int) Math.round(distanceKm(ordre) / VITESSE_KMH * 60) + MINUTES_PAR_ARRET * ordre.size();
    }

    /** Heure de passage prévue à l'arrêt d'indice donné (ordre.size() = retour à l'atelier). */
    public String heurePrevue(List<Colis> ordre, int indice) {
        double minutes = HEURE_DEPART_MINUTES;
        Client courant = atelier;
        for (int i = 0; i <= indice && i <= ordre.size(); i++) {
            Client cible = i < ordre.size() ? ordre.get(i).client : atelier;
            minutes += distanceKm(courant, cible) / VITESSE_KMH * 60;
            if (i < indice) {
                minutes += MINUTES_PAR_ARRET;
            }
            courant = cible;
        }
        int m = (int) Math.round(minutes);
        return String.format(Locale.FRANCE, "%02d:%02d", m / 60, m % 60);
    }

    // ------------------------------------------------------------------ Suivi de la tournée

    public Colis prochainColis() {
        for (Colis c : boucle) {
            if (c.resultat == Colis.Resultat.A_LIVRER) {
                return c;
            }
        }
        return null;
    }

    public Colis colisParId(String id) {
        for (Colis c : colis) {
            if (c.id.equals(id)) {
                return c;
            }
        }
        throw new IllegalArgumentException(id);
    }

    public int nbLivres() {
        return compter(Colis.Resultat.LIVRE);
    }

    public int nbNonLivres() {
        return compter(Colis.Resultat.NON_LIVRE);
    }

    public int nbTraites() {
        return nbLivres() + nbNonLivres();
    }

    private int compter(Colis.Resultat r) {
        int n = 0;
        for (Colis c : colis) {
            if (c.resultat == r) {
                n++;
            }
        }
        return n;
    }

    public int nbBonsEnAttente() {
        int n = 0;
        for (Colis c : colis) {
            if (c.envoi == Colis.Envoi.EN_ATTENTE) {
                n++;
            }
        }
        return n;
    }

    /** Livraison validée par la signature : renvoie l'état d'envoi simulé du bon. */
    public Colis.Envoi livrer(Colis c, String heure) {
        c.resultat = Colis.Resultat.LIVRE;
        c.heureLivraison = heure;
        for (Piece p : c.pieces) {
            p.livree = true;
        }
        nbEnvois++;
        c.envoi = nbEnvois == 2 ? Colis.Envoi.EN_ATTENTE : Colis.Envoi.ENVOYE;
        return c.envoi;
    }

    public void nonLivrer(Colis c, String motif) {
        c.resultat = Colis.Resultat.NON_LIVRE;
        c.motifNonLivre = motif;
    }

    /** Renvoie les bons en attente (retour de la connexion). */
    public int synchroniser() {
        int n = 0;
        for (Colis c : colis) {
            if (c.envoi == Colis.Envoi.EN_ATTENTE) {
                c.envoi = Colis.Envoi.ENVOYE;
                n++;
            }
        }
        return n;
    }

    // ------------------------------------------------------------------ Mise en forme

    public static String poids(double kg) {
        return kg == Math.rint(kg)
                ? String.format(Locale.FRANCE, "%d kg", (long) kg)
                : String.format(Locale.FRANCE, "%.1f kg", kg);
    }

    public static String km(double km) {
        return String.format(Locale.FRANCE, "%d km", Math.round(km));
    }

    public static String duree(int minutes) {
        return String.format(Locale.FRANCE, "%d h %02d", minutes / 60, minutes % 60);
    }

    public static String pluriel(int n, String singulier, String pluriel) {
        return n + " " + (n > 1 ? pluriel : singulier);
    }
}
