package api.deliveroute.service;

import api.deliveroute.model.Adresse;
import api.deliveroute.model.Client;
import api.deliveroute.repository.ClientRepository;
import api.deliveroute.request.ClientRequest;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ClientService {
    private final ClientRepository clientRepository;

    // Spring injecte automatiquement le repository ici
    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    // Récupérer tous les clients de MongoDB
    public List<Client> getClients() {
        return clientRepository.findAll();
    }

    // Récupérer un client par son ID unique
    public Optional<Client> getClient(String id) {
        return clientRepository.findById(id);
    }

    // Ajouter un client
    public Client addClient(String nom, String prenom, Adresse adresse) {

        // 1. On crée un nouvel objet Client avec les données reçues
        Client nouveauClient = new Client(nom, prenom, adresse);
        
        // 2. On demande à Spring Data de le sauvegarder directement dans MongoDB
        return clientRepository.save(nouveauClient);
}


    // Mettre à jour un client existant
    public Client updateClient(String id, ClientRequest clientRequest) {
        return clientRepository.findById(id).map(client -> {
            client.setNom(clientRequest.nom());
            client.setPrenom(clientRequest.prenom());
            client.setAdresse(clientRequest.adresse());
            return clientRepository.save(client);
        }).orElseThrow(() -> new RuntimeException("Client non trouvé avec l'id : " + id));
    }

    // Supprimer un client de la base de données
    public void deleteClient(String id) {
        clientRepository.deleteById(id);
    }
}
