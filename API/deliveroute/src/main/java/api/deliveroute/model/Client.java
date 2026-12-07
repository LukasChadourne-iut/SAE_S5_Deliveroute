package api.deliveroute.model;

public class Client {
    private int id;
    private String nom;
    private String prenom;
    private Adresse adresse;

    public Client(int id, String nom, String prenom, Adresse adresse) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.adresse = adresse;
    }

    public int getId() {
        return this.id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public Adresse getAdresse() {
        return adresse;
    }

    public void setAdresse(Adresse newAdresse) {
        adresse = newAdresse;
    }
}
