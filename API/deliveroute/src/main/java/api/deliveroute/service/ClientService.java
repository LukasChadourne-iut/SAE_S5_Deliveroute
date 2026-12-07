package api.deliveroute.service;

import api.deliveroute.model.Adresse;
import api.deliveroute.model.Client;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class ClientService {
    private List<Client> clients;

    public ClientService() throws IOException {
        clients = new ArrayList<>();
        clients.add(new Client(0,"Chadourne","Lukas", new Adresse("rue","rodez","12000",12.001,12.002)));
        clients.add(new Client(1,"Auge","Romain", new Adresse("rue","rodez","12000",12.001,12.002)));
        clients.add(new Client(2,"Sauvaire","Leo", new Adresse("rue","rodez","12000",12.001,12.002)));
    }

    public List<Client> getClients() {
        return clients;
    }

    public Client getClient(int id) {
        return clients.get(id);
    }

    public void addClient(int data) {
        clients.add(new Client(3,"Capelle","Nathan", new Adresse("rue","rodez","12000",12.001,12.002)));
    }

    public void updateClient(int id, int data) {
        clients.get(id).setAdresse(new Adresse("rue","albi","81000",12.001,12.002));
    }

    public void deleteClient(int id) {
        clients.remove(id);
    }
}
