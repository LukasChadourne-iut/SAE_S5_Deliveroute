// Page de connexion
import { api } from "../api/index.js";
import { setSession } from "../auth.js";
import { html } from "../ui/dom.js";
import { config } from "../config.js";

export function render(racine) {
  racine.innerHTML = String(html`
    <main class="login-page">
      <form class="login-card" novalidate>
        <div class="logo">
          <div class="logo-mark"><span></span><span></span><span></span></div>
          <div class="logo-copy"><strong>T.G.V</strong><small>Tournée Générale Véloce</small></div>
        </div>
        <h1>Espace atelier</h1>
        <p class="muted">Connectez-vous pour gérer les commandes et préparer les livraisons.</p>
        <label>Identifiant<input name="identifiant" autocomplete="username" required></label>
        <label>Mot de passe<input name="motDePasse" type="password" autocomplete="current-password" required></label>
        <p class="form-error" role="alert" hidden></p>
        <button class="primary-button block" type="submit">Se connecter</button>
        ${config.useMock ? html`<p class="hint">Démonstration : <code>operateur</code> / <code>atelier</code></p>` : ""}
      </form>
    </main>`);

  const form = racine.querySelector("form");
  const erreur = form.querySelector(".form-error");
  form.addEventListener("submit", async (e) => {
    e.preventDefault();
    const identifiant = form.identifiant.value.trim();
    const motDePasse = form.motDePasse.value;
    if (!identifiant || !motDePasse) {
      erreur.textContent = "Renseignez votre identifiant et votre mot de passe.";
      erreur.hidden = false;
      return;
    }
    const bouton = form.querySelector("button");
    bouton.disabled = true;
    try {
      setSession(await api.login(identifiant, motDePasse));
      location.hash = "#/";
    } catch (err) {
      erreur.textContent = err.message;
      erreur.hidden = false;
    } finally {
      bouton.disabled = false;
    }
  });
}
