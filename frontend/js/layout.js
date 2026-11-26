// Construit la barre latérale (sidebar) commune à toutes les pages protégées.
const Layout = {
    LIENS: [
        { page: "dashboard", titre: "Tableau de bord", icone: "speedometer2" },
        { page: "revenus", titre: "Revenus", icone: "arrow-down-circle" },
        { page: "depenses", titre: "Dépenses", icone: "arrow-up-circle" },
        { page: "categories", titre: "Catégories", icone: "tags" },
        { page: "rapports", titre: "Rapports", icone: "file-earmark-bar-graph" },
        { page: "profil", titre: "Mon profil", icone: "person-circle" }
    ],

    initialiser(pageActive) {
        Auth.exigerConnexion();
        const utilisateur = Auth.getUtilisateur();
        const nom = utilisateur ? UI.echapper(utilisateur.nom) : "";

        const liens = this.LIENS.map((lien) =>
            '<a class="nav-link ' + (lien.page === pageActive ? "active" : "") + '" href="' + lien.page + '.html">'
            + '<i class="bi bi-' + lien.icone + '"></i>' + lien.titre + '</a>').join("");

        document.getElementById("conteneur-sidebar").innerHTML =
            '<div class="fond-sidebar" id="fond-sidebar"></div>'
            + '<aside class="sidebar" id="sidebar">'
            + '<div class="marque"><i class="bi bi-wallet2"></i>Mes Dépenses</div>'
            + '<nav class="nav flex-column">' + liens + '</nav>'
            + '<div class="pied-sidebar"><div class="small text-muted mb-2"><i class="bi bi-person me-1"></i><span id="nom-utilisateur-sidebar">' + nom + '</span></div>'
            + '<button class="btn btn-outline-secondary btn-sm w-100" id="bouton-deconnexion"><i class="bi bi-box-arrow-right me-1"></i>Se déconnecter</button></div>'
            + '</aside>';

        const sidebar = document.getElementById("sidebar");
        const fond = document.getElementById("fond-sidebar");
        const basculer = () => { sidebar.classList.toggle("ouverte"); fond.classList.toggle("visible"); };
        fond.addEventListener("click", basculer);
        document.getElementById("bouton-menu").addEventListener("click", basculer);
        document.getElementById("bouton-deconnexion").addEventListener("click", () => Auth.deconnecter());
    },

    // Met à jour le nom affiché après une modification du profil
    rafraichirNom() {
        const utilisateur = Auth.getUtilisateur();
        document.getElementById("nom-utilisateur-sidebar").textContent = utilisateur ? utilisateur.nom : "";
    }
};
