package com.gestiondepenses.service;

import com.gestiondepenses.config.JetonStore;
import com.gestiondepenses.dto.AuthResponse;
import com.gestiondepenses.dto.ConnexionRequest;
import com.gestiondepenses.dto.InscriptionRequest;
import com.gestiondepenses.dto.UtilisateurResponse;
import com.gestiondepenses.entity.Utilisateur;
import com.gestiondepenses.exception.ConflitException;
import com.gestiondepenses.exception.NonAuthentifieException;
import com.gestiondepenses.mapper.UtilisateurMapper;
import com.gestiondepenses.pattern.adapter.HacheurMotDePasse;
import com.gestiondepenses.repository.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServiceAuthentificationTest {

    @Mock
    private UtilisateurRepository utilisateurRepository;
    @Mock
    private HacheurMotDePasse hacheurMotDePasse;
    @Mock
    private ServiceCategorie serviceCategorie;

    private JetonStore jetonStore;
    private ServiceAuthentification service;

    @BeforeEach
    void preparer() {
        jetonStore = new JetonStore();
        service = new ServiceAuthentification(utilisateurRepository, hacheurMotDePasse,
                jetonStore, serviceCategorie, new UtilisateurMapper());
    }

    @Test
    void inscrire_creeUnUtilisateurAvecMotDePasseHache() {
        when(utilisateurRepository.existsByEmail("sara@mail.com")).thenReturn(false);
        when(hacheurMotDePasse.encoder("secret123")).thenReturn("HASH");
        when(utilisateurRepository.save(any(Utilisateur.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UtilisateurResponse reponse = service.inscrire(new InscriptionRequest("Sara", "Sara@Mail.com", "secret123"));

        assertThat(reponse.email()).isEqualTo("sara@mail.com");
        verify(hacheurMotDePasse).encoder("secret123");
        verify(serviceCategorie).creerCategoriesParDefaut(any(Utilisateur.class));
    }

    @Test
    void inscrire_refuseUnEmailDejaUtilise() {
        when(utilisateurRepository.existsByEmail("sara@mail.com")).thenReturn(true);

        assertThatThrownBy(() -> service.inscrire(new InscriptionRequest("Sara", "sara@mail.com", "secret123")))
                .isInstanceOf(ConflitException.class);
        verify(utilisateurRepository, never()).save(any());
    }

    @Test
    void connecter_retourneUnJetonSiLesIdentifiantsSontCorrects() {
        Utilisateur utilisateur = new Utilisateur("Sara", "sara@mail.com", "HASH");
        ReflectionTestUtils.setField(utilisateur, "idUtilisateur", 1L); // l'id est normalement donné par la base
        when(utilisateurRepository.findByEmail("sara@mail.com")).thenReturn(Optional.of(utilisateur));
        when(hacheurMotDePasse.verifier("secret123", "HASH")).thenReturn(true);

        AuthResponse reponse = service.connecter(new ConnexionRequest("sara@mail.com", "secret123"));

        assertThat(reponse.token()).isNotBlank();
        assertThat(reponse.utilisateur().email()).isEqualTo("sara@mail.com");
    }

    @Test
    void connecter_refuseUnMauvaisMotDePasse() {
        Utilisateur utilisateur = new Utilisateur("Sara", "sara@mail.com", "HASH");
        when(utilisateurRepository.findByEmail("sara@mail.com")).thenReturn(Optional.of(utilisateur));
        when(hacheurMotDePasse.verifier("mauvais", "HASH")).thenReturn(false);

        assertThatThrownBy(() -> service.connecter(new ConnexionRequest("sara@mail.com", "mauvais")))
                .isInstanceOf(NonAuthentifieException.class);
    }

    @Test
    void deconnecter_invalideLeJeton() {
        String jeton = jetonStore.creerJeton(1L);

        service.deconnecter(jeton);

        assertThat(jetonStore.trouverIdUtilisateur(jeton)).isEmpty();
    }
}
