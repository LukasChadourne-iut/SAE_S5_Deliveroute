package api.deliveroute.controler;

import api.deliveroute.model.Adresse;
import api.deliveroute.model.Client;
import api.deliveroute.service.ClientService;
import api.deliveroute.request.ClientRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/deliveroute")
public class DeliverouteRestController {
    private final ClientService clientService;

    public DeliverouteRestController(ClientService service) {
        this.clientService = service;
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

    @PatchMapping("/piece/{id}")
    public ResponseEntity<Void> updatePiece(@PathVariable int id, @RequestBody int data) {
        // TODO ajouter l'appel a mongo db avec validation des attributs
        return ResponseEntity.noContent().build();
    }
    @PostMapping("/commande")
    public ResponseEntity<Void> addCommande(@RequestBody int data) {
        // TODO ajouter l'appel a mongo db avec validation des attributs
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/commande/{id}")
    public ResponseEntity<Void> updateCommande(@PathVariable int id, @RequestBody int data) {
        // TODO ajouter l'appel a mongo db avec validation des attributs
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/commande/{id}")
    public ResponseEntity<Void> deleteCommande(@PathVariable int id) {
        // TODO ajouter l'appel a mongo db
        return ResponseEntity.noContent().build();
    }
}
