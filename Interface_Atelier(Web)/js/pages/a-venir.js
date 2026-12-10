// Pages pas encore développées
import { html } from "../ui/dom.js";
import { enTete } from "../ui/layout.js";

const PAGES = {
  fabrication: {
    titre: "Fabrication",
    ticket: "US-07 — Modifier l'état d'une pièce",
    contenu: [
      "Liste des pièces commandées avec leur état : à faire, en cours de fabrication, fabriquée.",
      "Passage d'une pièce à l'état suivant ; la date de fabrication est enregistrée.",
      "Une commande dont toutes les pièces sont fabriquées passe automatiquement à « prête à être livrée ».",
    ],
  },
  preparation: {
    titre: "Préparation des colis",
    ticket: "Ticket à créer (annexe 2.2 « Préparation des commandes »)",
    contenu: [
      "Choix des commandes prêtes à livrer jeudi, en priorisant les pièces en stock depuis le plus longtemps.",
      "Regroupement des pièces d'une même commande en colis, au choix de l'opérateur.",
      "Contrôles : poids d'un colis et nombre de colis sur le camion limités (voir Paramètres).",
      "Les commandes retenues passent à l'état « en cours de livraison ».",
      "L'ordre de chargement et la boucle ne sont pas choisis ici : ils sont calculés depuis l'application mobile.",
    ],
  },
  clients: {
    titre: "Clients",
    ticket: "US-01 à US-03 (à confirmer)",
    contenu: [
      "Ajout, consultation, modification et suppression des clients (une adresse de livraison unique par client).",
      "Modification et suppression impossibles si le client a une commande pas encore livrée.",
    ],
  },
  catalogue: {
    titre: "Catalogue de pièces",
    ticket: "Ticket à créer (annexe 2.2, précision 1)",
    contenu: [
      "Ajout, consultation, modification et suppression des pièces fabricables (poids ≤ 50 kg).",
      "Modification et suppression impossibles si la pièce figure sur une commande pas encore livrée.",
    ],
  },
  bons: {
    titre: "Bons de livraison",
    ticket: "US-08 — Suivre les colis livrés",
    contenu: [
      "Consultation des bons de livraison reçus du chauffeur (un bon par colis).",
      "Suivi des commandes livrées et partiellement livrées (colis refusé ou client absent).",
      "Les bons sont établis et validés sur l'application mobile : l'atelier ne fait que les consulter.",
    ],
  },
  tournees: {
    titre: "Boucles de livraison",
    ticket: "US-09 — Consulter les boucles de livraison et leur kilométrage",
    contenu: [
      "Ordre des arrêts, retour éventuel à l'atelier et kilomètres parcourus par boucle.",
      "Carte OpenStreetMap des points de livraison.",
      "Consultation seulement : la boucle est saisie ou calculée depuis l'application mobile.",
    ],
  },
  parametres: {
    titre: "Paramètres",
    ticket: "Annexe 2.2 (valeurs « facilement modifiables »)",
    contenu: ["Réglage des limites : poids maximum d'un colis, nombre maximum de colis par tournée."],
  },
};

export function aVenir(cle) {
  const p = PAGES[cle];
  return {
    aVenir: true,
    render(racine) {
      racine.innerHTML = String(html`
        ${enTete({ titre: p.titre })}
        <section class="panel todo-panel">
          <span class="status sand"><i></i>À développer</span>
          <h2>${p.ticket}</h2>
          <ul>${p.contenu.map((c) => html`<li>${c}</li>`)}</ul>
        </section>`);
    },
  };
}
