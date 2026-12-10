// Appels à l'API
import { config } from "../config.js";
import { getToken, clearSession } from "../auth.js";

export class ApiError extends Error {
  constructor(message, status = 0) {
    super(message);
    this.status = status;
  }
}

export async function request(method, path, body) {
  const headers = { Accept: "application/json" };
  if (body !== undefined) headers["Content-Type"] = "application/json";
  const token = getToken();
  if (token) headers.Authorization = `Bearer ${token}`;

  let res;
  try {
    res = await fetch(config.apiBaseUrl + path, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
    });
  } catch {
    throw new ApiError("Serveur injoignable : vérifiez la connexion réseau ou que l'API est démarrée.");
  }

  if (res.status === 401 && path !== "/auth/login") {
    clearSession();
    location.hash = "#/connexion";
    throw new ApiError("Votre session a expiré, reconnectez-vous.", 401);
  }
  if (!res.ok) {
    let message = "";
    try {
      message = (await res.json()).message;
    } catch {
      // pas de message dans la réponse
    }
    throw new ApiError(message || `Erreur du serveur (${res.status}).`, res.status);
  }
  return res.status === 204 ? null : res.json();
}
