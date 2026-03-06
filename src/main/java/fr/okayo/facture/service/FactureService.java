package fr.okayo.facture.service;

import fr.okayo.facture.dto.FactureDto;
import fr.okayo.facture.entity.*;
import fr.okayo.facture.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
public class FactureService {

    private final FactureRepository factureRepository;
    private final ClientRepository clientRepository;
    private final ProduitRepository produitRepository;
    private final TvaRepository tvaRepository;

    public FactureService(FactureRepository factureRepository,
                          ClientRepository clientRepository,
                          ProduitRepository produitRepository,
                          TvaRepository tvaRepository) {
        this.factureRepository = factureRepository;
        this.clientRepository = clientRepository;
        this.produitRepository = produitRepository;
        this.tvaRepository = tvaRepository;
    }

    @Transactional
    public FactureDto.Response creerFacture(FactureDto.Request request) {

        if (factureRepository.existsByReference(request.getReference())) {
            throw new RuntimeException("La référence '" + request.getReference() + "' existe déjà.");
        }

        Client client = clientRepository.findById(request.getIdClient())
                .orElseThrow(() -> new RuntimeException("Client introuvable : " + request.getIdClient()));

        Facture facture = new Facture();
        facture.setReference(request.getReference());
        facture.setDateFacture(request.getDateFacture());
        facture.setDateEcheance(request.getDateEcheance());
        facture.setClient(client);

        BigDecimal totalHt  = BigDecimal.ZERO;
        BigDecimal totalTva = BigDecimal.ZERO;
        List<LigneFacture> lignes = new ArrayList<>();

        for (FactureDto.LigneRequest ligneReq : request.getLignes()) {

            String designation = ligneReq.getDesignation();
            Produit produit = null;

            if (ligneReq.getIdProduit() != null) {
                produit = produitRepository.findById(ligneReq.getIdProduit())
                        .orElseThrow(() -> new RuntimeException("Produit introuvable : " + ligneReq.getIdProduit()));
                if (designation == null || designation.isBlank()) {
                    designation = produit.getNomProduit();
                }
            }

            if (designation == null || designation.isBlank()) {
                throw new RuntimeException("Désignation obligatoire si aucun produit sélectionné.");
            }

            Tva tva = tvaRepository.findTauxEnVigueur(ligneReq.getTauxTva(), request.getDateFacture())
                    .orElseThrow(() -> new RuntimeException(
                            "Aucun taux TVA de " + ligneReq.getTauxTva() + "% trouvé pour cette date."));

            BigDecimal ligneHt = ligneReq.getPrixUnitaireHt()
                    .multiply(BigDecimal.valueOf(ligneReq.getQuantite()))
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal ligneTva = ligneHt
                    .multiply(ligneReq.getTauxTva().divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP))
                    .setScale(2, RoundingMode.HALF_UP);

            totalHt  = totalHt.add(ligneHt);
            totalTva = totalTva.add(ligneTva);

            LigneFacture ligne = new LigneFacture();
            ligne.setFacture(facture);
            ligne.setProduit(produit);
            ligne.setTva(tva);
            ligne.setDesignation(designation);
            ligne.setPrixUnitaireHt(ligneReq.getPrixUnitaireHt());
            ligne.setQuantite(ligneReq.getQuantite());
            ligne.setTauxTva(ligneReq.getTauxTva());
            ligne.setTotalHt(ligneHt);
            lignes.add(ligne);
        }

        facture.setTotalHt(totalHt);
        facture.setTotalTva(totalTva);
        facture.setTotalTtc(totalHt.add(totalTva));
        facture.getLignes().addAll(lignes);

        Facture sauvegardee = factureRepository.save(facture);
        return convertirEnResponse(sauvegardee);
    }

    public FactureDto.Response getFacture(Integer id) {
        Facture facture = factureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Facture introuvable : " + id));
        return convertirEnResponse(facture);
    }

    public List<FactureDto.Response> getToutesLesFactures() {
        return factureRepository.findAll().stream()
                .map(this::convertirEnResponse)
                .toList();
    }

    public List<FactureDto.Response> getFacturesParClient(Integer idClient) {
        return factureRepository.findByClientIdClient(idClient).stream()
                .map(this::convertirEnResponse)
                .toList();
    }

    public FactureDto.Response convertirEnResponse(Facture facture) {
        FactureDto.Response response = new FactureDto.Response();
        response.setIdFacture(facture.getIdFacture());
        response.setReference(facture.getReference());
        response.setDateFacture(facture.getDateFacture());
        response.setDateEcheance(facture.getDateEcheance());
        response.setNomClient(facture.getClient().getNom());
        response.setCodeClient(facture.getClient().getCodeClient());
        response.setTotalHt(facture.getTotalHt());
        response.setTotalTva(facture.getTotalTva());
        response.setTotalTtc(facture.getTotalTtc());

        List<FactureDto.LigneResponse> lignesResp = new ArrayList<>();
        for (LigneFacture ligne : facture.getLignes()) {
            BigDecimal tva = ligne.getTotalHt()
                    .multiply(ligne.getTauxTva().divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP))
                    .setScale(2, RoundingMode.HALF_UP);

            FactureDto.LigneResponse lr = new FactureDto.LigneResponse();
            lr.setDesignation(ligne.getDesignation());
            lr.setPrixUnitaireHt(ligne.getPrixUnitaireHt());
            lr.setQuantite(ligne.getQuantite());
            lr.setTauxTva(ligne.getTauxTva());
            lr.setTotalHt(ligne.getTotalHt());
            lr.setTotalTtc(ligne.getTotalHt().add(tva));
            lignesResp.add(lr);
        }
        response.setLignes(lignesResp);
        return response;
    }
}
