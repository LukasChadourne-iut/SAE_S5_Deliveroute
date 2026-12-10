// Page Commandes (US-04, US-05, US-06)
import { api } from "../api/index.js";
import { ETATS_COMMANDE } from "../rules.js";
import { html, $, formatDate, formatPoids } from "../ui/dom.js";
import { icon } from "../ui/icons.js";
import { badge, chargement, confirmer } from "../ui/components.js";
import { enTete } from "../ui/layout.js";
import { ouvrirFormulaireCommande, supprimerCommande } from "./commande-form.js";

const RAISON_BLOQUEE = "La fabrication a commencé : la commande ne peut plus être modifiée ni supprimée.";

export async function render(racine, _params, { estActuel }) {
  const etat = { filtre: "TOUS", recherche: "", commandes: [] };

  racine.innerHTML = String(html`
    ${enTete({
      titre: "Commandes",
      sousTitre: "Saisie et suivi des commandes clients",
      actions: html`<button type="button" class="primary-button" data-nouvelle>${icon("plus", 17)} Nouvelle commande</button>`,
    })}
    <div class="list-tools">
      <div class="segmented-filter" role="group" aria-label="Filtrer par état"></div>
      <label class="search wide">${icon("search", 17)}<input type="search" placeholder="Rechercher un numéro ou un client…" aria-label="Rechercher"></label>
    </div>
    <div class="panel data-panel" id="liste">${chargement()}</div>`);

  const filtres = $(".segmented-filter", racine);
  const liste = $("#liste", racine);

  const dessinerFiltres = () => {
    const compte = (code) => etat.commandes.filter((c) => code === "TOUS" || c.etat === code).length;
    filtres.innerHTML = String(html`${[["TOUS", "Toutes"], ...Object.entries(ETATS_COMMANDE).map(([k, v]) => [k, v.libelle])].map(
      ([code, libelle]) => html`<button type="button" data-filtre="${code}" class="${etat.filtre === code ? "active" : ""}"
        aria-pressed="${etat.filtre === code}">${libelle} <b>${compte(code)}</b></button>`,
    )}`);
  };

  const dessinerListe = () => {
    const q = etat.recherche.toLowerCase();
    const visibles = etat.commandes.filter(
      (c) =>
        (etat.filtre === "TOUS" || c.etat === etat.filtre) &&
        `${c.numero} ${c.client?.nom ?? ""} ${c.client?.ville ?? ""}`.toLowerCase().includes(q),
    );
    liste.innerHTML = String(html`
      <table class="data-table">
        <thead><tr><th>Commande</th><th>Client</th><th>Contenu</th><th>Saisie</th><th>Livraison prévue</th><th>État</th><th><span class="sr-only">Actions</span></th></tr></thead>
        <tbody>
          ${visibles.map(
            (c) => html`<tr>
              <td><a class="row-link" href="#/commandes/${c.id}">${c.numero}</a></td>
              <td>${c.client?.nom}<small>${c.client?.ville}</small></td>
              <td>${c.nombrePieces} pièce${c.nombrePieces > 1 ? "s" : ""}<small>${formatPoids(c.poidsTotal)}</small></td>
              <td>${formatDate(c.dateSaisie)}</td>
              <td>${formatDate(c.dateLivraisonPrevue)}</td>
              <td>${badge(ETATS_COMMANDE, c.etat)}</td>
              <td class="row-actions">
                <button type="button" class="icon-button" data-modifier="${c.id}" ${c.modifiable ? "" : "disabled"}
                  title="${c.modifiable ? "Modifier" : RAISON_BLOQUEE}" aria-label="Modifier ${c.numero}">${icon("edit", 16)}</button>
                <button type="button" class="icon-button" data-supprimer="${c.id}" ${c.modifiable ? "" : "disabled"}
                  title="${c.modifiable ? "Supprimer" : RAISON_BLOQUEE}" aria-label="Supprimer ${c.numero}">${icon("trash", 16)}</button>
              </td>
            </tr>`,
          )}
        </tbody>
      </table>
      ${visibles.length === 0 ? html`<p class="empty">Aucune commande ne correspond.</p>` : ""}`);
  };

  const recharger = async () => {
    etat.commandes = await api.listCommandes();
    if (!estActuel()) return;
    dessinerFiltres();
    dessinerListe();
  };

  racine.addEventListener("click", async (e) => {
    const f = e.target.closest("[data-filtre]");
    if (f) {
      etat.filtre = f.dataset.filtre;
      dessinerFiltres();
      dessinerListe();
      return;
    }
    if (e.target.closest("[data-nouvelle]")) {
      if (await ouvrirFormulaireCommande()) await recharger();
      return;
    }
    const m = e.target.closest("[data-modifier]");
    if (m) {
      const c = etat.commandes.find((x) => x.id === m.dataset.modifier);
      if (await ouvrirFormulaireCommande(c)) await recharger();
      return;
    }
    const s = e.target.closest("[data-supprimer]");
    if (s) {
      const c = etat.commandes.find((x) => x.id === s.dataset.supprimer);
      if (await supprimerCommande(c, confirmer)) await recharger();
    }
  });
  $("input[type=search]", racine).addEventListener("input", (e) => {
    etat.recherche = e.target.value;
    dessinerListe();
  });

  await recharger();
}
