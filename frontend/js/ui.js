// Petits outils d'interface : messages, confirmation, formatage, chargement.
const UI = {
    // ----- Messages de succès / erreur (toasts Bootstrap) -----
    message(texte, type = "success") {
        let conteneur = document.getElementById("zone-messages");
        if (!conteneur) {
            conteneur = document.createElement("div");
            conteneur.id = "zone-messages";
            conteneur.className = "toast-container position-fixed top-0 end-0 p-3";
            conteneur.style.zIndex = 2000;
            document.body.appendChild(conteneur);
        }
        const icone = type === "success" ? "check-circle-fill" : "exclamation-triangle-fill";
        const toast = document.createElement("div");
        toast.className = "toast align-items-center text-bg-" + type + " border-0";
        toast.innerHTML = '<div class="d-flex"><div class="toast-body"><i class="bi bi-' + icone + ' me-2"></i>'
            + this.echapper(texte) + '</div><button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button></div>';
        conteneur.appendChild(toast);
        const instance = new bootstrap.Toast(toast, { delay: 4000 });
        toast.addEventListener("hidden.bs.toast", () => toast.remove());
        instance.show();
    },
    succes(texte) { this.message(texte, "success"); },
    erreur(texte) { this.message(texte, "danger"); },

    // ----- Confirmation avant suppression : retourne une promesse (true / false) -----
    confirmer(question, libelleBouton = "Supprimer") {
        return new Promise((resoudre) => {
            const modal = document.createElement("div");
            modal.className = "modal fade";
            modal.innerHTML = '<div class="modal-dialog modal-dialog-centered"><div class="modal-content">'
                + '<div class="modal-header"><h5 class="modal-title">Confirmation</h5><button type="button" class="btn-close" data-bs-dismiss="modal"></button></div>'
                + '<div class="modal-body">' + this.echapper(question) + '</div>'
                + '<div class="modal-footer"><button type="button" class="btn btn-light" data-bs-dismiss="modal">Annuler</button>'
                + '<button type="button" class="btn btn-danger" id="bouton-confirmer">' + this.echapper(libelleBouton) + '</button></div></div></div>';
            document.body.appendChild(modal);

            const instance = new bootstrap.Modal(modal);
            let reponse = false;
            modal.querySelector("#bouton-confirmer").addEventListener("click", () => { reponse = true; instance.hide(); });
            modal.addEventListener("hidden.bs.modal", () => { modal.remove(); resoudre(reponse); });
            instance.show();
        });
    },

    // ----- Indicateur de chargement -----
    chargement(element) {
        element.innerHTML = '<div class="text-center py-5"><div class="spinner-border text-primary" role="status"></div>'
            + '<div class="text-muted mt-2">Chargement...</div></div>';
    },

    // Désactive un bouton pendant un envoi
    boutonEnCours(bouton, enCours, texteNormal) {
        bouton.disabled = enCours;
        bouton.innerHTML = enCours
            ? '<span class="spinner-border spinner-border-sm me-2"></span>Veuillez patienter...'
            : texteNormal;
    },

    // ----- Formatage -----
    formaterMontant(valeur) {
        return new Intl.NumberFormat("fr-FR", { style: "currency", currency: DEVISE, minimumFractionDigits: 2, maximumFractionDigits: 2 }).format(valeur);
    },
    formaterDate(texteDate) {
        if (!texteDate) return "";
        const [annee, mois, jour] = texteDate.substring(0, 10).split("-");
        return jour + "/" + mois + "/" + annee;
    },
    formaterMois(texteMois) {
        const [annee, mois] = texteMois.split("-");
        const nom = new Date(annee, mois - 1, 1).toLocaleDateString("fr-FR", { month: "short", year: "2-digit" });
        return nom;
    },
    dateDuJour() {
        const maintenant = new Date();
        const mois = String(maintenant.getMonth() + 1).padStart(2, "0");
        const jour = String(maintenant.getDate()).padStart(2, "0");
        return maintenant.getFullYear() + "-" + mois + "-" + jour;
    },

    // Protège contre l'injection de HTML dans les textes saisis par l'utilisateur
    echapper(texte) {
        if (texte === null || texte === undefined) return "";
        return String(texte).replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
    },

    // État vide d'un tableau ou d'une liste
    etatVide(icone, titre, texte) {
        return '<div class="etat-vide"><i class="bi bi-' + icone + '"></i><div class="fw-semibold">'
            + this.echapper(titre) + '</div><div>' + this.echapper(texte) + '</div></div>';
    },

    // ----- Validation Bootstrap d'un formulaire -----
    formulaireValide(formulaire) {
        formulaire.classList.add("was-validated");
        return formulaire.checkValidity();
    },
    reinitialiserFormulaire(formulaire) {
        formulaire.reset();
        formulaire.classList.remove("was-validated");
    }
};
