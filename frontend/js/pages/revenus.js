// Page des revenus : liste + ajout / modification / suppression
Layout.initialiser("revenus");

const zoneListe = document.getElementById("zone-liste");
const formulaire = document.getElementById("formulaire-revenu");
const modal = new bootstrap.Modal(document.getElementById("modal-revenu"));
const boutonEnregistrer = document.getElementById("bouton-enregistrer");
let revenus = [];
let idEnModification = null; // null = ajout, sinon id du revenu modifié

document.getElementById("bouton-ajouter").addEventListener("click", () => ouvrirFormulaire(null));
formulaire.addEventListener("submit", enregistrer);
chargerRevenus();

async function chargerRevenus() {
    UI.chargement(zoneListe);
    try {
        revenus = await Api.get("/revenus");
        afficherListe();
    } catch (erreur) {
        zoneListe.innerHTML = "";
        UI.erreur(erreur.message);
    }
}

function afficherListe() {
    if (revenus.length === 0) {
        zoneListe.innerHTML = UI.etatVide("cash-coin", "Aucun revenu", "Cliquez sur « Ajouter un revenu » pour commencer.");
        return;
    }
    const lignes = revenus.map((r) => '<tr>'
        + '<td>' + UI.formaterDate(r.dateOperation) + '</td>'
        + '<td>' + UI.echapper(r.source) + '</td>'
        + '<td class="text-muted">' + UI.echapper(r.description) + '</td>'
        + '<td class="text-end montant-revenu">+ ' + UI.formaterMontant(r.montant) + '</td>'
        + '<td class="text-end text-nowrap">'
        + '<button class="btn btn-sm btn-outline-primary me-1" data-action="modifier" data-id="' + r.idOperation + '"><i class="bi bi-pencil"></i></button>'
        + '<button class="btn btn-sm btn-outline-danger" data-action="supprimer" data-id="' + r.idOperation + '"><i class="bi bi-trash"></i></button>'
        + '</td></tr>').join("");

    zoneListe.innerHTML = '<table class="table table-hover mb-0"><thead><tr><th>Date</th><th>Source</th><th>Description</th>'
        + '<th class="text-end">Montant</th><th></th></tr></thead><tbody>' + lignes + '</tbody></table>';

    zoneListe.querySelectorAll("button[data-action]").forEach((bouton) => {
        const id = Number(bouton.dataset.id);
        bouton.addEventListener("click", () => bouton.dataset.action === "modifier" ? ouvrirFormulaire(id) : supprimer(id));
    });
}

function ouvrirFormulaire(id) {
    UI.reinitialiserFormulaire(formulaire);
    idEnModification = id;
    document.getElementById("titre-modal").textContent = id ? "Modifier le revenu" : "Ajouter un revenu";
    if (id) {
        const revenu = revenus.find((r) => r.idOperation === id);
        document.getElementById("montant").value = revenu.montant;
        document.getElementById("date").value = revenu.dateOperation;
        document.getElementById("source").value = revenu.source;
        document.getElementById("description").value = revenu.description || "";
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
        source: document.getElementById("source").value,
        description: document.getElementById("description").value
    };
    UI.boutonEnCours(boutonEnregistrer, true);
    try {
        if (idEnModification) {
            await Api.put("/revenus/" + idEnModification, donnees);
            UI.succes("Revenu modifié");
        } else {
            await Api.post("/revenus", donnees);
            UI.succes("Revenu ajouté");
        }
        modal.hide();
        await chargerRevenus();
    } catch (erreur) {
        UI.erreur(erreur.message);
    } finally {
        UI.boutonEnCours(boutonEnregistrer, false, "Enregistrer");
    }
}

async function supprimer(id) {
    if (!(await UI.confirmer("Voulez-vous vraiment supprimer ce revenu ?"))) return;
    try {
        await Api.supprimer("/revenus/" + id);
        UI.succes("Revenu supprimé");
        await chargerRevenus();
    } catch (erreur) {
        UI.erreur(erreur.message);
    }
}
