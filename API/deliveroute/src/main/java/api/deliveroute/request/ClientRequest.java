package api.deliveroute.request;
import api.deliveroute.model.Adresse;

public record ClientRequest(
    String nom,
    String prenom,
    Adresse adresse
){}   