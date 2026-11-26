// Page d'inscription
const formulaire = document.getElementById("formulaire-inscription");
const bouton = document.getElementById("bouton-envoyer");
const champMotDePasse = document.getElementById("mot-de-passe");
const champConfirmation = document.getElementById("confirmation");

// Vérifie que la confirmation correspond au mot de passe
function verifierConfirmation() {
    const different = champConfirmation.value !== champMotDePasse.value;
    champConfirmation.setCustomValidity(different ? "different" : "");
}
champMotDePasse.addEventListener("input", verifierConfirmation);
champConfirmation.addEventListener("input", verifierConfirmation);

formulaire.addEventListener("submit", async (evenement) => {
    evenement.preventDefault();
    verifierConfirmation();
    if (!UI.formulaireValide(formulaire)) return;

    UI.boutonEnCours(bouton, true);
    try {
        await Api.post("/auth/inscription", {
            nom: document.getElementById("nom").value,
            email: document.getElementById("email").value,
            motDePasse: champMotDePasse.value
        });
        // Connexion automatique après l'inscription
        const reponse = await Api.post("/auth/connexion", {
            email: document.getElementById("email").value,
            motDePasse: champMotDePasse.value
        });
        Auth.enregistrer(reponse);
        window.location.href = "dashboard.html";
    } catch (erreur) {
        UI.erreur(erreur.message);
        UI.boutonEnCours(bouton, false, "Créer mon compte");
    }
});
