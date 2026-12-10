// Fonctions d'accès aux données (voir docs/contrat-api.md)
import { config } from "../config.js";
import { request } from "./http.js";
import * as mock from "./mock.js";

const reelle = {
  login: (login, motDePasse) => request("POST", "/auth/login", { login, motDePasse }),

  listClients: () => request("GET", "/clients"),
  listPieces: () => request("GET", "/pieces"),

  listCommandes: () => request("GET", "/commandes"),
  getCommande: (id) => request("GET", `/commandes/${id}`),
  createCommande: (data) => request("POST", "/commandes", data),
  updateCommande: (id, data) => request("PUT", `/commandes/${id}`, data),
  deleteCommande: (id) => request("DELETE", `/commandes/${id}`),
};

export const api = config.useMock ? mock : reelle;
