package fr.okayo.facture.controller;

import fr.okayo.facture.entity.Client;
import fr.okayo.facture.repository.ClientRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
@Tag(name = "Clients")
public class ClientController {

    private final ClientRepository clientRepository;

    public ClientController(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @GetMapping
    @Operation(summary = "Lister tous les clients")
    public List<Client> lister() {
        return clientRepository.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir un client par son ID")
    public ResponseEntity<Client> getById(@PathVariable Integer id) {
        return clientRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Créer un client")
    public ResponseEntity<Client> creer(@RequestBody Client client) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clientRepository.save(client));
    }
}
