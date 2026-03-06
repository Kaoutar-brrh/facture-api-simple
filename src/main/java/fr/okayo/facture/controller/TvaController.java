package fr.okayo.facture.controller;

import fr.okayo.facture.entity.Tva;
import fr.okayo.facture.repository.TvaRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tva")
@Tag(name = "TVA")
public class TvaController {

    private final TvaRepository tvaRepository;

    public TvaController(TvaRepository tvaRepository) {
        this.tvaRepository = tvaRepository;
    }

    @GetMapping
    @Operation(summary = "Lister tous les taux TVA")
    public List<Tva> lister() {
        return tvaRepository.findAll();
    }

    @PostMapping
    @Operation(summary = "Créer un taux TVA")
    public ResponseEntity<Tva> creer(@RequestBody Tva tva) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tvaRepository.save(tva));
    }
}
