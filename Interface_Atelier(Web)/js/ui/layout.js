// En-tête des pages
import { html, formatJour } from "./dom.js";

export function enTete({ titre, surTitre = formatJour(new Date()), sousTitre = "", actions = "" }) {
  return html`<header class="desktop-header">
      <div><p>${surTitre}</p><h1>${titre}</h1>${sousTitre && html`<span>${sousTitre}</span>`}</div>
      <div class="header-actions">${actions}</div>
    </header>`;
}
