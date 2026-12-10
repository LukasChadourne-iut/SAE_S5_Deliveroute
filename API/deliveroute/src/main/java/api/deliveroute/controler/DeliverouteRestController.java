package api.deliveroute.controler;

import api.deliveroute.model.Adresse;
import api.deliveroute.model.Client;
import api.deliveroute.service.ClientService;
import api.deliveroute.request.ClientRequest;
import api.deliveroute.model.Piece;
import api.deliveroute.service.PieceService;
import api.deliveroute.request.PieceRequest;
import api.deliveroute.model.Commande;
import api.deliveroute.service.CommandeService;
import api.deliveroute.request.CommandeRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/deliveroute")
public class DeliverouteRestController {
    private final ClientService clientService;
    private final PieceService pieceService;
    private final CommandeService commandeService;

    public DeliverouteRestController(ClientService clientService, PieceService pieceService, CommandeService commandeService) {
        this.clientService = clientService;
        this.pieceService = pieceService;
        this.commandeService = commandeService;
    }

    @GetMapping("/client")
    public ResponseEntity<List<Client>> getAllClient() {

        return ResponseEntity.ok(clientService.getClients());
    }

    @GetMapping("/client/{id}")
    public ResponseEntity<Client> getClientById (@PathVariable String id) {
        return clientService.getClient(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/client")
    public ResponseEntity<Client> addClient(@RequestBody Client client) {
        Client clientCree = clientService.addClient(client.getNom(), client.getPrenom(),client.getAdresse());
        return ResponseEntity.status(HttpStatus.CREATED).body(clientCree);
    }

    @PatchMapping("/client/{id}")
    public ResponseEntity<Client> updateClient(@PathVariable String id, @RequestBody ClientRequest client) {
        try {
            Client clientMisAJour = clientService.updateClient(id, client);
            return ResponseEntity.ok(clientMisAJour);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/client/{id}")
    public ResponseEntity<Void> deleteClient(@PathVariable String id) {
        clientService.deleteClient(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/piece")
    public ResponseEntity<List<Piece>> getAllPiece() {

        return ResponseEntity.ok(pieceService.getPieces());
    }

    @GetMapping("/piece/{id}")
    public ResponseEntity<Piece> getPieceById (@PathVariable String id) {
        return pieceService.getPieces(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PatchMapping("/piece/{id}")
    public ResponseEntity<Piece> updatePiece(@PathVariable String id, @RequestBody PieceRequest piece) {
        try {
            Piece pieceMisAJour = pieceService.updatePiece(id, piece);
            return ResponseEntity.ok(pieceMisAJour);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/commande")
    public ResponseEntity<List<Commande>> getAllCommande() {

        return ResponseEntity.ok(commandeService.getCommandes());
    }

    @GetMapping("/commande/{id}")
    public ResponseEntity<Commande> getCommandeById (@PathVariable String id) {
        return commandeService.getCommande(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/commande")
    public ResponseEntity<Commande> addCommande(@RequestBody Commande commande) {
        Commande commandeCree = commandeService.addCommande(commande.getDateLivraison(), commande.getStatus(), commande.getPieces(), commande.getClient(), commande.getPoidsTotale());
        return ResponseEntity.status(HttpStatus.CREATED).body(commandeCree);
    }

    @PatchMapping("/commande/{id}")
    public ResponseEntity<Commande> updateCommande(@PathVariable String id, @RequestBody CommandeRequest commande) {
        try {
            Commande commandeMisAJour = commandeService.updateCommande(id, commande);
            return ResponseEntity.ok(commandeMisAJour);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/commande/{id}")
    public ResponseEntity<Commande> deleteCommande(@PathVariable String id) {
        commandeService.deleteCommande(id);
        return ResponseEntity.noContent().build();
    }
}
