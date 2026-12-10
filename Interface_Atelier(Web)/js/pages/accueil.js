// Page d'accueil
import { api } from "../api/index.js";
import { ETATS_COMMANDE } from "../rules.js";
import { getSession } from "../auth.js";
import { html, formatDate, formatPoids } from "../ui/dom.js";
import { icon } from "../ui/icons.js";
import { badge, chargement } from "../ui/components.js";
import { enTete } from "../ui/layout.js";

function indicateur(icone, valeur, libelle, detail, variante) {
  return html`<div class="metric-card ${variante}">
    <div class="metric-icon">${icon(icone, 19)}</div>
    <div><span class="metric-value">${valeur}</span><p>${libelle}</p><small>${detail}</small></div>
  </div>`;
}

export async function render(racine, _params, { estActuel }) {
  const prenom = getSession()?.utilisateur.prenom ?? "";
  racine.innerHTML = String(html`${enTete({ titre: `Bonjour ${prenom},`, sousTitre: "Voici l'activité de l'atelier." })}${chargement()}`);
  const commandes = await api.listCommandes();
  if (!estActuel()) return;

  const par = (etat) => commandes.filter((c) => c.etat === etat);
  const exemplaires = commandes.flatMap((c) => c.exemplaires);
  const aFaire = exemplaires.filter((e) => e.etat === "A_FAIRE").length;
  const enCours = exemplaires.filter((e) => e.etat === "EN_FABRICATION").length;
  const pretes = par("PRETE");

  racine.innerHTML = String(html`
    ${enTete({
      titre: `Bonjour ${prenom},`,
      sousTitre: "Voici l'activité de l'atelier.",
      actions: html`<a class="primary-button" href="#/commandes">${icon("document", 17)} Gérer les commandes</a>`,
    })}
    <section class="metrics" aria-label="Indicateurs">
      ${indicateur("document", par("EN_PRODUCTION").length, "Commandes en production", `${commandes.length} commandes au total`, "ink")}
      ${indicateur("wrench", aFaire + enCours, "Pièces à fabriquer", `${enCours} en cours de fabrication`, "blue")}
      ${indicateur("check", pretes.length, "Commandes prêtes à livrer", `${pretes.reduce((s, c) => s + c.nombrePieces, 0)} pièces en stock`, "green")}
      ${indicateur("truck", par("EN_LIVRAISON").length, "En cours de livraison", `${par("PARTIELLEMENT_LIVREE").length} partiellement livrée(s)`, "orange")}
    </section>
    <section class="panel data-panel">
      <div class="panel-heading">
        <div><h2>Commandes récentes</h2><p>Les 5 dernières commandes saisies</p></div>
        <a class="text-button" href="#/commandes">Voir toutes ${icon("chevron", 16)}</a>
      </div>
      <table class="data-table">
        <thead><tr><th>Commande</th><th>Client</th><th>Contenu</th><th>Livraison prévue</th><th>État</th></tr></thead>
        <tbody>${commandes.slice(0, 5).map(
          (c) => html`<tr>
            <td><a class="row-link" href="#/commandes/${c.id}">${c.numero}</a></td>
            <td>${c.client?.nom}<small>${c.client?.ville}</small></td>
            <td>${c.nombrePieces} pièce${c.nombrePieces > 1 ? "s" : ""}<small>${formatPoids(c.poidsTotal)}</small></td>
            <td>${formatDate(c.dateLivraisonPrevue)}</td>
            <td>${badge(ETATS_COMMANDE, c.etat)}</td>
          </tr>`,
        )}</tbody>
      </table>
    </section>`);
}
