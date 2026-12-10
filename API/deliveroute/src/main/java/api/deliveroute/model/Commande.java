package api.deliveroute.model;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "commande")
public class Commande {

    @Id
    private String id;
    private String dateLivraison;
    private String status;
    private PieceCommande[] pieces;
    private ClientCommande client;
    private float poidsTotale;

    // Constructeur vide OBLIGATOIRE pour Spring Data / Jackson
    public Commande() {
    }

    public Commande(String dateLivraison, String status, PieceCommande[] pieces, ClientCommande client, float poidsTotale) {
        this.dateLivraison = dateLivraison;
        this.status = status;
        this.pieces = pieces;
        this.client = client;
        this.poidsTotale = poidsTotale;
    }

    public String getId() {
        return this.id;
    }
    public void setId(String id) {this.id = id;}

    public String getDateLivraison() {
        return dateLivraison;
    }

    public void setDateLivraison(String dateLivraison) {this.dateLivraison = dateLivraison;}

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {this.status = status;}

    public PieceCommande[] getPieces() {
        return pieces;
    }
    
    public void setPieces(PieceCommande[] pieces) {
        this.pieces = pieces;
    }

    public ClientCommande getClient() {
        return client;
    }
    
    public void setClient(ClientCommande client) {
        this.client = client;
    }

    public float getPoidsTotale() {
        return poidsTotale;
    }
    
    public void setPoidsTotale(float poidsTotale) {
        this.poidsTotale = poidsTotale;
    }

}
