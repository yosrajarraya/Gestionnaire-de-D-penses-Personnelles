package com.gestiondepenses.service;

import com.gestiondepenses.dto.CategorieRequest;
import com.gestiondepenses.dto.CategorieResponse;
import com.gestiondepenses.entity.Categorie;
import com.gestiondepenses.entity.Utilisateur;
import com.gestiondepenses.exception.ConflitException;
import com.gestiondepenses.mapper.CategorieMapper;
import com.gestiondepenses.repository.CategorieRepository;
import com.gestiondepenses.repository.OperationRepository;
import com.gestiondepenses.repository.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServiceCategorieTest {

    private static final Long ID_UTILISATEUR = 1L;

    @Mock
    private CategorieRepository categorieRepository;
    @Mock
    private UtilisateurRepository utilisateurRepository;
    @Mock
    private OperationRepository operationRepository;

    private ServiceCategorie service;
    private Utilisateur utilisateur;

    @BeforeEach
    void preparer() {
        service = new ServiceCategorie(categorieRepository, utilisateurRepository,
                operationRepository, new CategorieMapper());
        utilisateur = new Utilisateur("Sara", "sara@mail.com", "HASH");
    }

    @Test
    void creerCategorie_enregistreLaCategorie() {
        when(utilisateurRepository.findById(ID_UTILISATEUR)).thenReturn(Optional.of(utilisateur));
        when(categorieRepository.existsByUtilisateur_IdUtilisateurAndNomIgnoreCase(ID_UTILISATEUR, "Sport"))
                .thenReturn(false);
        when(categorieRepository.save(any(Categorie.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CategorieResponse reponse = service.creerCategorie(ID_UTILISATEUR,
                new CategorieRequest("Sport", "Salle de sport", "#ff0000"));

        assertThat(reponse.nom()).isEqualTo("Sport");
        assertThat(reponse.couleur()).isEqualTo("#ff0000");
    }

    @Test
    void creerCategorie_refuseUnNomDejaUtilise() {
        when(utilisateurRepository.findById(ID_UTILISATEUR)).thenReturn(Optional.of(utilisateur));
        when(categorieRepository.existsByUtilisateur_IdUtilisateurAndNomIgnoreCase(ID_UTILISATEUR, "Sport"))
                .thenReturn(true);

        assertThatThrownBy(() -> service.creerCategorie(ID_UTILISATEUR,
                new CategorieRequest("Sport", null, "#ff0000")))
                .isInstanceOf(ConflitException.class);
    }

    @Test
    void supprimerCategorie_refuseSiDesDepensesLUtilisent() {
        Categorie categorie = new Categorie("Sport", null, "#ff0000", utilisateur);
        when(categorieRepository.findByIdCategorieAndUtilisateur_IdUtilisateur(4L, ID_UTILISATEUR))
                .thenReturn(Optional.of(categorie));
        when(operationRepository.compterDepensesDeLaCategorie(4L)).thenReturn(2L);

        assertThatThrownBy(() -> service.supprimerCategorie(ID_UTILISATEUR, 4L))
                .isInstanceOf(ConflitException.class);
        verify(categorieRepository, never()).delete(any());
    }

    @Test
    void supprimerCategorie_supprimeSiAucuneDepense() {
        Categorie categorie = new Categorie("Sport", null, "#ff0000", utilisateur);
        when(categorieRepository.findByIdCategorieAndUtilisateur_IdUtilisateur(4L, ID_UTILISATEUR))
                .thenReturn(Optional.of(categorie));
        when(operationRepository.compterDepensesDeLaCategorie(4L)).thenReturn(0L);

        service.supprimerCategorie(ID_UTILISATEUR, 4L);

        verify(categorieRepository).delete(categorie);
    }

    @Test
    void modifierCategorie_changeNomDescriptionEtCouleur() {
        Categorie categorie = new Categorie("Sport", "Ancienne", "#000000", utilisateur);
        when(categorieRepository.findByIdCategorieAndUtilisateur_IdUtilisateur(4L, ID_UTILISATEUR))
                .thenReturn(Optional.of(categorie));
        when(categorieRepository.existsByUtilisateur_IdUtilisateurAndNomIgnoreCase(ID_UTILISATEUR, "Santé"))
                .thenReturn(false);
        when(categorieRepository.save(any(Categorie.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CategorieResponse reponse = service.modifierCategorie(ID_UTILISATEUR, 4L,
                new CategorieRequest("Santé", "Nouvelle", "#ffffff"));

        assertThat(reponse.nom()).isEqualTo("Santé");
        assertThat(reponse.description()).isEqualTo("Nouvelle");
        assertThat(reponse.couleur()).isEqualTo("#ffffff");
    }

    @Test
    void modifierCategorie_gardantLeMemeNomNeVerifiePasLesDoublons() {
        Categorie categorie = new Categorie("Sport", "x", "#000000", utilisateur);
        when(categorieRepository.findByIdCategorieAndUtilisateur_IdUtilisateur(4L, ID_UTILISATEUR))
                .thenReturn(Optional.of(categorie));
        when(categorieRepository.save(any(Categorie.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.modifierCategorie(ID_UTILISATEUR, 4L, new CategorieRequest("sport", "y", "#111111"));

        verify(categorieRepository, never()).existsByUtilisateur_IdUtilisateurAndNomIgnoreCase(any(), any());
    }
}
