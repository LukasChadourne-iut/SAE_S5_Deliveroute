// Session de l'opérateur
const CLE = "tgv-atelier-session";

export function getSession() {
  try {
    return JSON.parse(sessionStorage.getItem(CLE));
  } catch {
    return null;
  }
}

export function setSession(session) {
  sessionStorage.setItem(CLE, JSON.stringify(session));
}

export function clearSession() {
  sessionStorage.removeItem(CLE);
}

export function getToken() {
  return getSession()?.token ?? null;
}
