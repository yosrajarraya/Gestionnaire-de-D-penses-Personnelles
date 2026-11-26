package com.gestiondepenses.entity;

/** Formats d'exportation disponibles pour un rapport. */
public enum FormatExport {
    PDF("application/pdf", "pdf"),
    EXCEL("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "xlsx"),
    CSV("text/csv", "csv");

    private final String typeContenu;
    private final String extension;

    FormatExport(String typeContenu, String extension) {
        this.typeContenu = typeContenu;
        this.extension = extension;
    }

    public String getTypeContenu() {
        return typeContenu;
    }

    public String getExtension() {
        return extension;
    }

    /** Ajoute l'extension du format : "rapport_x" devient "rapport_x.pdf". */
    public String nommerFichier(String nomSansExtension) {
        return nomSansExtension + "." + extension;
    }
}
