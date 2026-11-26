package com.gestiondepenses.pattern.strategy;

import com.gestiondepenses.entity.FormatExport;

/** Résultat d'un export : le nom, le type MIME et le contenu binaire du fichier. */
public record FichierExporte(String nomFichier, String typeContenu, byte[] contenu) {

    /** Construit le fichier avec le bon nom et le bon type MIME pour le format donné. */
    public static FichierExporte de(FormatExport format, String nomSansExtension, byte[] contenu) {
        return new FichierExporte(format.nommerFichier(nomSansExtension), format.getTypeContenu(), contenu);
    }
}
