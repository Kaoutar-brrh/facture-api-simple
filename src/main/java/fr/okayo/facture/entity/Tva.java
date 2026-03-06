package fr.okayo.facture.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "tva")
public class Tva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idTva;

    @Column(nullable = false)
    private BigDecimal taux;

    @Column(nullable = false)
    private LocalDate dateDebut;

    private LocalDate dateFin;

    public Integer getIdTva() { return idTva; }
    public void setIdTva(Integer idTva) { this.idTva = idTva; }

    public BigDecimal getTaux() { return taux; }
    public void setTaux(BigDecimal taux) { this.taux = taux; }

    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }

    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }
}
