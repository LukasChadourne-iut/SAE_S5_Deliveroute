package api.deliveroute.request;
import api.deliveroute.model.PieceCommande;
import api.deliveroute.model.ClientCommande;

public record CommandeRequest(
    String dateLivraison;
    String status;
    PieceCommande[] pieces;
    ClientCommande client;
    float poidsTotale;
){}   