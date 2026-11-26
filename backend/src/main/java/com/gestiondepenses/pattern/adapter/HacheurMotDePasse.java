package com.gestiondepenses.pattern.adapter;

/**
 * Interface "cible" du pattern Adapter : c'est ce que NOTRE application attend.
 * Les services dépendent de cette abstraction (SOLID : inversion des dépendances),
 * jamais directement de BCrypt.
 */
public interface HacheurMotDePasse {

    String encoder(String motDePasse);

    boolean verifier(String motDePasse, String hash);
}
