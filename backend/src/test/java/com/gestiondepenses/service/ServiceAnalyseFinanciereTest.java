package com.gestiondepenses.service;

import com.gestiondepenses.entity.OperationFinanciere;
import com.gestiondepenses.entity.Utilisateur;
import com.gestiondepenses.pattern.valueobject.Periode;
import com.gestiondepenses.pattern.valueobject.ResumeFinancier;
import com.gestiondepenses.repository.OperationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static com.gestiondepenses.OperationsDeTest.unUtilisateur;
import static com.gestiondepenses.OperationsDeTest.uneDepense;
import static com.gestiondepenses.OperationsDeTest.unRevenu;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServiceAnalyseFinanciereTest {

    private static final Long ID_UTILISATEUR = 1L;

    @Mock
    private OperationRepository operationRepository;

    private ServiceAnalyseFinanciere service;
    private Utilisateur utilisateur;

    @BeforeEach
    void preparer() {
        service = new ServiceAnalyseFinanciere(operationRepository);
        utilisateur = unUtilisateur();
    }

    @Test
    void calculerResume_calculeSoldeEtTauxEpargne() {
        List<OperationFinanciere> operations = List.of(
                unRevenu(utilisateur, "1000", LocalDate.now(), "Salaire"),
                uneDepense(utilisateur, "250", LocalDate.now(), "Courses"),
                uneDepense(utilisateur, "150", LocalDate.now(), "Bus"));

        ResumeFinancier resume = service.calculerResume(operations);

        assertThat(resume.totalRevenus()).isEqualByComparingTo("1000");
        assertThat(resume.totalDepenses()).isEqualByComparingTo("400");
        assertThat(resume.solde()).isEqualByComparingTo("600");
        assertThat(resume.tauxEpargne()).isEqualByComparingTo("60");
    }

    @Test
    void calculerResume_sansRevenuLeTauxEstZero() {
        List<OperationFinanciere> operations = List.of(
                uneDepense(utilisateur, "50", LocalDate.now(), "Café"));

        ResumeFinancier resume = service.calculerResume(operations);

        assertThat(resume.solde()).isEqualByComparingTo("-50");
        assertThat(resume.tauxEpargne()).isEqualByComparingTo("0");
    }

    @Test
    void calculerResume_listeVideDonneDesZeros() {
        ResumeFinancier resume = service.calculerResume(List.of());

        assertThat(resume.solde()).isEqualByComparingTo("0");
    }

    @Test
    void calculerResumePeriode_utiliseLesTotauxDeLaBase() {
        Periode novembre = Periode.duMois(YearMonth.of(2026, 11));
        when(operationRepository.sommeRevenus(ID_UTILISATEUR, novembre.dateDebut(), novembre.dateFin()))
                .thenReturn(new BigDecimal("2000"));
        when(operationRepository.sommeDepenses(ID_UTILISATEUR, novembre.dateDebut(), novembre.dateFin()))
                .thenReturn(null); // aucune dépense : la base renvoie null

        ResumeFinancier resume = service.calculerResumePeriode(ID_UTILISATEUR, novembre);

        assertThat(resume.totalRevenus()).isEqualByComparingTo("2000");
        assertThat(resume.totalDepenses()).isEqualByComparingTo("0");
        assertThat(resume.solde()).isEqualByComparingTo("2000");
    }

    @Test
    void impactSurSolde_estPositifPourUnRevenuEtNegatifPourUneDepense() {
        OperationFinanciere revenu = unRevenu(utilisateur, "10", LocalDate.now(), null);
        OperationFinanciere depense = uneDepense(utilisateur, "10", LocalDate.now(), null);

        assertThat(revenu.impactSurSolde()).isEqualByComparingTo("10");
        assertThat(depense.impactSurSolde()).isEqualByComparingTo("-10");
    }
}
