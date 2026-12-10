// Détail d'une commande
import { api } from "../api/index.js";
import { ETATS_COMMANDE, ETATS_PIECE } from "../rules.js";
import { html, $, formatDate, formatPoids } from "../ui/dom.js";
import { icon } from "../ui/icons.js";
import { badge, chargement, confirmer } from "../ui/components.js";
import { enTete } from "../ui/layout.js";
import { ouvrirFormulaireCommande, supprimerCommande } from "./commande-form.js";

export async function render(racine, { id }, { estActuel }) {
  racine.innerHTML = String(chargement());
  const c = await api.getCommande(id);
  if (!estActuel()) return;

  const bloquee = !c.modifiable;
  racine.innerHTML = String(html`
    <a class="back-link" href="#/commandes">${icon("back", 16)} Toutes les commandes</a>
    ${enTete({
      surTitre: `Saisie le ${formatDate(c.dateSaisie)}`,
      titre: `Commande ${c.numero}`,
      sousTitre: `${c.client?.nom} — ${c.client?.ville}`,
      actions: html`
        <button type="button" class="secondary-button" data-supprimer ${bloquee ? "disabled" : ""}>${icon("trash", 16)} Supprimer</button>
        <button type="button" class="primary-button" data-modifier ${bloquee ? "disabled" : ""}>${icon("edit", 16)} Modifier</button>`,
    })}
    ${bloquee ? html`<p class="info-note">${icon("clock", 16)} La fabrication a commencé : cette commande ne peut plus être modifiée ni supprimée.</p>` : ""}

    <section class="summary-grid">
      <div class="panel summary"><small>État</small>${badge(ETATS_COMMANDE, c.etat)}</div>
      <div class="panel summary"><small>Livraison prévue</small><strong>${formatDate(c.dateLivraisonPrevue)}</strong></div>
      <div class="panel summary"><small>Pièces</small><strong>${c.nombrePieces}</strong></div>
      <div class="panel summary"><small>Poids total</small><strong>${formatPoids(c.poidsTotal)}</strong></div>
    </section>

    <section class="panel data-panel">
      <div class="panel-heading"><div><h2>Pièces commandées</h2><p>Lignes de la commande</p></div></div>
      <table class="data-table">
        <thead><tr><th>Référence</th><th>Désignation</th><th>Quantité</th><th>Poids unitaire</th><th>Poids</th></tr></thead>
        <tbody>${c.lignes.map(
          (l) => html`<tr><td><strong>${l.piece.reference}</strong></td><td>${l.piece.designation}</td><td>${l.quantite}</td>
            <td>${formatPoids(l.piece.poids)}</td><td>${formatPoids(l.piece.poids * l.quantite)}</td></tr>`,
        )}</tbody>
      </table>
    </section>

    <section class="panel data-panel">
      <div class="panel-heading"><div><h2>Suivi des pièces</h2><p>Un exemplaire par pièce à fabriquer, avec son état et sa date de fabrication.</p></div></div>
      <table class="data-table">
        <thead><tr><th>N°</th><th>Pièce</th><th>État</th><th>Fabriquée le</th></tr></thead>
        <tbody>${c.exemplaires.map(
          (e, i) => html`<tr><td>${i + 1}</td><td>${e.piece.reference} — ${e.piece.designation}</td>
            <td>${badge(ETATS_PIECE, e.etat)}</td><td>${formatDate(e.dateFabrication)}</td></tr>`,
        )}</tbody>
      </table>
    </section>`);

  $("[data-modifier]", racine).addEventListener("click", async () => {
    if (await ouvrirFormulaireCommande(c)) render(racine, { id }, { estActuel });
  });
  $("[data-supprimer]", racine).addEventListener("click", async () => {
    if (await supprimerCommande(c, confirmer)) location.hash = "#/commandes";
  });
}
