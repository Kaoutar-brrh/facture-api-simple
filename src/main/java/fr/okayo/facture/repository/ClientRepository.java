package fr.okayo.facture.repository;

import fr.okayo.facture.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Integer> {
    // Spring génère automatiquement le SQL : SELECT * FROM client WHERE code_client = ?
    Optional<Client> findByCodeClient(String codeClient);
}
