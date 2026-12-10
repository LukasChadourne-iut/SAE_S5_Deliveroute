// Règles métier (annexe du cahier des charges)
// Les limites sont ici pour pouvoir les modifier facilement

export const LIMITES = {
  piecesParCommande: 8,
  poidsMaxPieceKg: 50,
  poidsMaxColisKg: 50,
  colisParTournee: 8,
};

// États d'une pièce
export const ETATS_PIECE = {
  A_FAIRE: { libelle: "À faire", ton: "sand" },
  EN_FABRICATION: { libelle: "En cours de fabrication", ton: "blue" },
  FABRIQUEE: { libelle: "Fabriquée", ton: "green" },
  LIVREE: { libelle: "Livrée", ton: "ink" },
  NON_LIVREE: { libelle: "Non livrée", ton: "red" },
};

// États d'une commande
export const ETATS_COMMANDE = {
  EN_PRODUCTION: { libelle: "En production", ton: "blue" },
  PRETE: { libelle: "Prête à être livrée", ton: "green" },
  EN_LIVRAISON: { libelle: "En cours de livraison", ton: "orange" },
  LIVREE: { libelle: "Livrée", ton: "ink" },
  PARTIELLEMENT_LIVREE: { libelle: "Partiellement livrée", ton: "red" },
};

// Livraison prévue par défaut : le jeudi suivant
export function jeudiSuivant(depuis = new Date()) {
  const d = new Date(depuis);
  d.setHours(0, 0, 0, 0);
  const ecart = (4 - d.getDay() + 7) % 7 || 7;
  d.setDate(d.getDate() + ecart);
  return d;
}

// Modifiable tant qu'aucune pièce n'est en fabrication
// TODO : règle à confirmer avec le client
export function commandeModifiable(commande) {
  return commande.exemplaires.every((e) => e.etat === "A_FAIRE");
}

// Vérifie la commande avant l'envoi, renvoie la liste des erreurs
export function validerCommande({ clientId, dateLivraisonPrevue, lignes }, catalogue) {
  const erreurs = [];
  if (!clientId) erreurs.push("Choisissez un client.");
  if (!dateLivraisonPrevue) erreurs.push("Indiquez la date de livraison prévue.");
  const lignesValides = lignes.filter((l) => l.pieceId);
  if (lignesValides.length === 0) erreurs.push("Ajoutez au moins une pièce.");
  if (lignesValides.some((l) => !Number.isInteger(l.quantite) || l.quantite < 1)) {
    erreurs.push("Chaque quantité doit être un entier supérieur ou égal à 1.");
  }
  const ids = lignesValides.map((l) => l.pieceId);
  if (new Set(ids).size !== ids.length) erreurs.push("Une même pièce figure sur plusieurs lignes : regroupez les quantités.");
  const total = totalPieces(lignesValides);
  if (total > LIMITES.piecesParCommande) {
    erreurs.push(`Une commande ne peut pas comporter plus de ${LIMITES.piecesParCommande} pièces (${total} saisies). Scindez-la en plusieurs commandes.`);
  }
  if (lignesValides.some((l) => !catalogue.find((p) => p.id === l.pieceId))) {
    erreurs.push("Une pièce choisie n'existe plus dans le catalogue.");
  }
  return erreurs;
}

export function totalPieces(lignes) {
  return lignes.reduce((s, l) => s + (Number.isInteger(l.quantite) ? l.quantite : 0), 0);
}

export function poidsLignes(lignes, catalogue) {
  return lignes.reduce((s, l) => {
    const p = catalogue.find((x) => x.id === l.pieceId);
    return s + (p ? p.poids * (l.quantite || 0) : 0);
  }, 0);
}
