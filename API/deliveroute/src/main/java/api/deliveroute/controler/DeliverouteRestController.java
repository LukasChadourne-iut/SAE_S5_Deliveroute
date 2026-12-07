package api.deliveroute.controler;

import api.deliveroute.model.Client;
import api.deliveroute.service.ClientService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/deliveroute")
class DeliverouteRestController {
    private final ClientService clientService;

    public DeliverouteRestController(ClientService service) {
        this.clientService = service;
    }

    @GetMapping("/client")
    public ResponseEntity<List<Client>> getAllClient() throws IOException {
        // TODO ajouter l'appel a mongo db
        return ResponseEntity.ok(clientService.getClients());
    }

    @GetMapping("/client/{id}")
    public ResponseEntity<Client> getAllClient(@PathVariable int id) throws IOException {
        // TODO ajouter l'appel a mongo db
        Client client = clientService.getClient(id);
        return ResponseEntity.ok(client);
    }

    @PostMapping("/client")
    public ResponseEntity<Void> addClient(@RequestBody int data) {
        // TODO ajouter l'appel a mongo db avec validation des attributs
        clientService.addClient(data);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/client/{id}")
    public ResponseEntity<Void> updateClient(@PathVariable int id, @RequestBody int data) {
        // TODO ajouter l'appel a mongo db avec validation des attributs
        clientService.updateClient(id, data);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/client/{id}")
    public ResponseEntity<Void> deleteClient(@PathVariable int id) {
        // TODO ajouter l'appel a mongo db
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
