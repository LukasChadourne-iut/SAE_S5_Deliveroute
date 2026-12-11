package fr.tgv.livraison.donnees;

/**
 * Pièce emballée dans un colis : copie du modèle du catalogue (référence, désignation, poids)
 * et suivi de fabrication (commande.pieces[]).
 */
public final class Piece {

    public final String numero;
    public final String designation;
    public final double poids;
    public final String commande;
    public final String dateFabrication;
    public boolean livree;

    public Piece(String numero, String designation, double poids, String commande,
                 String dateFabrication) {
        this.numero = numero;
        this.designation = designation;
        this.poids = poids;
        this.commande = commande;
        this.dateFabrication = dateFabrication;
    }

    /** État affiché : les pièces chargées sont fabriquées, puis livrées. */
    public String libelleEtat() {
        return livree ? "Livrée" : "Fabriquée";
    }
}
