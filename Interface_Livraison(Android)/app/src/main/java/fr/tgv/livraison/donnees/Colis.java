package fr.tgv.livraison.donnees;

import java.util.Arrays;
import java.util.List;

/**
 * Colis de la tournée (tournee.arrets[].colis[]) : une ou plusieurs pièces d'une même commande,
 * pour un seul client. Porte aussi le résultat de la livraison et l'état d'envoi de son bon.
 */
public final class Colis {

    public enum Resultat { A_LIVRER, LIVRE, NON_LIVRE }

    public enum Envoi { AUCUN, ENVOYE, EN_ATTENTE }

    public final String id;
    public final String numeroBon;
    public final Client client;
    public final String commande;
    public final String datePrevue;
    public final List<Piece> pieces;

    public Resultat resultat = Resultat.A_LIVRER;
    public Envoi envoi = Envoi.AUCUN;
    public String motifNonLivre;
    public String heureLivraison;

    public Colis(String id, String numeroBon, Client client, String commande, String datePrevue,
                 Piece... pieces) {
        this.id = id;
        this.numeroBon = numeroBon;
        this.client = client;
        this.commande = commande;
        this.datePrevue = datePrevue;
        this.pieces = Arrays.asList(pieces);
    }

    public double poids() {
        double total = 0;
        for (Piece p : pieces) {
            total += p.poids;
        }
        return total;
    }
}
