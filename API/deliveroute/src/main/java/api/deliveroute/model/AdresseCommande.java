package api.deliveroute.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
public class AdresseCommande {
    private double latitude;
    private double longitude;

    public AdresseCommande(){};
    public AdresseCommande(
            double latitude,
            double longitude
    ) {
        this.latitude = latitude;
        this.longitude = longitude;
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
