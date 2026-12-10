package api.deliveroute.model;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

public class PieceCommande {

    private String designation;
    private float poids;
    private String dateFabrication;
    private String etat;

    // Constructeur vide OBLIGATOIRE pour Spring Data / Jackson
    public PieceCommande() {
    }

    public PieceCommande(String designation, float poids, String dateFabrication, String etat) {
        this.designation = designation;
        this.poids = poids;
        this.dateFabrication = dateFabrication;
        this.etat = etat;
    }

    public String getDesignation() {
        return designation;
    }
    public void setDesignation(String designation) {this.designation = designation;}

    public float getPoids() {
        return poids;
    }
    public void setPoids(float poids) {this.poids = poids;}

    public String getDateFabrication() {
        return dateFabrication;
    }
    public void setDateFabrication(String dateFabrication) {this.dateFabrication = dateFabrication;}

    public float getEtat() {
        return etat;
    }
    public void setEtat(float etat) {this.etat = etat;}
}
