package api.deliveroute.model;

public class Adresse {
    private String rue;
    private String ville;
    private String codePostal;
    private double latitude;
    private double longitude;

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

    public String getVille() {
        return ville;
    }

    public String getCodePostal() {
        return codePostal;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }
}
