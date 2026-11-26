// Toutes les communications avec l'API REST passent par ce fichier.
const Api = {
    async requete(chemin, options = {}) {
        const token = Auth.getToken();
        const entetes = { "Content-Type": "application/json" };
        if (token) {
            entetes["Authorization"] = "Bearer " + token;
        }

        let reponse;
        try {
            reponse = await fetch(API_URL + chemin, { ...options, headers: entetes });
        } catch (erreur) {
            throw new Error("Impossible de joindre le serveur. Le backend est-il démarré ?");
        }

        // Jeton expiré ou invalide : retour à la page de connexion
        if (reponse.status === 401 && token) {
            Auth.effacer();
            window.location.href = "connexion.html";
            throw new Error("Session expirée, veuillez vous reconnecter");
        }
        if (!reponse.ok) {
            throw new Error(await this.lireMessageErreur(reponse));
        }
        if (reponse.status === 204) {
            return null;
        }
        return reponse;
    },

    async lireMessageErreur(reponse) {
        try {
            const erreur = await reponse.json();
            const details = Object.values(erreur.erreurs || {});
            return details.length > 0 ? details.join(" • ") : erreur.message;
        } catch (e) {
            return "Une erreur est survenue (code " + reponse.status + ")";
        }
    },

    async get(chemin) {
        const reponse = await this.requete(chemin);
        return reponse.json();
    },

    async post(chemin, donnees) {
        const reponse = await this.requete(chemin, { method: "POST", body: donnees ? JSON.stringify(donnees) : undefined });
        return reponse ? reponse.json().catch(() => null) : null;
    },

    async put(chemin, donnees) {
        const reponse = await this.requete(chemin, { method: "PUT", body: JSON.stringify(donnees) });
        return reponse ? reponse.json().catch(() => null) : null;
    },

    async supprimer(chemin) {
        await this.requete(chemin, { method: "DELETE" });
    },

    // Télécharge un fichier (rapport) et déclenche l'enregistrement dans le navigateur
    async telecharger(chemin) {
        const reponse = await this.requete(chemin);
        const entete = reponse.headers.get("Content-Disposition") || "";
        const correspondance = entete.match(/filename="?([^";]+)"?/);
        const nomFichier = correspondance ? correspondance[1] : "rapport";

        const blob = await reponse.blob();
        const lien = document.createElement("a");
        lien.href = URL.createObjectURL(blob);
        lien.download = nomFichier;
        document.body.appendChild(lien);
        lien.click();
        lien.remove();
        URL.revokeObjectURL(lien.href);
    }
};
