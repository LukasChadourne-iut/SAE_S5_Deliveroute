package api.deliveroute.repository;

import api.deliveroute.model.Commande;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CommandeRepository extends MongoRepository<Commande, String> {
    // Spring génère automatiquement toutes les requêtes basiques ici !
}