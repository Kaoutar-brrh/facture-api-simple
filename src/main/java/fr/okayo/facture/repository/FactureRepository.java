package fr.okayo.facture.repository;

import fr.okayo.facture.entity.Facture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FactureRepository extends JpaRepository<Facture, Integer> {
    Optional<Facture> findByReference(String reference);
    boolean existsByReference(String reference);
    List<Facture> findByClientIdClient(Integer idClient);
}
