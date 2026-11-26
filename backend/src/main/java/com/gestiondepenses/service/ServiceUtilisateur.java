package com.gestiondepenses.service;

import com.gestiondepenses.dto.ChangerMotDePasseRequest;
import com.gestiondepenses.dto.ProfilRequest;
import com.gestiondepenses.dto.UtilisateurResponse;
import com.gestiondepenses.entity.Utilisateur;
import com.gestiondepenses.exception.ConflitException;
import com.gestiondepenses.exception.DonneeInvalideException;
import com.gestiondepenses.exception.RessourceIntrouvableException;
import com.gestiondepenses.mapper.UtilisateurMapper;
import com.gestiondepenses.pattern.adapter.HacheurMotDePasse;
import com.gestiondepenses.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/** Responsabilité unique : le profil de l'utilisateur connecté. */
@Service
public class ServiceUtilisateur {

    private final UtilisateurRepository utilisateurRepository;
    private final HacheurMotDePasse hacheurMotDePasse;
    private final UtilisateurMapper utilisateurMapper;

    public ServiceUtilisateur(UtilisateurRepository utilisateurRepository,
                              HacheurMotDePasse hacheurMotDePasse,
                              UtilisateurMapper utilisateurMapper) {
        this.utilisateurRepository = utilisateurRepository;
        this.hacheurMotDePasse = hacheurMotDePasse;
        this.utilisateurMapper = utilisateurMapper;
    }

    @Transactional(readOnly = true)
    public UtilisateurResponse obtenirProfil(Long idUtilisateur) {
        return utilisateurMapper.versResponse(trouverUtilisateur(idUtilisateur));
    }

    @Transactional
    public UtilisateurResponse modifierProfil(Long idUtilisateur, ProfilRequest requete) {
        Utilisateur utilisateur = trouverUtilisateur(idUtilisateur);
        String nouvelEmail = requete.email().trim().toLowerCase(Locale.ROOT);
        verifierEmailDisponible(utilisateur, nouvelEmail);

        utilisateur.modifierProfil(requete.nom().trim(), nouvelEmail);
        return utilisateurMapper.versResponse(utilisateurRepository.save(utilisateur));
    }

    @Transactional
    public void changerMotDePasse(Long idUtilisateur, ChangerMotDePasseRequest requete) {
        Utilisateur utilisateur = trouverUtilisateur(idUtilisateur);
        if (!hacheurMotDePasse.verifier(requete.ancienMotDePasse(), utilisateur.getMotDePasseHash())) {
            throw DonneeInvalideException.ancienMotDePasseIncorrect();
        }
        utilisateur.changerMotDePasse(hacheurMotDePasse.encoder(requete.nouveauMotDePasse()));
        utilisateurRepository.save(utilisateur);
    }

    private void verifierEmailDisponible(Utilisateur utilisateur, String nouvelEmail) {
        boolean emailChange = !utilisateur.getEmail().equals(nouvelEmail);
        if (emailChange && utilisateurRepository.existsByEmail(nouvelEmail)) {
            throw ConflitException.emailUtiliseParUnAutreCompte();
        }
    }

    private Utilisateur trouverUtilisateur(Long idUtilisateur) {
        return utilisateurRepository.findById(idUtilisateur)
                .orElseThrow(RessourceIntrouvableException::utilisateurIntrouvable);
    }
}
