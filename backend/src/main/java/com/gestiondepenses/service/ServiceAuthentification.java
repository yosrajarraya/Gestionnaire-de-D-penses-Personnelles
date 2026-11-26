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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/**
 * Responsabilité unique : inscription, connexion et déconnexion.
 * SOLID (Inversion des dépendances) : dépend de l'interface HacheurMotDePasse, pas de BCrypt.
 */
@Service
public class ServiceAuthentification {

    private final UtilisateurRepository utilisateurRepository;
    private final HacheurMotDePasse hacheurMotDePasse;
    private final JetonStore jetonStore;
    private final ServiceCategorie serviceCategorie;
    private final UtilisateurMapper utilisateurMapper;

    public ServiceAuthentification(UtilisateurRepository utilisateurRepository,
                                   HacheurMotDePasse hacheurMotDePasse,
                                   JetonStore jetonStore,
                                   ServiceCategorie serviceCategorie,
                                   UtilisateurMapper utilisateurMapper) {
        this.utilisateurRepository = utilisateurRepository;
        this.hacheurMotDePasse = hacheurMotDePasse;
        this.jetonStore = jetonStore;
        this.serviceCategorie = serviceCategorie;
        this.utilisateurMapper = utilisateurMapper;
    }

    @Transactional
    public UtilisateurResponse inscrire(InscriptionRequest requete) {
        String email = normaliserEmail(requete.email());
        refuserEmailDejaUtilise(email);

        Utilisateur utilisateur = new Utilisateur(requete.nom().trim(), email,
                hacheurMotDePasse.encoder(requete.motDePasse()));
        Utilisateur enregistre = utilisateurRepository.save(utilisateur);
        serviceCategorie.creerCategoriesParDefaut(enregistre);
        return utilisateurMapper.versResponse(enregistre);
    }

    @Transactional(readOnly = true)
    public AuthResponse connecter(ConnexionRequest requete) {
        Utilisateur utilisateur = utilisateurRepository.findByEmail(normaliserEmail(requete.email()))
                .orElseThrow(NonAuthentifieException::identifiantsIncorrects);
        verifierMotDePasse(requete.motDePasse(), utilisateur);

        String jeton = jetonStore.creerJeton(utilisateur.getIdUtilisateur());
        return new AuthResponse(jeton, utilisateurMapper.versResponse(utilisateur));
    }

    public void deconnecter(String jeton) {
        jetonStore.revoquer(jeton);
    }

    private void refuserEmailDejaUtilise(String email) {
        if (utilisateurRepository.existsByEmail(email)) {
            throw ConflitException.emailDejaUtilise();
        }
    }

    private void verifierMotDePasse(String motDePasseSaisi, Utilisateur utilisateur) {
        if (!hacheurMotDePasse.verifier(motDePasseSaisi, utilisateur.getMotDePasseHash())) {
            throw NonAuthentifieException.identifiantsIncorrects();
        }
    }

    private String normaliserEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
