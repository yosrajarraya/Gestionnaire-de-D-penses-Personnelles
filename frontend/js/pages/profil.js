// Page de profil : informations personnelles et mot de passe
Layout.initialiser("profil");

const formulaireProfil = document.getElementById("formulaire-profil");
const formulaireMotDePasse = document.getElementById("formulaire-mot-de-passe");
const boutonProfil = document.getElementById("bouton-profil");
const boutonMotDePasse = document.getElementById("bouton-mot-de-passe");
const champNouveau = document.getElementById("nouveau");
const champConfirmation = document.getElementById("confirmation");

chargerProfil();
formulaireProfil.addEventListener("submit", enregistrerProfil);
formulaireMotDePasse.addEventListener("submit", changerMotDePasse);
champNouveau.addEventListener("input", verifierConfirmation);
champConfirmation.addEventListener("input", verifierConfirmation);

function verifierConfirmation() {
    champConfirmation.setCustomValidity(champConfirmation.value !== champNouveau.value ? "different" : "");
}

async function chargerProfil() {
    try {
        const profil = await Api.get("/profil");
        document.getElementById("nom").value = profil.nom;
        document.getElementById("email").value = profil.email;
        document.getElementById("date-inscription").textContent = UI.formaterDate(profil.dateInscription);
    } catch (erreur) {
        UI.erreur(erreur.message);
    }
}

async function enregistrerProfil(evenement) {
    evenement.preventDefault();
    if (!UI.formulaireValide(formulaireProfil)) return;

    UI.boutonEnCours(boutonProfil, true);
    try {
        const profil = await Api.put("/profil", {
            nom: document.getElementById("nom").value,
            email: document.getElementById("email").value
        });
        Auth.enregistrerUtilisateur(profil);
        UI.succes("Profil mis à jour");
        Layout.rafraichirNom();
    } catch (erreur) {
        UI.erreur(erreur.message);
    } finally {
        UI.boutonEnCours(boutonProfil, false, "Enregistrer");
    }
}

async function changerMotDePasse(evenement) {
    evenement.preventDefault();
    verifierConfirmation();
    if (!UI.formulaireValide(formulaireMotDePasse)) return;

    UI.boutonEnCours(boutonMotDePasse, true);
    try {
        await Api.put("/profil/mot-de-passe", {
            ancienMotDePasse: document.getElementById("ancien").value,
            nouveauMotDePasse: champNouveau.value
        });
        UI.succes("Mot de passe modifié");
        UI.reinitialiserFormulaire(formulaireMotDePasse);
    } catch (erreur) {
        UI.erreur(erreur.message);
    } finally {
        UI.boutonEnCours(boutonMotDePasse, false, "Changer le mot de passe");
    }
}
