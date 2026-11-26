// Page des dépenses : liste + ajout / modification / suppression
Layout.initialiser("depenses");

const zoneListe = document.getElementById("zone-liste");
const formulaire = document.getElementById("formulaire-depense");
const modal = new bootstrap.Modal(document.getElementById("modal-depense"));
const boutonEnregistrer = document.getElementById("bouton-enregistrer");
const listeCategories = document.getElementById("categorie");
let depenses = [];
let categories = [];
let idEnModification = null;

document.getElementById("bouton-ajouter").addEventListener("click", () => ouvrirFormulaire(null));
formulaire.addEventListener("submit", enregistrer);
chargerDonnees();

async function chargerDonnees() {
    UI.chargement(zoneListe);
    try {
        [depenses, categories] = await Promise.all([Api.get("/depenses"), Api.get("/categories")]);
        remplirListeCategories();
        afficherListe();
    } catch (erreur) {
        zoneListe.innerHTML = "";
        UI.erreur(erreur.message);
    }
}

function remplirListeCategories() {
    listeCategories.innerHTML = '<option value="">Choisir...</option>' + categories.map((c) =>
        '<option value="' + c.idCategorie + '">' + UI.echapper(c.nom) + '</option>').join("");
}

function afficherListe() {
    if (depenses.length === 0) {
        zoneListe.innerHTML = UI.etatVide("cart", "Aucune dépense", "Cliquez sur « Ajouter une dépense » pour commencer.");
        return;
    }
    const lignes = depenses.map((d) => '<tr>'
        + '<td>' + UI.formaterDate(d.dateOperation) + '</td>'
        + '<td><span class="pastille" style="background:' + UI.echapper(d.couleurCategorie) + '"></span>' + UI.echapper(d.nomCategorie) + '</td>'
        + '<td class="text-muted">' + UI.echapper(d.description) + '</td>'
        + '<td class="text-end montant-depense">- ' + UI.formaterMontant(d.montant) + '</td>'
        + '<td class="text-end text-nowrap">'
        + '<button class="btn btn-sm btn-outline-primary me-1" data-action="modifier" data-id="' + d.idOperation + '"><i class="bi bi-pencil"></i></button>'
        + '<button class="btn btn-sm btn-outline-danger" data-action="supprimer" data-id="' + d.idOperation + '"><i class="bi bi-trash"></i></button>'
        + '</td></tr>').join("");

    zoneListe.innerHTML = '<table class="table table-hover mb-0"><thead><tr><th>Date</th><th>Catégorie</th><th>Description</th>'
        + '<th class="text-end">Montant</th><th></th></tr></thead><tbody>' + lignes + '</tbody></table>';

    zoneListe.querySelectorAll("button[data-action]").forEach((bouton) => {
        const id = Number(bouton.dataset.id);
        bouton.addEventListener("click", () => bouton.dataset.action === "modifier" ? ouvrirFormulaire(id) : supprimer(id));
    });
}

function ouvrirFormulaire(id) {
    if (categories.length === 0) {
        UI.erreur("Créez d'abord une catégorie dans la page « Catégories ».");
        return;
    }
    UI.reinitialiserFormulaire(formulaire);
    idEnModification = id;
    document.getElementById("titre-modal").textContent = id ? "Modifier la dépense" : "Ajouter une dépense";
    if (id) {
        const depense = depenses.find((d) => d.idOperation === id);
        document.getElementById("montant").value = depense.montant;
        document.getElementById("date").value = depense.dateOperation;
        listeCategories.value = depense.idCategorie;
        document.getElementById("description").value = depense.description || "";
    } else {
        document.getElementById("date").value = UI.dateDuJour();
    }
    modal.show();
}

async function enregistrer(evenement) {
    evenement.preventDefault();
    if (!UI.formulaireValide(formulaire)) return;

    const donnees = {
        montant: Number(document.getElementById("montant").value),
        dateOperation: document.getElementById("date").value,
        idCategorie: Number(listeCategories.value),
        description: document.getElementById("description").value
    };
    UI.boutonEnCours(boutonEnregistrer, true);
    try {
        if (idEnModification) {
            await Api.put("/depenses/" + idEnModification, donnees);
            UI.succes("Dépense modifiée");
        } else {
            await Api.post("/depenses", donnees);
            UI.succes("Dépense ajoutée");
        }
        modal.hide();
        await chargerDonnees();
    } catch (erreur) {
        UI.erreur(erreur.message);
    } finally {
        UI.boutonEnCours(boutonEnregistrer, false, "Enregistrer");
    }
}

async function supprimer(id) {
    if (!(await UI.confirmer("Voulez-vous vraiment supprimer cette dépense ?"))) return;
    try {
        await Api.supprimer("/depenses/" + id);
        UI.succes("Dépense supprimée");
        await chargerDonnees();
    } catch (erreur) {
        UI.erreur(erreur.message);
    }
}
