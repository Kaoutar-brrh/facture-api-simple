package fr.okayo.facture.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class FactureDto {

    // Ce que l'utilisateur envoie pour créer une facture
    public static class Request {
        @NotBlank(message = "La référence est obligatoire")
        private String reference;

        @NotNull(message = "La date de facturation est obligatoire")
        private LocalDate dateFacture;

        private LocalDate dateEcheance;

        @NotNull(message = "Le client est obligatoire")
        private Integer idClient;

        @NotNull @Size(min = 1, message = "Au moins une ligne est requise")
        private List<LigneRequest> lignes;

        public String getReference() { return reference; }
        public void setReference(String reference) { this.reference = reference; }

        public LocalDate getDateFacture() { return dateFacture; }
        public void setDateFacture(LocalDate dateFacture) { this.dateFacture = dateFacture; }

        public LocalDate getDateEcheance() { return dateEcheance; }
        public void setDateEcheance(LocalDate dateEcheance) { this.dateEcheance = dateEcheance; }

        public Integer getIdClient() { return idClient; }
        public void setIdClient(Integer idClient) { this.idClient = idClient; }

        public List<LigneRequest> getLignes() { return lignes; }
        public void setLignes(List<LigneRequest> lignes) { this.lignes = lignes; }
    }

    // Chaque ligne dans la requête
    public static class LigneRequest {
        private Integer idProduit;
        private String designation;

        @NotNull @DecimalMin("0.0")
        private BigDecimal prixUnitaireHt;

        @NotNull @Min(1)
        private Integer quantite;

        @NotNull @DecimalMin("0.0")
        private BigDecimal tauxTva;

        public Integer getIdProduit() { return idProduit; }
        public void setIdProduit(Integer idProduit) { this.idProduit = idProduit; }

        public String getDesignation() { return designation; }
        public void setDesignation(String designation) { this.designation = designation; }

        public BigDecimal getPrixUnitaireHt() { return prixUnitaireHt; }
        public void setPrixUnitaireHt(BigDecimal prixUnitaireHt) { this.prixUnitaireHt = prixUnitaireHt; }

        public Integer getQuantite() { return quantite; }
        public void setQuantite(Integer quantite) { this.quantite = quantite; }

        public BigDecimal getTauxTva() { return tauxTva; }
        public void setTauxTva(BigDecimal tauxTva) { this.tauxTva = tauxTva; }
    }

    // Ce que l'API renvoie
    public static class Response {
        private Integer idFacture;
        private String reference;
        private LocalDate dateFacture;
        private LocalDate dateEcheance;
        private String nomClient;
        private String codeClient;
        private BigDecimal totalHt;
        private BigDecimal totalTva;
        private BigDecimal totalTtc;
        private List<LigneResponse> lignes;

        public Integer getIdFacture() { return idFacture; }
        public void setIdFacture(Integer idFacture) { this.idFacture = idFacture; }

        public String getReference() { return reference; }
        public void setReference(String reference) { this.reference = reference; }

        public LocalDate getDateFacture() { return dateFacture; }
        public void setDateFacture(LocalDate dateFacture) { this.dateFacture = dateFacture; }

        public LocalDate getDateEcheance() { return dateEcheance; }
        public void setDateEcheance(LocalDate dateEcheance) { this.dateEcheance = dateEcheance; }

        public String getNomClient() { return nomClient; }
        public void setNomClient(String nomClient) { this.nomClient = nomClient; }

        public String getCodeClient() { return codeClient; }
        public void setCodeClient(String codeClient) { this.codeClient = codeClient; }

        public BigDecimal getTotalHt() { return totalHt; }
        public void setTotalHt(BigDecimal totalHt) { this.totalHt = totalHt; }

        public BigDecimal getTotalTva() { return totalTva; }
        public void setTotalTva(BigDecimal totalTva) { this.totalTva = totalTva; }

        public BigDecimal getTotalTtc() { return totalTtc; }
        public void setTotalTtc(BigDecimal totalTtc) { this.totalTtc = totalTtc; }

        public List<LigneResponse> getLignes() { return lignes; }
        public void setLignes(List<LigneResponse> lignes) { this.lignes = lignes; }
    }

    // Chaque ligne dans la réponse
    public static class LigneResponse {
        private String designation;
        private BigDecimal prixUnitaireHt;
        private Integer quantite;
        private BigDecimal tauxTva;
        private BigDecimal totalHt;
        private BigDecimal totalTtc;

        public String getDesignation() { return designation; }
        public void setDesignation(String designation) { this.designation = designation; }

        public BigDecimal getPrixUnitaireHt() { return prixUnitaireHt; }
        public void setPrixUnitaireHt(BigDecimal prixUnitaireHt) { this.prixUnitaireHt = prixUnitaireHt; }

        public Integer getQuantite() { return quantite; }
        public void setQuantite(Integer quantite) { this.quantite = quantite; }

        public BigDecimal getTauxTva() { return tauxTva; }
        public void setTauxTva(BigDecimal tauxTva) { this.tauxTva = tauxTva; }

        public BigDecimal getTotalHt() { return totalHt; }
        public void setTotalHt(BigDecimal totalHt) { this.totalHt = totalHt; }

        public BigDecimal getTotalTtc() { return totalTtc; }
        public void setTotalTtc(BigDecimal totalTtc) { this.totalTtc = totalTtc; }
    }
}
