// Page des rapports : génération, résumé et téléchargement (PDF / Excel / CSV)
Layout.initialiser("rapports");

const formulaire = document.getElementById("formulaire-rapport");
const boutonGenerer = document.getElementById("bouton-generer");
const champDebut = document.getElementById("date-debut");
const champFin = document.getElementById("date-fin");
const zoneHistorique = document.getElementById("zone-historique");
const NOMS_FORMATS = { PDF: "PDF", EXCEL: "Excel", CSV: "CSV" };

// Période par défaut : du 1er du mois à aujourd'hui
champDebut.value = UI.dateDuJour().substring(0, 8) + "01";
champFin.value = UI.dateDuJour();

formulaire.addEventListener("submit", genererRapport);
chargerHistorique();

function verifierDates() {
    const inverse = champDebut.value && champFin.value && champFin.value < champDebut.value;
    champFin.setCustomValidity(inverse ? "inverse" : "");
    document.getElementById("erreur-date-fin").textContent = inverse
        ? "La date de fin doit être après la date de début." : "La date de fin est obligatoire.";
}

async function genererRapport(evenement) {
    evenement.preventDefault();
    verifierDates();
    if (!UI.formulaireValide(formulaire)) return;

    const format = document.getElementById("format").value;
    UI.boutonEnCours(boutonGenerer, true);
    try {
        const rapport = await Api.post("/rapports", { dateDebut: champDebut.value, dateFin: champFin.value, format: format });
        afficherResume(rapport);
        await Api.telecharger("/rapports/" + rapport.idRapport + "/export");
        UI.succes("Rapport généré");
        await chargerHistorique();
    } catch (erreur) {
        UI.erreur(erreur.message);
    } finally {
        UI.boutonEnCours(boutonGenerer, false, '<i class="bi bi-file-earmark-arrow-down me-1"></i>Générer et télécharger');
    }
}

function afficherResume(rapport) {
    document.getElementById("carte-resume").classList.remove("d-none");
    document.getElementById("resume-periode").textContent = "(" + UI.formaterDate(rapport.dateDebut) + " au " + UI.formaterDate(rapport.dateFin) + ")";
    document.getElementById("resume-revenus").textContent = UI.formaterMontant(rapport.resume.totalRevenus);
    document.getElementById("resume-depenses").textContent = UI.formaterMontant(rapport.resume.totalDepenses);
    document.getElementById("resume-solde").textContent = UI.formaterMontant(rapport.resume.solde);
    document.getElementById("resume-epargne").textContent = rapport.resume.tauxEpargne + " %";
}

async function chargerHistorique() {
    UI.chargement(zoneHistorique);
    try {
        const rapports = await Api.get("/rapports");
        if (rapports.length === 0) {
            zoneHistorique.innerHTML = UI.etatVide("file-earmark-text", "Aucun rapport", "Les rapports générés apparaîtront ici.");
            return;
        }
        const lignes = rapports.map((r) => '<tr>'
            + '<td>' + UI.formaterDate(r.dateDebut) + ' → ' + UI.formaterDate(r.dateFin) + '</td>'
            + '<td>' + UI.formaterMontant(r.resume.solde) + '</td>'
            + '<td class="text-end text-nowrap">'
            + ["PDF", "EXCEL", "CSV"].map((f) => '<button class="btn btn-sm btn-outline-secondary ms-1" data-id="' + r.idRapport + '" data-format="' + f + '">' + NOMS_FORMATS[f] + '</button>').join("")
            + '</td></tr>').join("");
        zoneHistorique.innerHTML = '<table class="table table-hover mb-0"><thead><tr><th>Période</th><th>Solde</th><th class="text-end">Télécharger</th></tr></thead><tbody>' + lignes + '</tbody></table>';

        zoneHistorique.querySelectorAll("button[data-format]").forEach((bouton) => {
            bouton.addEventListener("click", async () => {
                try {
                    await Api.telecharger("/rapports/" + bouton.dataset.id + "/export?format=" + bouton.dataset.format);
                } catch (erreur) {
                    UI.erreur(erreur.message);
                }
            });
        });
    } catch (erreur) {
        zoneHistorique.innerHTML = "";
        UI.erreur(erreur.message);
    }
}
