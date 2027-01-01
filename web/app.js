// Front Kaskrout Express : affiche l'état renvoyé par le serveur Java et envoie les actions.
// Toute la logique (prix, humeur, comparaison des commandes) est côté Java.
const $ = (id) => document.getElementById(id);

const EMOJI = {
  Harissa: "🌶️", Thon: "🐟", "Œuf": "🥚", Frites: "🍟", Olives: "🫒", Fromage: "🧀",
  Citronnade: "🍋", Boga: "🥤", Eau: "💧",
};
const COULEUR = {
  Harissa: "#d63a2f", Thon: "#d9b3a6", "Œuf": "#fff2b8", Frites: "#f2b84b", Olives: "#59612f", Fromage: "#ffd65a",
};
const TEXTE_CLAIR = { Harissa: true, Olives: true };
const TOUCHES = ["1", "2", "3", "4", "5", "6"];

let etat = null;
let enAttente = false;
let minuteur = null;
let dernierClient = null;
let dernierDinars = 0;

// ---------------- Appels serveur ----------------
async function post(url) {
  const r = await fetch(url, { method: "POST" });
  return r.json();
}

async function action(type, nom = "") {
  if (!etat || etat.termine) return;
  const q = nom ? `type=${type}&nom=${encodeURIComponent(nom)}` : `type=${type}`;
  const avantPartis = etat.partis, avantServis = etat.servis;
  const e = await post(`/api/action?${q}`);
  if (type === "servir" && e.servis === avantServis) secouer();
  if (e.partis > avantPartis && type === "servir") secouer();
  afficher(e);
}

async function tick() {
  if (enAttente || !etat || etat.termine) return;
  enAttente = true;
  try { afficher(await post("/api/tick")); } finally { enAttente = false; }
}

async function ouvrirStand() {
  $("journal").innerHTML = "";
  $("fin").hidden = true;
  dernierClient = null;
  dernierDinars = 0;
  const e = await post("/api/nouvelle");
  $("accueil").classList.remove("actif");
  $("jeu").classList.add("actif");
  afficher(e);
  clearInterval(minuteur);
  minuteur = setInterval(tick, 1000);
}

// ---------------- Affichage ----------------
function afficher(e) {
  if (!e.enCours) return;
  etat = e;

  // Caisse (Singleton)
  $("chrono").textContent = e.chrono;
  $("barre-temps").style.width = (100 * e.tempsRestant / e.duree) + "%";
  document.querySelector(".chrono").classList.toggle("urgent", e.tempsRestant <= 20);
  $("dinars").textContent = e.dinars.toFixed(2);
  $("servis").textContent = e.servis;
  $("partis").textContent = e.partis;
  if (e.dinars > dernierDinars + 0.001) gainFlottant(e.dinars - dernierDinars);
  dernierDinars = e.dinars;

  // Client (State)
  const c = e.client;
  const panneau = document.querySelector(".panneau-client");
  panneau.dataset.etat = c.etatCle;
  $("visage").textContent = c.emoji;
  $("nom-client").textContent = c.nom;
  $("humeur").textContent = c.etat;
  $("pourboire").textContent = `+${c.pourboire}\u00a0%`;
  const ratio = c.patience / c.patienceMax;
  $("val-patience").textContent = `${Math.ceil(c.patience)} s`;
  const bp = $("barre-patience");
  bp.style.width = (100 * ratio) + "%";
  bp.style.background = ratio > 0.6 ? "var(--vert)" : ratio > 0.25 ? "var(--jaune)" : "var(--harissa)";
  const cleClient = c.nom + "|" + JSON.stringify(c.commande);
  if (cleClient !== dernierClient) {
    const bloc = $("client");
    bloc.classList.remove("entree"); void bloc.offsetWidth; bloc.classList.add("entree");
    dernierClient = cleClient;
  }

  // Commande (Composite) — on coche ce qui est déjà sur le plateau
  const dispo = signatures(e.plateau);
  $("ticket").innerHTML = rendreCommande(c.commande, dispo);
  $("total-commande").textContent = c.commande.prix.toFixed(2) + " DT";

  // Préparation (Decorator)
  rendreSandwich(e.enPreparation);
  rendreIngredients(e);

  // Plateau (Composite)
  const art = $("plateau");
  if (e.plateau.enfants.length === 0) {
    art.innerHTML = `<p class="vide">Plateau vide</p>`;
  } else {
    art.innerHTML = e.plateau.enfants.map((p) =>
      `<div class="article"><span>${p.type === "kaskrout" ? "🥪 " + (p.ingredients.map((i) => EMOJI[i]).join("") || "pain nu") : EMOJI[p.nom] + " " + p.nom}</span><b>${p.prix.toFixed(2)}</b></div>`
    ).join("");
  }
  $("total-plateau").textContent = e.plateau.prix.toFixed(2) + " DT";
  $("boissons").innerHTML = e.boissons.map((b) =>
    `<button class="ingr" data-boisson="${b.nom}"><span class="emoji">${EMOJI[b.nom]}</span><b>${b.nom}</b><small>${b.prix.toFixed(2)} DT</small></button>`
  ).join("");
  document.querySelectorAll("[data-boisson]").forEach((b) => (b.onclick = () => action("boisson", b.dataset.boisson)));

  // Journal
  const j = $("journal");
  j.querySelectorAll(".neuf").forEach((li) => li.classList.remove("neuf"));
  e.logs.forEach((l) => {
    const m = l.match(/^\[(.*?)\]\s*(.*)$/);
    const li = document.createElement("li");
    li.className = "neuf";
    li.innerHTML = m ? `<small>${esc(m[1])}</small>${esc(m[2])}` : esc(l);
    j.prepend(li);
  });

  document.querySelectorAll("#jeu button").forEach((b) => (b.disabled = e.termine));
  if (e.termine) finDeJournee(e);
}

