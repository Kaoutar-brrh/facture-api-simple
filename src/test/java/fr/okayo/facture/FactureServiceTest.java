package fr.okayo.facture;

import fr.okayo.facture.dto.FactureDto;
import fr.okayo.facture.entity.*;
import fr.okayo.facture.repository.*;
import fr.okayo.facture.service.FactureService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FactureServiceTest {

    @Mock private FactureRepository factureRepository;
    @Mock private ClientRepository clientRepository;
    @Mock private ProduitRepository produitRepository;
    @Mock private TvaRepository tvaRepository;

    @InjectMocks
    private FactureService factureService;

    private Client clientTest;
    private Produit produitTest;
    private Tva tvaTest;

    @BeforeEach
    void setUp() {
        clientTest = new Client();
        clientTest.setIdClient(1);
        clientTest.setCodeClient("CU2203-0005");
        clientTest.setNom("Mon client SAS");

        produitTest = new Produit();
        produitTest.setIdProduit(1);
        produitTest.setNomProduit("Mon produit C");

        tvaTest = new Tva();
        tvaTest.setIdTva(1);
        tvaTest.setTaux(new BigDecimal("20.00"));
        tvaTest.setDateDebut(LocalDate.of(2014, 1, 1));
    }

    // ── TEST 1 : les totaux sont bien calculés ────────────────────────────────
    @Test
    void creerFacture_doitCalculerLesTotauxCorrectement() {

        when(factureRepository.existsByReference("2022-0025")).thenReturn(false);
        when(clientRepository.findById(1)).thenReturn(Optional.of(clientTest));
        when(produitRepository.findById(1)).thenReturn(Optional.of(produitTest));
        when(tvaRepository.findTauxEnVigueur(any(), any())).thenReturn(Optional.of(tvaTest));
        when(factureRepository.save(any(Facture.class))).thenAnswer(invocation -> {
            Facture f = invocation.getArgument(0);
            f.setIdFacture(1);
            return f;
        });

        FactureDto.LigneRequest ligne = new FactureDto.LigneRequest();
        ligne.setIdProduit(1);
        ligne.setPrixUnitaireHt(new BigDecimal("70000.00"));
        ligne.setQuantite(1);
        ligne.setTauxTva(new BigDecimal("20.00"));

        FactureDto.Request request = new FactureDto.Request();
        request.setReference("2022-0025");
        request.setDateFacture(LocalDate.of(2018, 7, 26));
        request.setDateEcheance(LocalDate.of(2018, 7, 31));
        request.setIdClient(1);
        request.setLignes(List.of(ligne));

        FactureDto.Response response = factureService.creerFacture(request);

        assertThat(response.getTotalHt()).isEqualByComparingTo("70000.00");
        assertThat(response.getTotalTva()).isEqualByComparingTo("14000.00");
        assertThat(response.getTotalTtc()).isEqualByComparingTo("84000.00");
    }

    // ── TEST 2 : référence en doublon ─────────────────────────────────────────
    @Test
    void creerFacture_doitEchouerSiReferenceExisteDeja() {

        when(factureRepository.existsByReference("2022-0025")).thenReturn(true);

        FactureDto.Request request = new FactureDto.Request();
        request.setReference("2022-0025");
        request.setDateFacture(LocalDate.now());
        request.setIdClient(1);
        request.setLignes(List.of());

        assertThatThrownBy(() -> factureService.creerFacture(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("2022-0025");
    }

    // ── TEST 3 : snapshot — la facture garde l'ancien nom même si le catalogue change ──
    @Test
    void creerFacture_laDesignationResteIdentiqueMemeSiLeProduitChange() {

        // Le produit s'appelle "Mon produit C" au moment de la facturation
        produitTest.setNomProduit("Mon produit C");

        when(factureRepository.existsByReference(any())).thenReturn(false);
        when(clientRepository.findById(1)).thenReturn(Optional.of(clientTest));
        when(produitRepository.findById(1)).thenReturn(Optional.of(produitTest));
        when(tvaRepository.findTauxEnVigueur(any(), any())).thenReturn(Optional.of(tvaTest));
        when(factureRepository.save(any())).thenAnswer(i -> {
            Facture f = i.getArgument(0);
            f.setIdFacture(1);
            return f;
        });

        FactureDto.LigneRequest ligne = new FactureDto.LigneRequest();
        ligne.setIdProduit(1);
        ligne.setPrixUnitaireHt(new BigDecimal("100.00"));
        ligne.setQuantite(1);
        ligne.setTauxTva(new BigDecimal("20.00"));

        FactureDto.Request request = new FactureDto.Request();
        request.setReference("TEST-SNAPSHOT");
        request.setDateFacture(LocalDate.now());
        request.setIdClient(1);
        request.setLignes(List.of(ligne));

        // On crée la facture → "Mon produit C" est copié dans la ligne
        FactureDto.Response factureCree = factureService.creerFacture(request);

        // On simule un changement de nom dans le catalogue APRÈS la facturation
        produitTest.setNomProduit("Nouveau nom du produit");

        // La facture doit garder l'ANCIEN nom — c'est le snapshot
        assertThat(factureCree.getLignes().get(0).getDesignation())
                .isEqualTo("Mon produit C")
                .isNotEqualTo("Nouveau nom du produit");
    }
}