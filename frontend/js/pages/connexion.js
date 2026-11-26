// Page de connexion
if (Auth.getToken()) {
    window.location.href = "dashboard.html";
}

const formulaire = document.getElementById("formulaire-connexion");
const bouton = document.getElementById("bouton-envoyer");

formulaire.addEventListener("submit", async (evenement) => {
    evenement.preventDefault();
    if (!UI.formulaireValide(formulaire)) return;

    UI.boutonEnCours(bouton, true);
    try {
        const reponse = await Api.post("/auth/connexion", {
            email: document.getElementById("email").value,
            motDePasse: document.getElementById("mot-de-passe").value
        });
        Auth.enregistrer(reponse);
        window.location.href = "dashboard.html";
    } catch (erreur) {
        UI.erreur(erreur.message);
        UI.boutonEnCours(bouton, false, "Se connecter");
    }
});