function rendreCommande(p, dispo) {
  if (p.type === "kaskrout") {
    const fait = prendre(dispo, sigKaskrout(p));
    const puces = p.ingredients.length
      ? p.ingredients.map((i) => `<span class="puce">${EMOJI[i]} ${i}</span>`).join("")
      : `<span class="puce">pain nu</span>`;
    return `<div class="ligne-cmd${fait ? " fait" : ""}"><div class="quoi">🥪 Kaskrout<div class="puces">${puces}</div></div><span>${p.prix.toFixed(2)}</span></div>`;
  }
  if (p.type === "boisson") {
    const fait = prendre(dispo, "Boisson:" + p.nom);
    return `<div class="ligne-cmd${fait ? " fait" : ""}"><div class="quoi">${EMOJI[p.nom]} ${p.nom}</div><span>${p.prix.toFixed(2)}</span></div>`;
  }
  const enfants = p.enfants.map((x) => rendreCommande(x, dispo)).join("");
  if (p.type === "menu") {
    return `<div class="menu-cmd"><div class="titre-menu"><span>📦 ${p.nom} (−10 %)</span><span>${p.prix.toFixed(2)}</span></div>${enfants}</div>`;
  }
  return enfants;
}

function rendreSandwich(k) {
  const s = $("sandwich");
  if (!k) {
    s.innerHTML = `<p class="vide">🥖 Pas de pain sur la planche</p>`;
    $("desc-prep").textContent = "Clique sur un ingrédient pour commencer";
    $("prix-prep").textContent = "";
    $("code-prep").textContent = "// le code Java apparaît ici";
    return;
  }
  // Le pain du bas, les ingrédients dans l'ordre d'ajout, le pain du haut
  const couches = [...k.ingredients].reverse().map((i) =>
    `<div class="couche" style="background:${COULEUR[i]};color:${TEXTE_CLAIR[i] ? "#fff" : "var(--encre)"}">${EMOJI[i]} ${i}</div>`
  ).join("");
  s.innerHTML = `<div class="couche pain-haut"></div>${couches}<div class="couche pain-bas"></div>`;
  $("desc-prep").textContent = k.description;
  $("prix-prep").textContent = k.prix.toFixed(2) + " DT";
  $("code-prep").textContent = "Kaskrout k = " + k.code + ";";
}

