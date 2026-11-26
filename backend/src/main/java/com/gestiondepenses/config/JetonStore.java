package com.gestiondepenses.config;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Garde en mémoire les jetons de connexion (jeton -> id de l'utilisateur).
 * Choix volontairement simple pour un projet pédagogique : les jetons sont perdus
 * quand le serveur redémarre (l'utilisateur doit alors se reconnecter).
 */
@Component
public class JetonStore {

    public static final String PREFIXE_BEARER = "Bearer ";

    private final Map<String, Long> jetons = new ConcurrentHashMap<>();

    public String creerJeton(Long idUtilisateur) {
        String jeton = UUID.randomUUID().toString();
        jetons.put(jeton, idUtilisateur);
        return jeton;
    }

    public Optional<Long> trouverIdUtilisateur(String jeton) {
        return jeton == null ? Optional.empty() : Optional.ofNullable(jetons.get(jeton));
    }

    public void revoquer(String jeton) {
        if (jeton != null) {
            jetons.remove(jeton);
        }
    }

    /** Extrait le jeton de l'en-tête "Authorization: Bearer xxxx". */
    public static String extraireJeton(String enteteAuthorization) {
        if (enteteAuthorization != null && enteteAuthorization.startsWith(PREFIXE_BEARER)) {
            return enteteAuthorization.substring(PREFIXE_BEARER.length()).trim();
        }
        return null;
    }
}
