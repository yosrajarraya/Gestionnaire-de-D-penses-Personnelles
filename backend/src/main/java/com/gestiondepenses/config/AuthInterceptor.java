package com.gestiondepenses.config;

import com.gestiondepenses.exception.NonAuthentifieException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Vérifie le jeton de connexion avant chaque requête protégée et place l'id de l'utilisateur
 * dans la requête. Les controllers le récupèrent ensuite avec @RequestAttribute("idUtilisateur").
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String ATTRIBUT_ID_UTILISATEUR = "idUtilisateur";

    private final JetonStore jetonStore;

    public AuthInterceptor(JetonStore jetonStore) {
        this.jetonStore = jetonStore;
    }

    @Override
    public boolean preHandle(HttpServletRequest requete, HttpServletResponse reponse, Object handler) {
        if (estRequetePreliminaireCors(requete)) {
            return true;
        }
        requete.setAttribute(ATTRIBUT_ID_UTILISATEUR, lireIdUtilisateurConnecte(requete));
        return true;
    }

    /** Le navigateur envoie une requête OPTIONS sans jeton avant les appels vers un autre port. */
    private boolean estRequetePreliminaireCors(HttpServletRequest requete) {
        return HttpMethod.OPTIONS.matches(requete.getMethod());
    }

    private Long lireIdUtilisateurConnecte(HttpServletRequest requete) {
        String jeton = JetonStore.extraireJeton(requete.getHeader(HttpHeaders.AUTHORIZATION));
        return jetonStore.trouverIdUtilisateur(jeton)
                .orElseThrow(NonAuthentifieException::connexionRequise);
    }
}
