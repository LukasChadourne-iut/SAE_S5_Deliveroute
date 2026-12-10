package api.deliveroute.model;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

public class ClientCommande {

    private String nom;
    private String prenom;
    private AdresseCommande adresse;

    // Constructeur vide OBLIGATOIRE pour Spring Data / Jackson
    public ClientCommande() {
    }

    public ClientCommande(String nom, String prenom, Adresse adresse) {
        this.nom = nom;
        this.prenom = prenom;
        this.adresse = adresse;
    }

    public String getNom() {
        return nom;
    }
    public void setNom(String nom) {this.nom = nom;}

    public String getPrenom() {
        return prenom;
    }
    public void setPrenom(String prenom) {this.prenom = prenom;}

    public Adresse getAdresse() {
        return adresse;
    }
    public void setAdresse(Adresse newAdresse) {
        adresse = newAdresse;
    }

}
