package com.gestiondepenses.pattern.adapter;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * PATTERN : Adapter.
 * La bibliothèque externe (BCryptPasswordEncoder) a ses propres méthodes (encode / matches).
 * Cette classe les "adapte" aux méthodes de notre interface (encoder / verifier).
 * Si on change de bibliothèque un jour, seule cette classe est modifiée.
 */
@Component
public class AdaptateurHachageMotDePasse implements HacheurMotDePasse {

    private final BCryptPasswordEncoder bibliothequeExterne = new BCryptPasswordEncoder();

    @Override
    public String encoder(String motDePasse) {
        return bibliothequeExterne.encode(motDePasse);
    }

    @Override
    public boolean verifier(String motDePasse, String hash) {
        return bibliothequeExterne.matches(motDePasse, hash);
    }
}
