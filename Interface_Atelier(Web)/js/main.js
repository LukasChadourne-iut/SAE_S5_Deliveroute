// Point d'entrée : menu et navigation entre les pages
import { getSession, clearSession } from "./auth.js";
import { html, $ } from "./ui/dom.js";
import { enTete } from "./ui/layout.js";
import { icon } from "./ui/icons.js";
import { erreurBloc } from "./ui/components.js";
import { config } from "./config.js";
import * as connexion from "./pages/connexion.js";
import * as accueil from "./pages/accueil.js";
import * as commandes from "./pages/commandes.js";
import * as commandeDetail from "./pages/commande-detail.js";
import { aVenir } from "./pages/a-venir.js";

// Menu de l'interface Atelier
const NAVIGATION_COMPLETE = [
  { groupe: "ESPACE ATELIER" },
  { chemin: "/", libelle: "Vue d'ensemble", icone: "dashboard", page: accueil },
  { chemin: "/commandes", libelle: "Commandes", icone: "document", page: commandes },
  { chemin: "/fabrication", libelle: "Fabrication", icone: "wrench", page: aVenir("fabrication") },
  { chemin: "/preparation", libelle: "Préparation des colis", icone: "package", page: aVenir("preparation") },
  { groupe: "RÉFÉRENTIELS" },
  { chemin: "/clients", libelle: "Clients", icone: "customers", page: aVenir("clients") },
  { chemin: "/catalogue", libelle: "Catalogue de pièces", icone: "box", page: aVenir("catalogue") },
  { groupe: "SUIVI DES LIVRAISONS" },
  { chemin: "/bons", libelle: "Bons de livraison", icone: "check", page: aVenir("bons") },
  { chemin: "/tournees", libelle: "Boucles de livraison", icone: "route", page: aVenir("tournees") },
];
const PARAMETRES_COMPLET = { chemin: "/parametres", libelle: "Paramètres", icone: "settings", page: aVenir("parametres") };

// Cache les pages pas encore faites (voir config.js)
const estPrete = (n) => n.groupe || config.afficherPagesAVenir || !n.page.aVenir;
const NAVIGATION = NAVIGATION_COMPLETE.filter(estPrete).filter(
  (n, i, liste) => !n.groupe || (liste[i + 1] && !liste[i + 1].groupe),
);
const PARAMETRES = estPrete(PARAMETRES_COMPLET) ? PARAMETRES_COMPLET : null;

// Pages avec un paramètre dans l'adresse
const ROUTES_DYNAMIQUES = [{ motif: /^\/commandes\/([\w-]+)$/, page: commandeDetail, menu: "/commandes" }];

function resoudre(chemin) {
  const entree = [...NAVIGATION, PARAMETRES].find((n) => n?.chemin === chemin);
  if (entree) return { page: entree.page, menu: entree.chemin, params: {} };
  for (const r of ROUTES_DYNAMIQUES) {
    const m = chemin.match(r.motif);
    if (m) return { page: r.page, menu: r.menu, params: { id: m[1] } };
  }
  return null;
}

function lienMenu(n, actif) {
  return html`<a class="nav-item ${n.chemin === actif ? "active" : ""}" href="#${n.chemin}"
    ${n.chemin === actif ? html`aria-current="page"` : ""}>${icon(n.icone)}<span>${n.libelle}</span></a>`;
}

function dessinerSquelette(session) {
  const u = session.utilisateur;
  document.body.className = "";
  $("#app").innerHTML = String(html`
    <div class="workshop-shell">
      <aside class="sidebar">
        <div class="logo">
          <div class="logo-mark"><span></span><span></span><span></span></div>
          <div class="logo-copy"><strong>T.G.V</strong><small>Tournée Générale Véloce</small></div>
        </div>
        <nav class="main-nav" aria-label="Navigation principale"></nav>
        <div class="sidebar-bottom">
          <div class="nav-params"></div>
          <div class="profile">
            <div class="avatar">${(u.prenom[0] + u.nom[0]).toUpperCase()}</div>
            <div><strong>${u.prenom} ${u.nom}</strong><small>Opérateur atelier</small></div>
            <button type="button" class="icon-button dark" id="deconnexion" title="Se déconnecter" aria-label="Se déconnecter">${icon("logout", 17)}</button>
          </div>
        </div>
      </aside>
      <main class="dashboard" id="contenu" tabindex="-1"></main>
    </div>
    ${config.useMock ? html`<div class="mock-banner">Données de démonstration (fausse API)</div>` : ""}`);
  $("#deconnexion").addEventListener("click", () => {
    clearSession();
    location.hash = "#/connexion";
  });
}

function majMenu(actif) {
  $(".main-nav").innerHTML = String(
    html`${NAVIGATION.map((n) => (n.groupe ? html`<p class="nav-label">${n.groupe}</p>` : lienMenu(n, actif)))}`,
  );
  $(".nav-params").innerHTML = PARAMETRES ? String(lienMenu(PARAMETRES, actif)) : "";
}

let jetonRendu = 0;

async function router() {
  const chemin = location.hash.replace(/^#/, "") || "/";
  const session = getSession();

  if (!session) {
    if (chemin !== "/connexion") {
      location.hash = "#/connexion";
      return;
    }
    document.body.className = "login-body";
    connexion.render($("#app"));
    return;
  }
  if (chemin === "/connexion") {
    location.hash = "#/";
    return;
  }

  if (!$(".workshop-shell")) dessinerSquelette(session);
  const route = resoudre(chemin);
  // Nouveau conteneur à chaque page pour supprimer les anciens écouteurs
  const ancien = $("#contenu");
  const contenu = ancien.cloneNode(false);
  ancien.replaceWith(contenu);
  if (!route && !config.afficherPagesAVenir) {
    location.hash = "#/";
    return;
  }
  if (!route) {
    majMenu(null);
    contenu.innerHTML = String(html`${enTete({ titre: "Page introuvable" })}<p><a href="#/">Retour à l'accueil</a></p>`);
    return;
  }
  majMenu(route.menu);
  const jeton = ++jetonRendu;
  try {
    // estActuel : évite d'afficher une page si on a changé de page entre-temps
    await route.page.render(contenu, route.params, { estActuel: () => jeton === jetonRendu });
  } catch (e) {
    if (jeton === jetonRendu) contenu.innerHTML = String(erreurBloc(e.message));
  }
  if (jeton === jetonRendu) contenu.focus({ preventScroll: true });
}

window.addEventListener("hashchange", router);
router();
