package api.deliveroute.service;

import api.deliveroute.model.AdresseCommande;
import api.deliveroute.model.ClientCommande;
import api.deliveroute.model.Commande;
import api.deliveroute.repository.CommandeRepository;
import api.deliveroute.request.CommandeRequest;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CommandeService {
    private final CommandeRepository commandeRepository;

    // Spring injecte automatiquement le repository ici
    public CommandeService(CommandeRepository commandeRepository) {
        this.commandeRepository = commandeRepository;
    }

    // Récupérer tous les commandes de MongoDB
    public List<Commande> getCommandes() {
        return commandeRepository.findAll();
    }

    // Récupérer une commande par son ID unique
    public Optional<Commande> getCommande(String id) {
        return commandeRepository.findById(id);
    }

    // Ajouter une commande
    public Commande addCommande(String dateLivraison, String status, PieceCommande[] pieces, ClientCommande client, float poidsTotale) {

        // 1. On crée un nouvel objet Commande avec les données reçues
        Commande nouveauCommande = new Commande(dateLivraison, status, pieces, client, poidsTotale);
        
        // 2. On demande à Spring Data de le sauvegarder directement dans MongoDB
        return commandeRepository.save(nouveauCommande);
}


    // Mettre à jour un commande existant
    public Commande updateCommande(String id, CommandeRequest commandeRequest) {
        return commandeRepository.findById(id).map(commande -> {
            commande.setDateLivraison(commandeRequest.dateLivraison());
            commande.setStatus(commandeRequest.status());
            commande.setPieces(commandeRequest.pieces());
            commande.setClient(commandeRequest.client());
            commande.setPoidsTotale(commandeRequest.poidsTotale());
            return commandeRepository.save(commande);
        }).orElseThrow(() -> new RuntimeException("Commande non trouvé avec l'id : " + id));
    }

    // Supprimer un commande de la base de données
    public void deleteCommande(String id) {
        commandeRepository.deleteById(id);
    }
}
