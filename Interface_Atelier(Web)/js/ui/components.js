// Composants communs : badge, notification, modale, confirmation
import { html, $ } from "./dom.js";
import { icon } from "./icons.js";

export function badge(etats, code) {
  const e = etats[code] ?? { libelle: code, ton: "ink" };
  return html`<span class="status ${e.ton}"><i></i>${e.libelle}</span>`;
}

export function toast(message, type = "succes") {
  let zone = $("#toasts");
  if (!zone) {
    zone = document.createElement("div");
    zone.id = "toasts";
    zone.setAttribute("aria-live", "polite");
    document.body.append(zone);
  }
  const el = document.createElement("div");
  el.className = `toast ${type}`;
  el.textContent = message;
  zone.append(el);
  setTimeout(() => el.remove(), 4500);
}

// Ouvre une modale (fermeture : Échap, croix ou clic à l'extérieur)
export function ouvrirModale({ titre, sousTitre = "", contenu, large = false }) {
  const precedent = document.activeElement;
  const fond = document.createElement("div");
  fond.className = "modal-backdrop";
  fond.innerHTML = String(html`
    <div class="modal ${large ? "large" : ""}" role="dialog" aria-modal="true" aria-labelledby="modal-titre">
      <div class="modal-head">
        <div><h2 id="modal-titre">${titre}</h2>${sousTitre && html`<p>${sousTitre}</p>`}</div>
        <button type="button" class="icon-button" data-fermer aria-label="Fermer">${icon("close")}</button>
      </div>
      ${contenu}
    </div>`);
  const fermer = () => {
    document.removeEventListener("keydown", surTouche);
    fond.remove();
    precedent?.focus?.();
  };
  const surTouche = (e) => e.key === "Escape" && fermer();
  document.addEventListener("keydown", surTouche);
  fond.addEventListener("mousedown", (e) => e.target === fond && fermer());
  fond.addEventListener("click", (e) => e.target.closest("[data-fermer]") && fermer());
  document.body.append(fond);
  fond.querySelector("input, select, textarea, button:not([data-fermer])")?.focus();
  return { el: fond, fermer };
}

// Fenêtre de confirmation, renvoie true ou false
export function confirmer({ titre, message, libelleOk = "Confirmer", danger = false }) {
  return new Promise((resoudre) => {
    const { el, fermer } = ouvrirModale({
      titre,
      contenu: html`
        <p class="modal-text">${message}</p>
        <div class="modal-actions">
          <button type="button" class="secondary-button" data-fermer>Annuler</button>
          <button type="button" class="${danger ? "danger-button" : "primary-button"}" data-ok>${libelleOk}</button>
        </div>`,
    });
    let reponse = false;
    el.querySelector("[data-ok]").addEventListener("click", () => {
      reponse = true;
      fermer();
    });
    new MutationObserver((_, obs) => {
      if (!el.isConnected) {
        obs.disconnect();
        resoudre(reponse);
      }
    }).observe(document.body, { childList: true });
  });
}

export function chargement() {
  return html`<div class="loading" role="status">Chargement…</div>`;
}

export function erreurBloc(message) {
  return html`<div class="panel error-panel" role="alert"><strong>Impossible d'afficher la page.</strong><p>${message}</p></div>`;
}
