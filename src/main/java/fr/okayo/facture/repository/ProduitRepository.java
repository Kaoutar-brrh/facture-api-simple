package fr.okayo.facture.repository;

import fr.okayo.facture.entity.Produit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProduitRepository extends JpaRepository<Produit, Integer> {
    // findAll(), findById(), save(), deleteById() sont disponibles gratuitement
}
