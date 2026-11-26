// Gestion de la session : on garde le jeton et l'utilisateur dans le localStorage du navigateur.
const Auth = {
    CLE_TOKEN: "gd_token",
    CLE_UTILISATEUR: "gd_utilisateur",

    getToken() {
        return localStorage.getItem(this.CLE_TOKEN);
    },

    getUtilisateur() {
        const texte = localStorage.getItem(this.CLE_UTILISATEUR);
        return texte ? JSON.parse(texte) : null;
    },

    enregistrer(reponseConnexion) {
        localStorage.setItem(this.CLE_TOKEN, reponseConnexion.token);
        this.enregistrerUtilisateur(reponseConnexion.utilisateur);
    },

    enregistrerUtilisateur(utilisateur) {
        localStorage.setItem(this.CLE_UTILISATEUR, JSON.stringify(utilisateur));
    },

    effacer() {
        localStorage.removeItem(this.CLE_TOKEN);
        localStorage.removeItem(this.CLE_UTILISATEUR);
    },

    // À appeler au début de chaque page protégée
    exigerConnexion() {
        if (!this.getToken()) {
            window.location.href = "connexion.html";
        }
    },

    async deconnecter() {
        try {
            await Api.post("/auth/deconnexion");
        } catch (erreur) {
            // Même si le serveur ne répond pas, on déconnecte côté navigateur
        }
        this.effacer();
        window.location.href = "connexion.html";
    }
};
