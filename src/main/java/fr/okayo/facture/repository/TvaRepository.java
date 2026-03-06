package fr.okayo.facture.repository;

import fr.okayo.facture.entity.Tva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface TvaRepository extends JpaRepository<Tva, Integer> {

    // Trouve le taux TVA en vigueur à une date donnée
    // Ex : TVA 20% valide depuis le 01/01/2014 jusqu'à aujourd'hui
    @Query("""
        SELECT t FROM Tva t
        WHERE t.taux = :taux
          AND t.dateDebut <= :date
          AND (t.dateFin IS NULL OR t.dateFin >= :date)
        ORDER BY t.dateDebut DESC
        LIMIT 1
    """)
    Optional<Tva> findTauxEnVigueur(@Param("taux") BigDecimal taux,
                                     @Param("date") LocalDate date);
}
