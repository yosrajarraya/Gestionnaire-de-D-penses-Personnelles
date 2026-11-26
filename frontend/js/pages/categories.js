// Page des catégories : cartes colorées + ajout / modification / suppression
Layout.initialiser("categories");

const zoneListe = document.getElementById("zone-liste");
const formulaire = document.getElementById("formulaire-categorie");
const modal = new bootstrap.Modal(document.getElementById("modal-categorie"));
const boutonEnregistrer = document.getElementById("bouton-enregistrer");
let categories = [];
let idEnModification = null;

document.getElementById("bouton-ajouter").addEventListener("click", () => ouvrirFormulaire(null));
formulaire.addEventListener("submit", enregistrer);
chargerCategories();

async function chargerCategories() {
    UI.chargement(zoneListe);
    try {
        categories = await Api.get("/categories");
        afficherListe();
    } catch (erreur) {
        zoneListe.innerHTML = "";
        UI.erreur(erreur.message);
    }
}

function afficherListe() {
    if (categories.length === 0) {
        zoneListe.innerHTML = '<div class="carte">' + UI.etatVide("tags", "Aucune catégorie", "Créez votre première catégorie.") + '</div>';
        return;
    }
    zoneListe.innerHTML = '<div class="row g-3">' + categories.map((c) =>
        '<div class="col-12 col-md-6 col-xl-4"><div class="carte carte-categorie p-3" style="border-left-color:' + UI.echapper(c.couleur) + '">'
        + '<div class="d-flex justify-content-between align-items-start">'
        + '<div><div class="fw-semibold"><span class="pastille" style="background:' + UI.echapper(c.couleur) + '"></span>' + UI.echapper(c.nom) + '</div>'
        + '<div class="text-muted small">' + (UI.echapper(c.description) || "Aucune description") + '</div></div>'
        + '<div class="text-nowrap">'
        + '<button class="btn btn-sm btn-outline-primary me-1" data-action="modifier" data-id="' + c.idCategorie + '"><i class="bi bi-pencil"></i></button>'
        + '<button class="btn btn-sm btn-outline-danger" data-action="supprimer" data-id="' + c.idCategorie + '"><i class="bi bi-trash"></i></button>'
        + '</div></div></div></div>').join("") + '</div>';

    zoneListe.querySelectorAll("button[data-action]").forEach((bouton) => {
        const id = Number(bouton.dataset.id);
        bouton.addEventListener("click", () => bouton.dataset.action === "modifier" ? ouvrirFormulaire(id) : supprimer(id));
    });
}

function ouvrirFormulaire(id) {
    UI.reinitialiserFormulaire(formulaire);
    idEnModification = id;
    document.getElementById("titre-modal").textContent = id ? "Modifier la catégorie" : "Nouvelle catégorie";
    if (id) {
        const categorie = categories.find((c) => c.idCategorie === id);
        document.getElementById("nom").value = categorie.nom;
        document.getElementById("description").value = categorie.description || "";
        document.getElementById("couleur").value = categorie.couleur;
    } else {
        document.getElementById("couleur").value = "#4f46e5";
    }
    modal.show();
}

async function enregistrer(evenement) {
    evenement.preventDefault();
    if (!UI.formulaireValide(formulaire)) return;

    const donnees = {
        nom: document.getElementById("nom").value,
        description: document.getElementById("description").value,
        couleur: document.getElementById("couleur").value
    };
    UI.boutonEnCours(boutonEnregistrer, true);
    try {
        if (idEnModification) {
            await Api.put("/categories/" + idEnModification, donnees);
            UI.succes("Catégorie modifiée");
        } else {
            await Api.post("/categories", donnees);
            UI.succes("Catégorie créée");
        }
        modal.hide();
        await chargerCategories();
    } catch (erreur) {
        UI.erreur(erreur.message);
    } finally {
        UI.boutonEnCours(boutonEnregistrer, false, "Enregistrer");
    }
}

async function supprimer(id) {
    if (!(await UI.confirmer("Voulez-vous vraiment supprimer cette catégorie ?"))) return;
    try {
        await Api.supprimer("/categories/" + id);
        UI.succes("Catégorie supprimée");
        await chargerCategories();
    } catch (erreur) {
        UI.erreur(erreur.message); // ex. : catégorie utilisée par des dépenses
    }
}