function rendreIngredients(e) {
  // Surligne les ingrédients demandés dans la commande
  const demandes = new Set();
  (function parcourir(p) {
    if (p.type === "kaskrout") p.ingredients.forEach((i) => demandes.add(i));
    (p.enfants || []).forEach(parcourir);
  })(e.client.commande);
  $("ingredients").innerHTML = e.ingredients.map((g, idx) =>
    `<button class="ingr${demandes.has(g.nom) ? " demande" : ""}" data-ingr="${g.nom}">
       <span class="emoji">${EMOJI[g.nom]}</span><b>${g.nom} <kbd>${TOUCHES[idx]}</kbd></b><small>+${g.prix.toFixed(2)} DT</small>
     </button>`
  ).join("");
  document.querySelectorAll("[data-ingr]").forEach((b) => (b.onclick = () => action("ingredient", b.dataset.ingr)));
}

// Signatures identiques à celles du Java (Kaskrout:ingrédients triés / Boisson:nom)
function sigKaskrout(p) { return "Kaskrout:" + [...p.ingredients].sort().join(","); }
function signatures(p) {
  const out = [];
  (function parcourir(x) {
    if (x.type === "kaskrout") out.push(sigKaskrout(x));
    else if (x.type === "boisson") out.push("Boisson:" + x.nom);
    else (x.enfants || []).forEach(parcourir);
  })(p);
  return out;
}
function prendre(liste, sig) {
  const i = liste.indexOf(sig);
  if (i >= 0) { liste.splice(i, 1); return true; }
  return false;
}

function gainFlottant(montant) {
  const g = $("gain-flottant");
  g.textContent = `+${montant.toFixed(2)} DT`;
  g.classList.remove("montre"); void g.offsetWidth; g.classList.add("montre");
}

function secouer() {
  const p = document.querySelector(".panneau-client");
  p.classList.remove("secoue"); void p.offsetWidth; p.classList.add("secoue");
}

function finDeJournee(e) {
  clearInterval(minuteur);
  const record = lireRecord();
  const nouveau = e.dinars > record;
  if (nouveau) ecrireRecord(e.dinars);
  $("recette").textContent = e.dinars.toFixed(2);
  $("titre-fin").textContent =
    e.dinars >= 25 ? "🏆 Roi du kaskrout !" : e.dinars >= 12 ? "👍 Belle journée au stand !" : "😅 Il faut aller plus vite demain…";
  $("fin-servis").textContent = e.servis;
  $("fin-partis").textContent = e.partis;
  $("fin-pourboire").textContent = e.meilleurPourboire.toFixed(2) + " DT";
  $("record-fin").textContent = nouveau ? "🎉 Nouveau record !" : `Record : ${record.toFixed(2)} DT`;
  setTimeout(() => ($("fin").hidden = false), 500);
}

// Record local (simple confort, facultatif)
function lireRecord() { try { return parseFloat(localStorage.getItem("kaskrout-record")) || 0; } catch { return 0; } }
function ecrireRecord(v) { try { localStorage.setItem("kaskrout-record", String(v)); } catch { /* ignoré */ } }
function afficherRecordAccueil() {
  const r = lireRecord();
  $("record-accueil").textContent = r > 0 ? `🏅 Ton record : ${r.toFixed(2)} DT` : "";
}

function esc(s) {
  return String(s).replace(/[&<>"]/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;" }[c]));
}

// ---------------- Événements ----------------
$("btn-ouvrir").onclick = ouvrirStand;
$("btn-rejouer").onclick = ouvrirStand;
$("btn-pain").onclick = () => action("pain");
$("btn-poser").onclick = () => action("poser");
$("btn-servir").onclick = () => action("servir");
$("btn-jeter").onclick = () => action("jeter");

document.addEventListener("keydown", (ev) => {
  if (!etat || etat.termine || !$("jeu").classList.contains("actif")) return;
  const i = TOUCHES.indexOf(ev.key);
  if (i >= 0 && etat.ingredients[i]) action("ingredient", etat.ingredients[i].nom);
  else if (ev.key.toLowerCase() === "n") action("pain");
  else if (ev.key.toLowerCase() === "p") action("poser");
  else if (ev.key === " ") { ev.preventDefault(); action("servir"); }
});

afficherRecordAccueil();
