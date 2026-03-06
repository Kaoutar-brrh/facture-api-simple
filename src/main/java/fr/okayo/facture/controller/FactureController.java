package fr.okayo.facture.controller;

import fr.okayo.facture.dto.FactureDto;
import fr.okayo.facture.service.FactureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/factures")
@Tag(name = "Factures")
public class FactureController {

    private final FactureService factureService;

    public FactureController(FactureService factureService) {
        this.factureService = factureService;
    }

    @PostMapping
    @Operation(summary = "Créer une nouvelle facture")
    public ResponseEntity<FactureDto.Response> creer(@Valid @RequestBody FactureDto.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(factureService.creerFacture(request));
    }

    @GetMapping
    @Operation(summary = "Lister toutes les factures")
    public ResponseEntity<List<FactureDto.Response>> lister() {
        return ResponseEntity.ok(factureService.getToutesLesFactures());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir une facture par son ID")
    public ResponseEntity<FactureDto.Response> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(factureService.getFacture(id));
    }

    @GetMapping("/client/{idClient}")
    @Operation(summary = "Lister les factures d'un client")
    public ResponseEntity<List<FactureDto.Response>> getParClient(@PathVariable Integer idClient) {
        return ResponseEntity.ok(factureService.getFacturesParClient(idClient));
    }
}
