package com.gestiondepenses.pattern.builder;

import com.gestiondepenses.entity.FormatExport;
import com.gestiondepenses.entity.Rapport;
import com.gestiondepenses.entity.Utilisateur;
import com.gestiondepenses.pattern.valueobject.Periode;
import com.gestiondepenses.pattern.valueobject.ResumeFinancier;

/**
 * PATTERN : Builder.
 * Un rapport a plusieurs éléments (utilisateur, période, résumé, format...).
 * Le builder les ajoute un par un (étape par étape) puis vérifie que rien ne manque dans build().
 *
 * Exemple : new RapportBuilder().pourUtilisateur(u).surPeriode(p).avecResume(r).auFormat(PDF).build();
 */
public class RapportBuilder {

    private Utilisateur utilisateur;
    private Periode periode;
    private ResumeFinancier resume;
    private FormatExport format;

    public RapportBuilder pourUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
        return this;
    }

    public RapportBuilder surPeriode(Periode periode) {
        this.periode = periode;
        return this;
    }

    public RapportBuilder avecResume(ResumeFinancier resume) {
        this.resume = resume;
        return this;
    }

    public RapportBuilder auFormat(FormatExport format) {
        this.format = format;
        return this;
    }

    public Rapport build() {
        verifierQueToutEstRenseigne();
        return new Rapport(utilisateur, periode, resume, format);
    }

    /** IllegalStateException : oublier une étape du builder est une erreur de programmation, pas de l'utilisateur. */
    private void verifierQueToutEstRenseigne() {
        if (utilisateur == null || periode == null || resume == null || format == null) {
            throw new IllegalStateException(
                    "Un rapport nécessite un utilisateur, une période, un résumé et un format");
        }
    }
}
