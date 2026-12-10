// Fonctions utiles pour l'affichage
// html`...` échappe les valeurs pour éviter l'injection de HTML

const ECHAP = { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" };
export const escape = (v) => String(v ?? "").replace(/[&<>"']/g, (c) => ECHAP[c]);

class Brut {
  constructor(s) {
    this.s = s;
  }
  toString() {
    return this.s;
  }
}
// HTML à insérer sans échappement
export const raw = (s) => new Brut(s);

function rendre(v) {
  if (v instanceof Brut) return v.s;
  if (Array.isArray(v)) return v.map(rendre).join("");
  if (v === false || v === null || v === undefined) return "";
  return escape(v);
}

export function html(chaines, ...valeurs) {
  return raw(chaines.reduce((acc, s, i) => acc + s + (i < valeurs.length ? rendre(valeurs[i]) : ""), ""));
}

export const $ = (sel, racine = document) => racine.querySelector(sel);
export const $$ = (sel, racine = document) => [...racine.querySelectorAll(sel)];

const fmtDate = new Intl.DateTimeFormat("fr-FR", { day: "numeric", month: "short", year: "numeric" });
const fmtJour = new Intl.DateTimeFormat("fr-FR", { weekday: "long", day: "numeric", month: "long" });
export const formatDate = (iso) => (iso ? fmtDate.format(new Date(`${iso}T00:00:00`)) : "—");
export const formatJour = (d) => fmtJour.format(d);
export const formatPoids = (kg) => `${kg.toLocaleString("fr-FR", { maximumFractionDigits: 1 })} kg`;
export const isoDate = (d) => {
  const z = (n) => String(n).padStart(2, "0");
  return `${d.getFullYear()}-${z(d.getMonth() + 1)}-${z(d.getDate())}`;
};
