package api.deliveroute.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
public class Adresse {
    private String rue;
    private String ville;
    private String codePostal;
    private double latitude;
    private double longitude;

    public Adresse(){};
    public Adresse(
            String rue,
            String ville,
            String codePostal,
            double latitude,
            double longitude
    ) {
        this.rue = rue;
        this.ville = ville;
        this.codePostal = codePostal;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getRue() {
        return rue;
    }
    public void setRue(String newRue) {
        this.rue = newRue;
    }

    public String getVille() {
        return ville;
    }
    public void setVille(String newVille) {
        this.ville = newVille;
    }

    public String getCodePostal() {
        return codePostal;
    }

    public void setCodePostal(String newCodePostal) {
        this.codePostal = newCodePostal;
    }

    public double getLatitude() {
        return latitude;
    }

    public void getLatitude(double newLatitude) {
        this.latitude = newLatitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void getLongitude(double newLongitude) {
        this.longitude = newLongitude;
    }

}
