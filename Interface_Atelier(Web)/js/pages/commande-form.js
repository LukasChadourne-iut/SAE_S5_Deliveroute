// Formulaire d'ajout et de modification d'une commande
import { api } from "../api/index.js";
import { LIMITES, jeudiSuivant, validerCommande, totalPieces, poidsLignes } from "../rules.js";
import { html, $, $$, isoDate, formatPoids } from "../ui/dom.js";
import { icon } from "../ui/icons.js";
import { ouvrirModale, toast } from "../ui/components.js";

// commande = null pour une création
export async function ouvrirFormulaireCommande(commande = null) {
  const [clients, catalogue] = await Promise.all([api.listClients(), api.listPieces()]);
  const lignesInitiales = commande
    ? commande.lignes.map((l) => ({ pieceId: l.pieceId, quantite: l.quantite }))
    : [{ pieceId: null, quantite: 1 }];

  const optionsPieces = (choisie) =>
    html`<option value="">Choisir une pièce…</option>${catalogue.map(
      (p) => html`<option value="${p.id}" ${p.id === choisie ? "selected" : ""}>${p.reference} — ${p.designation} (${formatPoids(p.poids)})</option>`,
    )}`;

  const ligneHtml = (l) => html`
    <div class="order-line">
      <select name="piece" aria-label="Pièce">${optionsPieces(l.pieceId)}</select>
      <input name="quantite" type="number" min="1" max="${LIMITES.piecesParCommande}" step="1" value="${l.quantite}" aria-label="Quantité">
      <button type="button" class="icon-button" data-retirer aria-label="Retirer la ligne">${icon("trash", 16)}</button>
    </div>`;

  return new Promise((resoudre) => {
    let resultat = null;
    const { el, fermer } = ouvrirModale({
      titre: commande ? `Modifier la commande ${commande.numero}` : "Nouvelle commande",
      sousTitre: `Au plus ${LIMITES.piecesParCommande} pièces par commande. Les pièces passent à l'état « à faire » à l'enregistrement.`,
      large: true,
      contenu: html`
        <form class="modal-form" novalidate>
          <div class="form-split">
            <label>Client
              <select name="client" required>
                <option value="">Sélectionner un client…</option>
                ${clients.map((c) => html`<option value="${c.id}" ${commande?.clientId === c.id ? "selected" : ""}>${c.nom} — ${c.ville}</option>`)}
              </select>
            </label>
            <label>Livraison prévue
              <input name="date" type="date" required value="${commande?.dateLivraisonPrevue ?? isoDate(jeudiSuivant())}">
              <small>Par défaut : le jeudi suivant.</small>
            </label>
          </div>
          <fieldset>
            <legend>Pièces commandées</legend>
            <div class="order-lines">${lignesInitiales.map(ligneHtml)}</div>
            <button type="button" class="text-button" data-ajouter>${icon("plus", 15)} Ajouter une pièce</button>
          </fieldset>
          <div class="order-total" aria-live="polite"></div>
          <ul class="form-error" role="alert" hidden></ul>
          <div class="modal-actions">
            <button type="button" class="secondary-button" data-fermer>Annuler</button>
            <button type="submit" class="primary-button">${icon("check", 16)} ${commande ? "Enregistrer" : "Créer la commande"}</button>
          </div>
        </form>`,
    });

    const form = $("form", el);
    const zoneLignes = $(".order-lines", el);
    const zoneErreurs = $(".form-error", el);

    const lireLignes = () =>
      $$(".order-line", el).map((ligne) => ({
        pieceId: $("select", ligne).value || null,
        quantite: Number($("input", ligne).value),
      }));
    const lire = () => ({
      clientId: form.client.value || null,
      dateLivraisonPrevue: form.date.value,
      lignes: lireLignes().filter((l) => l.pieceId),
    });

    const majTotal = () => {
      const lignes = lireLignes().filter((l) => l.pieceId);
      const total = totalPieces(lignes);
      const trop = total > LIMITES.piecesParCommande;
      $(".order-total", el).innerHTML = String(html`
        <span class="${trop ? "over" : ""}"><strong>${total} / ${LIMITES.piecesParCommande}</strong> pièces</span>
        <span>Poids total : <strong>${formatPoids(poidsLignes(lignes, catalogue))}</strong></span>`);
    };
    const afficherErreurs = (erreurs) => {
      zoneErreurs.innerHTML = String(html`${erreurs.map((e) => html`<li>${e}</li>`)}`);
      zoneErreurs.hidden = erreurs.length === 0;
    };

    el.addEventListener("input", () => {
      majTotal();
      afficherErreurs([]);
    });
    el.addEventListener("click", (e) => {
      if (e.target.closest("[data-ajouter]")) {
        zoneLignes.insertAdjacentHTML("beforeend", String(ligneHtml({ pieceId: null, quantite: 1 })));
        $$(".order-line select", el).at(-1).focus();
        majTotal();
      }
      const retirer = e.target.closest("[data-retirer]");
      if (retirer) {
        if ($$(".order-line", el).length > 1) retirer.closest(".order-line").remove();
        else {
          $(".order-line select", el).value = "";
          $(".order-line input", el).value = 1;
        }
        majTotal();
      }
    });

    form.addEventListener("submit", async (e) => {
      e.preventDefault();
      const donnees = lire();
      const erreurs = validerCommande(donnees, catalogue);
      afficherErreurs(erreurs);
      if (erreurs.length) return;
      const bouton = $("button[type=submit]", form);
      bouton.disabled = true;
      try {
        resultat = commande ? await api.updateCommande(commande.id, donnees) : await api.createCommande(donnees);
        toast(commande ? `Commande ${resultat.numero} modifiée.` : `Commande ${resultat.numero} créée.`);
        fermer();
      } catch (err) {
        afficherErreurs([err.message]);
        bouton.disabled = false;
      }
    });

    new MutationObserver((_, obs) => {
      if (!el.isConnected) {
        obs.disconnect();
        resoudre(resultat);
      }
    }).observe(document.body, { childList: true });
    majTotal();
  });
}

// Suppression avec confirmation
export async function supprimerCommande(commande, confirmer) {
  const ok = await confirmer({
    titre: `Supprimer la commande ${commande.numero} ?`,
    message: `La commande de ${commande.client?.nom ?? "ce client"} (${commande.nombrePieces} pièces) sera définitivement supprimée.`,
    libelleOk: "Supprimer",
    danger: true,
  });
  if (!ok) return false;
  try {
    await api.deleteCommande(commande.id);
    toast(`Commande ${commande.numero} supprimée.`);
    return true;
  } catch (err) {
    toast(err.message, "erreur");
    return false;
  }
}
