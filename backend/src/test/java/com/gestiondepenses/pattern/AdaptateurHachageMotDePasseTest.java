package com.gestiondepenses.pattern;

import com.gestiondepenses.pattern.adapter.AdaptateurHachageMotDePasse;
import com.gestiondepenses.pattern.adapter.HacheurMotDePasse;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AdaptateurHachageMotDePasseTest {

    private final HacheurMotDePasse hacheur = new AdaptateurHachageMotDePasse();

    @Test
    void encoder_neRetournePasLeMotDePasseEnClair() {
        String hash = hacheur.encoder("secret123");

        assertThat(hash).isNotEqualTo("secret123");
    }

    @Test
    void verifier_accepteLeBonMotDePasseEtRefuseLeMauvais() {
        String hash = hacheur.encoder("secret123");

        assertThat(hacheur.verifier("secret123", hash)).isTrue();
        assertThat(hacheur.verifier("autre", hash)).isFalse();
    }
}
