package com.gestiondepenses.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests d'intégration : on appelle vraiment l'API (controllers, services, JPA) avec une base H2 en mémoire.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApplicationIntegrationTest {

    private static final String MOT_DE_PASSE = "secret123";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    // ---------- Authentification ----------

    @Test
    void inscriptionPuisConnexion_fonctionnent() throws Exception {
        String email = emailUnique();
        inscrire(email);

        mockMvc.perform(post("/api/auth/connexion").contentType(MediaType.APPLICATION_JSON)
                        .content(json("{'email':'%s','motDePasse':'%s'}", email, MOT_DE_PASSE)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.utilisateur.email").value(email))
                .andExpect(jsonPath("$.utilisateur.motDePasseHash").doesNotExist());
    }

    @Test
    void connexion_refuseUnMauvaisMotDePasse() throws Exception {
        String email = emailUnique();
        inscrire(email);

        mockMvc.perform(post("/api/auth/connexion").contentType(MediaType.APPLICATION_JSON)
                        .content(json("{'email':'%s','motDePasse':'faux-mot-de-passe'}", email)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void inscription_refuseUnEmailDejaUtilise() throws Exception {
        String email = emailUnique();
        inscrire(email);

        mockMvc.perform(post("/api/auth/inscription").contentType(MediaType.APPLICATION_JSON)
                        .content(json("{'nom':'Sara','email':'%s','motDePasse':'%s'}", email, MOT_DE_PASSE)))
                .andExpect(status().isConflict());
    }

    @Test
    void inscription_refuseDesDonneesInvalides() throws Exception {
        mockMvc.perform(post("/api/auth/inscription").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"\",\"email\":\"pas-un-email\",\"motDePasse\":\"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.email").exists());
    }

    @Test
    void routeProtegee_refuseLesRequetesSansJeton() throws Exception {
        mockMvc.perform(get("/api/revenus")).andExpect(status().isUnauthorized());
    }

    @Test
    void deconnexion_invalideLeJeton() throws Exception {
        String jeton = inscrireEtConnecter(emailUnique());

        mockMvc.perform(post("/api/auth/deconnexion").header(HttpHeaders.AUTHORIZATION, bearer(jeton)))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/revenus").header(HttpHeaders.AUTHORIZATION, bearer(jeton)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void profil_modificationEtChangementDeMotDePasse() throws Exception {
        String email = emailUnique();
        String jeton = inscrireEtConnecter(email);

        mockMvc.perform(put("/api/profil").header(HttpHeaders.AUTHORIZATION, bearer(jeton))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("{'nom':'Nouveau Nom','email':'%s'}", email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Nouveau Nom"));

        mockMvc.perform(put("/api/profil/mot-de-passe").header(HttpHeaders.AUTHORIZATION, bearer(jeton))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("{'ancienMotDePasse':'%s','nouveauMotDePasse':'nouveau456'}", MOT_DE_PASSE)))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/auth/connexion").contentType(MediaType.APPLICATION_JSON)
                        .content(json("{'email':'%s','motDePasse':'nouveau456'}", email)))
                .andExpect(status().isOk());
    }

    // ---------- Catégories, revenus, dépenses ----------

    @Test
    void categorie_creationModificationSuppression() throws Exception {
        String jeton = inscrireEtConnecter(emailUnique());

        long id = creerCategorie(jeton, "Sport");

        mockMvc.perform(put("/api/categories/" + id).header(HttpHeaders.AUTHORIZATION, bearer(jeton))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Sport et santé\",\"description\":\"Salle\",\"couleur\":\"#00ff00\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Sport et santé"));

        mockMvc.perform(delete("/api/categories/" + id).header(HttpHeaders.AUTHORIZATION, bearer(jeton)))
                .andExpect(status().isNoContent());
    }

    @Test
    void categorie_refuseUneCouleurInvalide() throws Exception {
        String jeton = inscrireEtConnecter(emailUnique());

        mockMvc.perform(post("/api/categories").header(HttpHeaders.AUTHORIZATION, bearer(jeton))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"X\",\"description\":\"\",\"couleur\":\"rouge\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void categorie_utiliseeParUneDepenseNePeutPasEtreSupprimee() throws Exception {
        String jeton = inscrireEtConnecter(emailUnique());
        long idCategorie = creerCategorie(jeton, "Cinéma");
        creerDepense(jeton, idCategorie, "30.00");

        mockMvc.perform(delete("/api/categories/" + idCategorie).header(HttpHeaders.AUTHORIZATION, bearer(jeton)))
                .andExpect(status().isConflict());
    }

    @Test
    void revenu_ajoutModificationSuppression() throws Exception {
        String jeton = inscrireEtConnecter(emailUnique());

        long id = creerRevenu(jeton, "1000.00");

        mockMvc.perform(get("/api/revenus").header(HttpHeaders.AUTHORIZATION, bearer(jeton)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(put("/api/revenus/" + id).header(HttpHeaders.AUTHORIZATION, bearer(jeton))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("{'montant':1200.50,'dateOperation':'%s','description':'Prime','source':'Employeur'}",
                                LocalDate.now())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.montant").value(1200.50));

        mockMvc.perform(delete("/api/revenus/" + id).header(HttpHeaders.AUTHORIZATION, bearer(jeton)))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/revenus").header(HttpHeaders.AUTHORIZATION, bearer(jeton)))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void revenu_refuseUnMontantNegatif() throws Exception {
        String jeton = inscrireEtConnecter(emailUnique());

        mockMvc.perform(post("/api/revenus").header(HttpHeaders.AUTHORIZATION, bearer(jeton))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("{'montant':-5,'dateOperation':'%s','description':'x','source':'S'}",
                                LocalDate.now())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.montant").exists());
    }

    @Test
    void depense_ajoutModificationSuppression() throws Exception {
        String jeton = inscrireEtConnecter(emailUnique());
        long idCategorie = creerCategorie(jeton, "Transport bis");
        long id = creerDepense(jeton, idCategorie, "40.00");

        mockMvc.perform(put("/api/depenses/" + id).header(HttpHeaders.AUTHORIZATION, bearer(jeton))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("{'montant':55.75,'dateOperation':'%s','description':'Taxi','idCategorie':%d}",
                                LocalDate.now(), idCategorie)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.montant").value(55.75))
                .andExpect(jsonPath("$.nomCategorie").value("Transport bis"));

        mockMvc.perform(delete("/api/depenses/" + id).header(HttpHeaders.AUTHORIZATION, bearer(jeton)))
                .andExpect(status().isNoContent());
    }

    // ---------- Protection des données entre utilisateurs ----------

    @Test
    void unUtilisateurNePeutPasVoirNiSupprimerLesDonneesDUnAutre() throws Exception {
        String jetonA = inscrireEtConnecter(emailUnique());
        String jetonB = inscrireEtConnecter(emailUnique());
        long idRevenuDeA = creerRevenu(jetonA, "500.00");

        mockMvc.perform(get("/api/revenus").header(HttpHeaders.AUTHORIZATION, bearer(jetonB)))
                .andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(delete("/api/revenus/" + idRevenuDeA).header(HttpHeaders.AUTHORIZATION, bearer(jetonB)))
                .andExpect(status().isNotFound());
    }

    // ---------- Dashboard et rapports ----------

    @Test
    void dashboard_calculeLesTotauxEtLeSolde() throws Exception {
        String jeton = inscrireEtConnecter(emailUnique());
        long idCategorie = creerCategorie(jeton, "Courses");
        creerRevenu(jeton, "1000.00");
        creerDepense(jeton, idCategorie, "250.00");

        mockMvc.perform(get("/api/dashboard").header(HttpHeaders.AUTHORIZATION, bearer(jeton)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resume.totalRevenus").value(1000.0))
                .andExpect(jsonPath("$.resume.totalDepenses").value(250.0))
                .andExpect(jsonPath("$.resume.solde").value(750.0))
                .andExpect(jsonPath("$.resume.tauxEpargne").value(75.0))
                .andExpect(jsonPath("$.depensesParCategorie[0].categorie").value("Courses"))
                .andExpect(jsonPath("$.evolution.length()").value(6));
    }

    @Test
    void rapport_generationEtExportDansLesTroisFormats() throws Exception {
        String jeton = inscrireEtConnecter(emailUnique());
        long idCategorie = creerCategorie(jeton, "Loisirs bis");
        creerRevenu(jeton, "1000.00");
        creerDepense(jeton, idCategorie, "250.00");

        String corps = json("{'dateDebut':'%s','dateFin':'%s','format':'CSV'}",
                LocalDate.now().withDayOfMonth(1), LocalDate.now().plusDays(1));
        MvcResult resultat = mockMvc.perform(post("/api/rapports").header(HttpHeaders.AUTHORIZATION, bearer(jeton))
                        .contentType(MediaType.APPLICATION_JSON).content(corps))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.resume.solde").value(750.0))
                .andReturn();
        long idRapport = lireJson(resultat).get("idRapport").asLong();

        MvcResult csv = mockMvc.perform(get("/api/rapports/" + idRapport + "/export")
                        .header(HttpHeaders.AUTHORIZATION, bearer(jeton)))
                .andExpect(status().isOk()).andReturn();
        assertThat(csv.getResponse().getContentAsString(StandardCharsets.UTF_8)).contains("Revenu", "Dépense");

        MvcResult pdf = mockMvc.perform(get("/api/rapports/" + idRapport + "/export?format=PDF")
                        .header(HttpHeaders.AUTHORIZATION, bearer(jeton)))
                .andExpect(status().isOk()).andReturn();
        assertThat(new String(pdf.getResponse().getContentAsByteArray(), 0, 4, StandardCharsets.ISO_8859_1)).isEqualTo("%PDF");

        MvcResult excel = mockMvc.perform(get("/api/rapports/" + idRapport + "/export?format=EXCEL")
                        .header(HttpHeaders.AUTHORIZATION, bearer(jeton)))
                .andExpect(status().isOk()).andReturn();
        assertThat(new String(excel.getResponse().getContentAsByteArray(), 0, 2, StandardCharsets.ISO_8859_1)).isEqualTo("PK");

        mockMvc.perform(get("/api/rapports").header(HttpHeaders.AUTHORIZATION, bearer(jeton)))
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void rapport_refuseUnePeriodeInversee() throws Exception {
        String jeton = inscrireEtConnecter(emailUnique());

        mockMvc.perform(post("/api/rapports").header(HttpHeaders.AUTHORIZATION, bearer(jeton))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("{'dateDebut':'2026-11-30','dateFin':'2026-11-01','format':'PDF'}")))
                .andExpect(status().isBadRequest());
    }

    // ---------- Méthodes utilitaires ----------

    private String emailUnique() {
        return "user-" + UUID.randomUUID() + "@mail.com";
    }

    private void inscrire(String email) throws Exception {
        mockMvc.perform(post("/api/auth/inscription").contentType(MediaType.APPLICATION_JSON)
                        .content(json("{'nom':'Sara','email':'%s','motDePasse':'%s'}", email, MOT_DE_PASSE)))
                .andExpect(status().isCreated());
    }

    private String inscrireEtConnecter(String email) throws Exception {
        inscrire(email);
        MvcResult resultat = mockMvc.perform(post("/api/auth/connexion").contentType(MediaType.APPLICATION_JSON)
                        .content(json("{'email':'%s','motDePasse':'%s'}", email, MOT_DE_PASSE)))
                .andExpect(status().isOk()).andReturn();
        return lireJson(resultat).get("token").asText();
    }

    private long creerCategorie(String jeton, String nom) throws Exception {
        MvcResult resultat = mockMvc.perform(post("/api/categories").header(HttpHeaders.AUTHORIZATION, bearer(jeton))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("{'nom':'%s','description':'Test','couleur':'#123456'}", nom)))
                .andExpect(status().isCreated()).andReturn();
        return lireJson(resultat).get("idCategorie").asLong();
    }

    private long creerRevenu(String jeton, String montant) throws Exception {
        MvcResult resultat = mockMvc.perform(post("/api/revenus").header(HttpHeaders.AUTHORIZATION, bearer(jeton))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("{'montant':%s,'dateOperation':'%s','description':'Salaire','source':'Employeur'}",
                                montant, LocalDate.now())))
                .andExpect(status().isCreated()).andReturn();
        return lireJson(resultat).get("idOperation").asLong();
    }

    private long creerDepense(String jeton, long idCategorie, String montant) throws Exception {
        MvcResult resultat = mockMvc.perform(post("/api/depenses").header(HttpHeaders.AUTHORIZATION, bearer(jeton))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("{'montant':%s,'dateOperation':'%s','description':'Achat','idCategorie':%d}",
                                montant, LocalDate.now(), idCategorie)))
                .andExpect(status().isCreated()).andReturn();
        return lireJson(resultat).get("idOperation").asLong();
    }

    private JsonNode lireJson(MvcResult resultat) throws Exception {
        return objectMapper.readTree(resultat.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }

    private String bearer(String jeton) {
        return "Bearer " + jeton;
    }

    /** Écrit du JSON lisible avec des apostrophes, converties en guillemets. */
    private String json(String modele, Object... valeurs) {
        return String.format(modele, valeurs).replace('\'', '"');
    }
}
