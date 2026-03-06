package fr.okayo.facture.controller;

import fr.okayo.facture.entity.Produit;
import fr.okayo.facture.repository.ProduitRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/produits")
@Tag(name = "Produits")
public class ProduitController {

    private final ProduitRepository produitRepository;

    public ProduitController(ProduitRepository produitRepository) {
        this.produitRepository = produitRepository;
    }

    @GetMapping
    @Operation(summary = "Lister tous les produits")
    public List<Produit> lister() {
        return produitRepository.findAll();
    }

    @PostMapping
    @Operation(summary = "Ajouter un produit")
    public ResponseEntity<Produit> creer(@RequestBody Produit produit) {
        return ResponseEntity.status(HttpStatus.CREATED).body(produitRepository.save(produit));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un produit")
    public ResponseEntity<Produit> modifier(@PathVariable Integer id, @RequestBody Produit produit) {
        if (!produitRepository.existsById(id)) return ResponseEntity.notFound().build();
        produit.setIdProduit(id);
        return ResponseEntity.ok(produitRepository.save(produit));
    }
}
