package api.deliveroute.model;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "client")
public class Client {

    @Id
    private String id;
    private String nom;
    private String prenom;
    private Adresse adresse;

    // Constructeur vide OBLIGATOIRE pour Spring Data / Jackson
    public Client() {
    }

    public Client(String nom, String prenom, Adresse adresse) {
        this.nom = nom;
        this.prenom = prenom;
        this.adresse = adresse;
    }

    public String getId() {
        return this.id;
    }
    public void setId(String id) {this.id = id;}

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
