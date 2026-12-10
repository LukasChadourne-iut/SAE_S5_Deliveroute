package api.deliveroute.request;

public record PieceRequest(
    String reference;
    String designation;
    float poids;
){}   