package com.gestiondepenses.dto;

import java.time.LocalDate;

/** Ne contient JAMAIS le mot de passe ni son hash. */
public record UtilisateurResponse(Long idUtilisateur, String nom, String email, LocalDate dateInscription) {
}
