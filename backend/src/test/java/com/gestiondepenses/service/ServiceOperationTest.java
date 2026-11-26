package com.gestiondepenses.service;

import com.gestiondepenses.dto.DepenseRequest;
import com.gestiondepenses.dto.DepenseResponse;
import com.gestiondepenses.dto.RevenuRequest;
import com.gestiondepenses.dto.RevenuResponse;
import com.gestiondepenses.entity.Categorie;
import com.gestiondepenses.entity.Depense;
import com.gestiondepenses.entity.OperationFinanciere;
import com.gestiondepenses.entity.Revenu;
import com.gestiondepenses.entity.Utilisateur;
import com.gestiondepenses.exception.RessourceIntrouvableException;
import com.gestiondepenses.mapper.OperationMapper;
import com.gestiondepenses.repository.CategorieRepository;
import com.gestiondepenses.repository.OperationRepository;
import com.gestiondepenses.repository.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static com.gestiondepenses.OperationsDeTest.details;
import static com.gestiondepenses.OperationsDeTest.unUtilisateur;
import static com.gestiondepenses.OperationsDeTest.uneDepense;
import static com.gestiondepenses.OperationsDeTest.unRevenu;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServiceOperationTest {

    private static final Long ID_UTILISATEUR = 1L;

    @Mock
    private OperationRepository operationRepository;
    @Mock
    private CategorieRepository categorieRepository;
    @Mock
    private UtilisateurRepository utilisateurRepository;

    private ServiceOperation service;
    private Utilisateur utilisateur;

    @BeforeEach
    void preparer() {
        service = new ServiceOperation(operationRepository, categorieRepository,
                utilisateurRepository, new OperationMapper());
        utilisateur = unUtilisateur();
    }

    @Test
    void ajouterRevenu_enregistreLeRevenu() {
        when(utilisateurRepository.findById(ID_UTILISATEUR)).thenReturn(Optional.of(utilisateur));
        when(operationRepository.save(any(OperationFinanciere.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RevenuResponse reponse = service.ajouterRevenu(ID_UTILISATEUR,
                new RevenuRequest(new BigDecimal("1500.00"), LocalDate.of(2026, 11, 1), "Salaire", "Employeur"));

        assertThat(reponse.montant()).isEqualByComparingTo("1500.00");
        assertThat(reponse.source()).isEqualTo("Employeur");
    }

    @Test
    void ajouterDepense_associeLaCategorie() {
        Categorie categorie = new Categorie("Transport", "Bus", "#0d6efd", utilisateur);
        when(utilisateurRepository.findById(ID_UTILISATEUR)).thenReturn(Optional.of(utilisateur));
        when(categorieRepository.findByIdCategorieAndUtilisateur_IdUtilisateur(5L, ID_UTILISATEUR))
                .thenReturn(Optional.of(categorie));
        when(operationRepository.save(any(OperationFinanciere.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DepenseResponse reponse = service.ajouterDepense(ID_UTILISATEUR,
                new DepenseRequest(new BigDecimal("12.50"), LocalDate.of(2026, 11, 2), "Ticket", 5L));

        assertThat(reponse.nomCategorie()).isEqualTo("Transport");
    }

    @Test
    void ajouterDepense_refuseUneCategorieQuiNeLuiAppartientPas() {
        when(utilisateurRepository.findById(ID_UTILISATEUR)).thenReturn(Optional.of(utilisateur));
        when(categorieRepository.findByIdCategorieAndUtilisateur_IdUtilisateur(99L, ID_UTILISATEUR))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.ajouterDepense(ID_UTILISATEUR,
                new DepenseRequest(BigDecimal.TEN, LocalDate.now(), null, 99L)))
                .isInstanceOf(RessourceIntrouvableException.class);
    }

    @Test
    void modifierRevenu_changeLesChamps() {
        Revenu revenu = unRevenu(utilisateur, "100", LocalDate.of(2026, 11, 1), "Ancien");
        when(operationRepository.findByIdOperationAndUtilisateur_IdUtilisateur(7L, ID_UTILISATEUR))
                .thenReturn(Optional.of(revenu));
        when(operationRepository.save(any(OperationFinanciere.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RevenuResponse reponse = service.modifierRevenu(ID_UTILISATEUR, 7L,
                new RevenuRequest(new BigDecimal("250"), LocalDate.of(2026, 11, 5), "Nouveau", "B"));

        assertThat(reponse.montant()).isEqualByComparingTo("250");
        assertThat(reponse.source()).isEqualTo("B");
        assertThat(reponse.description()).isEqualTo("Nouveau");
    }

    @Test
    void modifierRevenu_refuseUneDepense() {
        Depense depense = uneDepense(utilisateur, "10", LocalDate.now(), "x");
        when(operationRepository.findByIdOperationAndUtilisateur_IdUtilisateur(7L, ID_UTILISATEUR))
                .thenReturn(Optional.of(depense));

        assertThatThrownBy(() -> service.modifierRevenu(ID_UTILISATEUR, 7L,
                new RevenuRequest(BigDecimal.ONE, LocalDate.now(), null, "S")))
                .isInstanceOf(RessourceIntrouvableException.class);
    }

    @Test
    void supprimerOperation_supprimeQuandElleExiste() {
        Revenu revenu = unRevenu(utilisateur, "10", LocalDate.now(), null);
        when(operationRepository.findByIdOperationAndUtilisateur_IdUtilisateur(3L, ID_UTILISATEUR))
                .thenReturn(Optional.of(revenu));

        service.supprimerOperation(ID_UTILISATEUR, 3L);

        verify(operationRepository).delete(revenu);
    }

    @Test
    void supprimerOperation_echoueSiElleNExistePas() {
        when(operationRepository.findByIdOperationAndUtilisateur_IdUtilisateur(3L, ID_UTILISATEUR))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.supprimerOperation(ID_UTILISATEUR, 3L))
                .isInstanceOf(RessourceIntrouvableException.class);
    }
}
