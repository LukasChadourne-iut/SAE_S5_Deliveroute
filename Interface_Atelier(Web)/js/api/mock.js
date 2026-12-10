// Fausse API pour tester sans le back (données dans le localStorage)
// Pour réinitialiser : localStorage.removeItem("tgv-atelier-mock-v2")
import { ApiError } from "./http.js";
import { jeudiSuivant, commandeModifiable, validerCommande } from "../rules.js";

const CLE = "tgv-atelier-mock-v2";
const LATENCE_MS = 150;

// Faux id au format MongoDB
function objectId() {
  const hex = (n) => Array.from({ length: n }, () => Math.floor(Math.random() * 16).toString(16)).join("");
  return Math.floor(Date.now() / 1000).toString(16).padStart(8, "0") + hex(16);
}

const iso = (d) => d.toISOString().slice(0, 10);
const ilYa = (jours) => {
  const d = new Date();
  d.setDate(d.getDate() - jours);
  return d;
};

function donneesInitiales() {
  const clients = [
    { id: objectId(), nom: "Atelier Mécaflex", contact: "Julie Meyer", ville: "Schiltigheim" },
    { id: objectId(), nom: "Alsace Industrie", contact: "Marc Klein", ville: "Haguenau" },
    { id: objectId(), nom: "Métal Concept", contact: "Lucie Weber", ville: "Molsheim" },
    { id: objectId(), nom: "Nord Technique", contact: "Paul Muller", ville: "Brumath" },
    { id: objectId(), nom: "Rhenus Métal", contact: "Anne Fischer", ville: "Sélestat" },
  ];
  const pieces = [
    { id: objectId(), reference: "P-101", designation: "Bride de fixation", poids: 12.5 },
    { id: objectId(), reference: "P-102", designation: "Support moteur", poids: 38 },
    { id: objectId(), reference: "P-103", designation: "Plaque d'acier 20 mm", poids: 45 },
    { id: objectId(), reference: "P-104", designation: "Arbre de transmission", poids: 27.8 },
    { id: objectId(), reference: "P-105", designation: "Carter de protection", poids: 19.2 },
    { id: objectId(), reference: "P-106", designation: "Équerre renforcée", poids: 6.4 },
    { id: objectId(), reference: "P-107", designation: "Châssis modulaire", poids: 48 },
    { id: objectId(), reference: "P-108", designation: "Flasque d'accouplement", poids: 9.7 },
  ];

  const c = (n) => clients[n - 1].id;
  const p = (n) => pieces[n - 1].id;
  let numero = 2470;
  const cmd = (clientId, saisieIlYa, lignes, etats, etatLivraison = null) => {
    const exemplaires = [];
    let i = 0;
    for (const l of lignes) {
      for (let q = 0; q < l.quantite; q++) {
        const [etat, fabriqueIlYa] = etats[i++] ?? ["A_FAIRE"];
        exemplaires.push({
          id: objectId(),
          pieceId: l.pieceId,
          etat,
          dateFabrication: fabriqueIlYa === undefined ? null : iso(ilYa(fabriqueIlYa)),
        });
      }
    }
    const saisie = ilYa(saisieIlYa);
    return {
      id: objectId(),
      numero: `CMD-${++numero}`,
      clientId,
      dateSaisie: iso(saisie),
      dateLivraisonPrevue: iso(jeudiSuivant(saisie)),
      lignes,
      exemplaires,
      etatLivraison,
    };
  };

  const commandes = [
    cmd(c(3), 20, [{ pieceId: p(3), quantite: 2 }], [["LIVREE", 16], ["LIVREE", 15]], "LIVREE"),
    cmd(c(5), 18, [{ pieceId: p(1), quantite: 2 }, { pieceId: p(6), quantite: 1 }],
      [["LIVREE", 14], ["NON_LIVREE", 14], ["LIVREE", 13]], "PARTIELLEMENT_LIVREE"),
    cmd(c(1), 9, [{ pieceId: p(2), quantite: 1 }, { pieceId: p(5), quantite: 2 }],
      [["FABRIQUEE", 12], ["FABRIQUEE", 5], ["FABRIQUEE", 3]]),
    cmd(c(2), 6, [{ pieceId: p(4), quantite: 2 }], [["FABRIQUEE", 2], ["FABRIQUEE", 1]]),
    cmd(c(4), 5, [{ pieceId: p(8), quantite: 3 }, { pieceId: p(6), quantite: 2 }],
      [["FABRIQUEE", 2], ["EN_FABRICATION"], ["A_FAIRE"], ["A_FAIRE"], ["A_FAIRE"]]),
    cmd(c(3), 3, [{ pieceId: p(7), quantite: 1 }, { pieceId: p(1), quantite: 1 }], [["EN_FABRICATION"], ["A_FAIRE"]]),
    cmd(c(1), 1, [{ pieceId: p(5), quantite: 1 }, { pieceId: p(2), quantite: 2 }], []),
    cmd(c(5), 0, [{ pieceId: p(6), quantite: 4 }], []),
  ];
  return { clients, pieces, commandes, dernierNumero: numero };
}

