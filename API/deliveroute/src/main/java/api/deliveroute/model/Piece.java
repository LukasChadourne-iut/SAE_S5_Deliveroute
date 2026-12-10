package api.deliveroute.model;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "modelePiece")
public class Piece {

    @Id
    private String reference;
    private String designation;
    private float poids;

    // Constructeur vide OBLIGATOIRE pour Spring Data / Jackson
    public Piece() {
    }

    public Piece(String designation, float poids) {
        this.designation = designation;
        this.poids = poids;
    }

    public String getReference() {
        return reference;
    }
    public void setReference(String reference) {this.reference = reference;}

    public String getDesignation() {
        return designation;
    }
    public void setDesignation(String designation) {this.designation = designation;}

    public float getPoids() {
        return poids;
    }
    public void setPoids(float poids) {this.poids = poids;}
}
