package api.deliveroute.repository;

import api.deliveroute.model.Piece;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PieceRepository extends MongoRepository<Piece, String> {
    // Spring génère automatiquement toutes les requêtes basiques ici !
}