function charger() {
  try {
    const d = JSON.parse(localStorage.getItem(CLE));
    if (d) return d;
  } catch {
    // données illisibles : on repart de zéro
  }
  const d = donneesInitiales();
  sauver(d);
  return d;
}

function sauver(d) {
  localStorage.setItem(CLE, JSON.stringify(d));
}

const db = charger();

const repondre = (valeur) =>
  new Promise((ok) => setTimeout(() => ok(structuredClone(valeur)), LATENCE_MS));
const echouer = (message, status) =>
  new Promise((_, ko) => setTimeout(() => ko(new ApiError(message, status)), LATENCE_MS));

// État de la commande selon ses pièces
function etatCommande(c) {
  if (c.etatLivraison) return c.etatLivraison;
  return c.exemplaires.every((e) => e.etat === "FABRIQUEE") ? "PRETE" : "EN_PRODUCTION";
}

// Commande telle que l'API la renverra
function exposer(c) {
  const client = db.clients.find((x) => x.id === c.clientId);
  const poids = c.exemplaires.reduce((s, e) => s + (db.pieces.find((p) => p.id === e.pieceId)?.poids ?? 0), 0);
  return {
    ...c,
    etat: etatCommande(c),
    client: client && { id: client.id, nom: client.nom, ville: client.ville },
    nombrePieces: c.exemplaires.length,
    poidsTotal: Math.round(poids * 10) / 10,
    modifiable: commandeModifiable(c),
    lignes: c.lignes.map((l) => ({ ...l, piece: db.pieces.find((p) => p.id === l.pieceId) })),
    exemplaires: c.exemplaires.map((e) => ({ ...e, piece: db.pieces.find((p) => p.id === e.pieceId) })),
  };
}

function controler(data) {
  const erreurs = validerCommande(data, db.pieces);
  if (!db.clients.some((c) => c.id === data.clientId)) erreurs.push("Client inconnu.");
  return erreurs;
}

function creerExemplaires(lignes) {
  return lignes.flatMap((l) =>
    Array.from({ length: l.quantite }, () => ({
      id: objectId(),
      pieceId: l.pieceId,
      etat: "A_FAIRE",
      dateFabrication: null,
    })),
  );
}

// Connexion

export function login(identifiant, motDePasse) {
  if (identifiant === "operateur" && motDePasse === "atelier") {
    return repondre({
      token: "jeton-de-demonstration",
      utilisateur: { identifiant, prenom: "Marie", nom: "Colin", role: "OPERATEUR" },
    });
  }
  return echouer("Identifiant ou mot de passe incorrect.", 401);
}

// Clients et pièces

export const listClients = () => repondre(db.clients);
export const listPieces = () => repondre(db.pieces);

// Commandes

export const listCommandes = () =>
  repondre(db.commandes.map(exposer).sort((a, b) => b.dateSaisie.localeCompare(a.dateSaisie) || b.numero.localeCompare(a.numero)));

export function getCommande(id) {
  const c = db.commandes.find((x) => x.id === id);
  return c ? repondre(exposer(c)) : echouer("Commande introuvable.", 404);
}

export function createCommande(data) {
  const erreurs = controler(data);
  if (erreurs.length) return echouer(erreurs.join(" "), 400);
  const c = {
    id: objectId(),
    numero: `CMD-${++db.dernierNumero}`,
    clientId: data.clientId,
    dateSaisie: iso(new Date()),
    dateLivraisonPrevue: data.dateLivraisonPrevue,
    lignes: data.lignes,
    exemplaires: creerExemplaires(data.lignes),
    etatLivraison: null,
  };
  db.commandes.push(c);
  sauver(db);
  return repondre(exposer(c));
}

export function updateCommande(id, data) {
  const c = db.commandes.find((x) => x.id === id);
  if (!c) return echouer("Commande introuvable.", 404);
  if (!commandeModifiable(c)) return echouer("La fabrication a commencé : cette commande ne peut plus être modifiée.", 409);
  const erreurs = controler(data);
  if (erreurs.length) return echouer(erreurs.join(" "), 400);
  Object.assign(c, {
    clientId: data.clientId,
    dateLivraisonPrevue: data.dateLivraisonPrevue,
    lignes: data.lignes,
    exemplaires: creerExemplaires(data.lignes),
  });
  sauver(db);
  return repondre(exposer(c));
}

export function deleteCommande(id) {
  const i = db.commandes.findIndex((x) => x.id === id);
  if (i < 0) return echouer("Commande introuvable.", 404);
  if (!commandeModifiable(db.commandes[i])) return echouer("La fabrication a commencé : cette commande ne peut plus être supprimée.", 409);
  db.commandes.splice(i, 1);
  sauver(db);
  return repondre(null);
}

