package api.deliveroute.repository;

import api.deliveroute.model.Client;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClientRepository extends MongoRepository<Client, String> {
    // Spring génère automatiquement toutes les requêtes basiques ici !
}