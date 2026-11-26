package com.gestiondepenses.pattern.strategy;

import com.gestiondepenses.entity.FormatExport;
import com.gestiondepenses.entity.Rapport;

/**
 * PATTERN : Strategy. Chaque format d'export est une "stratégie" interchangeable.
 * SOLID (Ouvert/Fermé) : pour ajouter un format (ex. JSON), on crée une nouvelle classe
 * qui implémente cette interface, sans modifier le code existant.
 */
public interface ExportateurRapport {

    /** Format géré par cet exportateur (sert à la Factory pour le retrouver). */
    FormatExport formatGere();

    FichierExporte exporter(Rapport rapport);
}
