// Tableau de bord : cartes statistiques + 3 graphiques Chart.js
Layout.initialiser("dashboard");

const champMois = document.getElementById("choix-mois");
const zoneChargement = document.getElementById("zone-chargement");
const contenu = document.getElementById("contenu-dashboard");
const graphiques = {}; // garde les graphiques pour pouvoir les remplacer quand le mois change

champMois.value = UI.dateDuJour().substring(0, 7);
champMois.addEventListener("change", chargerDashboard);
chargerDashboard();

async function chargerDashboard() {
    if (!champMois.value) return;
    contenu.classList.add("d-none");
    UI.chargement(zoneChargement);
    try {
        const donnees = await Api.get("/dashboard?mois=" + champMois.value);
        afficherCartes(donnees.resume);
        afficherGraphiqueEvolution(donnees.evolution);
        afficherGraphiqueCategories(donnees.depensesParCategorie);
        afficherGraphiqueComparaison(donnees.evolution);
        zoneChargement.innerHTML = "";
        contenu.classList.remove("d-none");
    } catch (erreur) {
        zoneChargement.innerHTML = "";
        UI.erreur(erreur.message);
    }
}

function afficherCartes(resume) {
    document.getElementById("total-revenus").textContent = UI.formaterMontant(resume.totalRevenus);
    document.getElementById("total-depenses").textContent = UI.formaterMontant(resume.totalDepenses);
    document.getElementById("solde").textContent = UI.formaterMontant(resume.solde);
    document.getElementById("taux-epargne").textContent = resume.tauxEpargne + " %";
}

// Remplace un graphique existant par un nouveau
function creerGraphique(idCanvas, configuration) {
    if (graphiques[idCanvas]) graphiques[idCanvas].destroy();
    graphiques[idCanvas] = new Chart(document.getElementById(idCanvas), configuration);
}

const OPTIONS_COMMUNES = { responsive: true, maintainAspectRatio: false };

function afficherGraphiqueEvolution(evolution) {
    creerGraphique("graphique-evolution", {
        type: "line",
        data: {
            labels: evolution.map((e) => UI.formaterMois(e.mois)),
            datasets: [{
                label: "Dépenses",
                data: evolution.map((e) => e.depenses),
                borderColor: "#dc2626", backgroundColor: "rgba(220, 38, 38, 0.1)",
                fill: true, tension: 0.3
            }]
        },
        options: { ...OPTIONS_COMMUNES, scales: { y: { beginAtZero: true } } }
    });
}

function afficherGraphiqueCategories(categories) {
    const zone = document.getElementById("zone-categories");
    // Si aucune dépense : on affiche un état vide à la place du graphique
    if (categories.length === 0) {
        if (graphiques["graphique-categories"]) { graphiques["graphique-categories"].destroy(); delete graphiques["graphique-categories"]; }
        zone.innerHTML = UI.etatVide("pie-chart", "Aucune dépense", "Rien à afficher pour ce mois.");
        return;
    }
    if (!document.getElementById("graphique-categories")) {
        zone.innerHTML = '<canvas id="graphique-categories"></canvas>';
    }
    creerGraphique("graphique-categories", {
        type: "doughnut",
        data: {
            labels: categories.map((c) => c.categorie),
            datasets: [{ data: categories.map((c) => c.total), backgroundColor: categories.map((c) => c.couleur) }]
        },
        options: { ...OPTIONS_COMMUNES, plugins: { legend: { position: "bottom" } } }
    });
}

function afficherGraphiqueComparaison(evolution) {
    creerGraphique("graphique-comparaison", {
        type: "bar",
        data: {
            labels: evolution.map((e) => UI.formaterMois(e.mois)),
            datasets: [
                { label: "Revenus", data: evolution.map((e) => e.revenus), backgroundColor: "#16a34a" },
                { label: "Dépenses", data: evolution.map((e) => e.depenses), backgroundColor: "#dc2626" }
            ]
        },
        options: { ...OPTIONS_COMMUNES, scales: { y: { beginAtZero: true } } }
    });
}
