package com.gestiondepenses.pattern.factory;

import com.gestiondepenses.entity.FormatExport;
import com.gestiondepenses.exception.DonneeInvalideException;
import com.gestiondepenses.pattern.strategy.ExportateurRapport;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * PATTERN : Factory (méthode de fabrique "creer").
 * Elle choisit le bon exportateur selon le format demandé.
 * Spring lui injecte TOUS les exportateurs existants : ajouter un nouvel exportateur
 * (une nouvelle classe @Component) suffit, cette classe n'a pas besoin d'être modifiée.
 */
@Component
public class ExportateurFactory {

    private final Map<FormatExport, ExportateurRapport> exportateurs = new EnumMap<>(FormatExport.class);

    public ExportateurFactory(List<ExportateurRapport> listeExportateurs) {
        for (ExportateurRapport exportateur : listeExportateurs) {
            exportateurs.put(exportateur.formatGere(), exportateur);
        }
    }

    public ExportateurRapport creer(FormatExport format) {
        ExportateurRapport exportateur = exportateurs.get(format);
        if (exportateur == null) {
            throw DonneeInvalideException.formatExportNonSupporte(String.valueOf(format));
        }
        return exportateur;
    }
}
