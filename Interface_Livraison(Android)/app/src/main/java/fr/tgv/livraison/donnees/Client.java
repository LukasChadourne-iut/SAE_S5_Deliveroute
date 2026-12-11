package fr.tgv.livraison.donnees;

import java.util.Locale;

/**
 * Client destinataire (copie figée enregistrée dans tournee.arrets[].client).
 * Sert aussi pour l'atelier, point de départ et de retour de la tournée.
 */
public final class Client {

    public final String nom;
    public final String prenom;
    public final String rue;
    public final String codePostal;
    public final String ville;
    public final double latitude;
    public final double longitude;

    public Client(String prenom, String nom, String rue, String codePostal, String ville,
                  double latitude, double longitude) {
        this.prenom = prenom;
        this.nom = nom;
        this.rue = rue;
        this.codePostal = codePostal;
        this.ville = ville;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String nomComplet() {
        return prenom.isEmpty() ? nom : prenom + " " + nom;
    }

    public String initiales() {
        String p = prenom.isEmpty() ? "" : prenom.substring(0, 1);
        return (p + nom.charAt(0)).toUpperCase(Locale.FRANCE);
    }

    /** « 12 rue du Port, Brumath » */
    public String adresseCourte() {
        return rue + ", " + ville;
    }

    /** « 12 rue du Port, 67170 Brumath » */
    public String adresseComplete() {
        return rue + ", " + codePostal + " " + ville;
    }
}
