package com.kaskrout.web;

import com.kaskrout.Partie;
import com.kaskrout.client.Client;
import com.kaskrout.kaskrout.IngredientDecorator;
import com.kaskrout.kaskrout.Kaskrout;
import com.kaskrout.moteur.Caisse;
import com.kaskrout.produit.Boisson;
import com.kaskrout.produit.Menu;
import com.kaskrout.produit.Produit;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.awt.Desktop;
import java.io.IOException;
import java.io.OutputStream;
import java.net.BindException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Version WEB : petit serveur HTTP intégré au JDK (aucune dépendance).
 *   GET  /                              → la page (dossier web/), sur http://localhost:8765
 *   POST /api/nouvelle                  → ouvre le stand (nouvelle partie)
 *   GET  /api/etat                      → état courant en JSON
 *   POST /api/tick                      → une seconde passe (appelé chaque seconde par la page)
 *   POST /api/action?type=pain | ingredient&nom=Thon | poser | boisson&nom=Boga | jeter | servir
 * Toute la logique reste dans les classes des patrons : ce serveur ne fait que traduire en JSON.
 */
public class ServeurWeb {

    private static final int PORT_PREFERE = 8765;     // 8080 est souvent déjà pris (Oracle, Tomcat…)
    private static final Path DOSSIER_WEB = Path.of("web");

    private static Partie partie;
    private static int dernierLog = 0;

    public static void main(String[] args) throws IOException {
        HttpServer serveur = demarrerSurPortLibre();
        serveur.createContext("/api/nouvelle", ex -> {
            partie = new Partie();
            dernierLog = 0;
            repondreJson(ex, etatJson());
        });
        serveur.createContext("/api/etat", ex -> repondreJson(ex, etatJson()));
        serveur.createContext("/api/tick", ex -> {
            if (partie != null) partie.tick();
            repondreJson(ex, etatJson());
        });
        serveur.createContext("/api/action", ServeurWeb::action);
        serveur.createContext("/", ServeurWeb::fichierStatique);
        serveur.start();

        String url = "http://localhost:" + serveur.getAddress().getPort();
        System.out.println("🥪 Kaskrout Express (web) démarré sur " + url);
        System.out.println("   Laisse cette fenêtre ouverte pendant que tu joues. Ctrl+C pour arrêter.");
        try {
            if (Desktop.isDesktopSupported()) Desktop.getDesktop().browse(URI.create(url));
        } catch (Exception ignored) { /* ouvrir le navigateur à la main */ }
    }

    /** Essaie 8765, 8766… jusqu'à trouver un port libre. */
    private static HttpServer demarrerSurPortLibre() throws IOException {
        for (int port = PORT_PREFERE; port < PORT_PREFERE + 20; port++) {
            try {
                return HttpServer.create(new InetSocketAddress("localhost", port), 0);
            } catch (BindException occupe) {
                System.out.println("Port " + port + " déjà utilisé, j'essaie le suivant…");
            }
        }
        throw new IOException("Aucun port libre entre " + PORT_PREFERE + " et " + (PORT_PREFERE + 19));
    }

    // ===================== API =====================
    private static void action(HttpExchange ex) throws IOException {
        if (partie != null && !partie.estTerminee()) {
            String nom = param(ex, "nom");
            switch (param(ex, "type")) {
                case "pain" -> partie.nouveauPain();
                case "ingredient" -> partie.ajouterIngredient(nom);
                case "poser" -> partie.poserSurPlateau();
                case "boisson" -> partie.ajouterBoisson(nom);
                case "jeter" -> partie.jeter();
                case "servir" -> partie.servir();
                default -> { }
            }
        }
        repondreJson(ex, etatJson());
    }

    private static synchronized String etatJson() {
        Json j = new Json().ouvrir();
        j.champ("enCours", partie != null);
        if (partie == null) return j.fermer().toString();

        Caisse c = Caisse.getInstance();
        j.champ("termine", partie.estTerminee())
         .champ("tempsRestant", c.getTempsRestant())
         .champ("duree", Caisse.DUREE_JOURNEE)
         .champ("chrono", c.getChrono())
         .champ("dinars", c.getDinars())
         .champ("servis", c.getClientsServis())
         .champ("partis", c.getClientsPartis())
         .champ("meilleurPourboire", c.getMeilleurPourboire());

        // Client (State) + sa commande (Composite)
        Client cl = partie.getClient();
        j.cle("client").ouvrir()
         .champ("nom", cl.getNom())
         .champ("etat", cl.getEtat().getNom())
         .champ("etatCle", cl.getEtat().getClass().getSimpleName())
         .champ("emoji", cl.getEtat().getEmoji())
         .champ("patience", cl.getPatience())
         .champ("patienceMax", cl.getPatienceMax())
         .champ("pourboire", (int) Math.round(cl.getEtat().tauxPourboire() * 100))
         .cle("commande").brut(produitJson(cl.getCommande()))
         .fermer();

        // Kaskrout en préparation (Decorator)
        Kaskrout k = partie.getEnPreparation();
        j.cle("enPreparation");
        if (k == null) {
            j.brut("null");
        } else {
            j.ouvrir().champ("prix", k.getPrix()).champ("description", k.getDescription())
             .champ("code", codeDecorateur(k)).cle("ingredients").liste(k.getIngredients()).fermer();
        }

        // Plateau du joueur (Composite)
        j.cle("plateau").brut(produitJson(partie.getPlateau()));

        // Catalogues
        j.cle("ingredients").debutTableau();
        for (Map.Entry<String, Double> e : Partie.PRIX_INGREDIENTS.entrySet()) {
            j.element().ouvrir().champ("nom", e.getKey()).champ("prix", e.getValue()).fermer();
        }
        j.finTableau();
        j.cle("boissons").debutTableau();
        for (Map.Entry<String, Double> e : Partie.BOISSONS.entrySet()) {
            j.element().ouvrir().champ("nom", e.getKey()).champ("prix", e.getValue()).fermer();
        }
        j.finTableau();

        // Nouveaux messages du journal
        List<String> journal = c.getJournal();
        j.cle("logs").liste(journal.subList(Math.min(dernierLog, journal.size()), journal.size()));
        dernierLog = journal.size();

        return j.fermer().toString();
    }

    /** Sérialise récursivement un produit du Composite. */
    private static String produitJson(Produit p) {
        Json j = new Json().ouvrir()
                .champ("nom", p.getNom())
                .champ("prix", p.getPrix());
        if (p instanceof Kaskrout k) {
            j.champ("type", "kaskrout").cle("ingredients").liste(k.getIngredients());
        } else if (p instanceof Boisson) {
            j.champ("type", "boisson");
        } else {
            j.champ("type", p instanceof Menu ? "menu" : "plateau");
            j.cle("enfants").debutTableau();
            for (Produit e : p.getEnfants()) j.element().brut(produitJson(e));
            j.finTableau();
        }
        return j.fermer().toString();
    }

    /** Reconstitue la chaîne de décorateurs en code Java : new Olives(new Thon(new Pain())). */
    private static String codeDecorateur(Kaskrout k) {
        List<String> couches = new ArrayList<>();
        Kaskrout courant = k;
        while (courant instanceof IngredientDecorator d) {
            couches.add(d.getClass().getSimpleName());
            courant = d.getEnveloppe();
        }
        StringBuilder sb = new StringBuilder();
        for (String c : couches) sb.append("new ").append(c).append('(');
        sb.append("new ").append(courant.getClass().getSimpleName()).append("()");
        sb.append(")".repeat(couches.size()));
        return sb.toString();
    }

    // ===================== HTTP =====================
    private static void fichierStatique(HttpExchange ex) throws IOException {
        String chemin = ex.getRequestURI().getPath();
        if (chemin.equals("/")) chemin = "/index.html";
        Path fichier = DOSSIER_WEB.resolve(chemin.substring(1)).normalize();
        if (!fichier.startsWith(DOSSIER_WEB) || !Files.isRegularFile(fichier)) {
            envoyer(ex, 404, "text/plain; charset=utf-8",
                    ("404 — introuvable. Lance le serveur depuis le dossier du projet (celui qui contient web/).")
                            .getBytes(StandardCharsets.UTF_8));
            return;
        }
        String type = chemin.endsWith(".css") ? "text/css" : chemin.endsWith(".js") ? "application/javascript" : "text/html";
        envoyer(ex, 200, type + "; charset=utf-8", Files.readAllBytes(fichier));
    }

    private static void repondreJson(HttpExchange ex, String json) throws IOException {
        envoyer(ex, 200, "application/json; charset=utf-8", json.getBytes(StandardCharsets.UTF_8));
    }

    private static void envoyer(HttpExchange ex, int code, String type, byte[] corps) throws IOException {
        ex.getResponseHeaders().set("Content-Type", type);
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(code, corps.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(corps);
        }
    }

    private static String param(HttpExchange ex, String cle) {
        String q = ex.getRequestURI().getRawQuery();
        if (q == null) return "";
        for (String paire : q.split("&")) {
            String[] kv = paire.split("=", 2);
            if (kv[0].equals(cle)) return kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
        }
        return "";
    }

    /** Mini-constructeur de JSON (pour rester sans dépendance). */
    private static final class Json {
        private final StringBuilder sb = new StringBuilder();
        private boolean premier = true;

        Json ouvrir() { sb.append('{'); premier = true; return this; }
        Json fermer() { sb.append('}'); premier = false; return this; }
        Json debutTableau() { sb.append('['); premier = true; return this; }
        Json finTableau() { sb.append(']'); premier = false; return this; }
        Json element() { if (!premier) sb.append(','); premier = false; return this; }
        Json cle(String c) { element(); sb.append(texte(c)).append(':'); premier = true; return this; }
        Json brut(String json) { sb.append(json); premier = false; return this; }
        Json champ(String c, String v) { return cle(c).brut(texte(v)); }
        Json champ(String c, boolean v) { return cle(c).brut(String.valueOf(v)); }
        Json champ(String c, int v) { return cle(c).brut(String.valueOf(v)); }
        Json champ(String c, double v) { return cle(c).brut(String.format(Locale.US, "%.2f", v)); }
        Json liste(List<String> valeurs) {
            debutTableau();
            for (String v : valeurs) element().brut(texte(v));
            return finTableau();
        }
        static String texte(String s) {
            StringBuilder t = new StringBuilder("\"");
            for (char ch : s.toCharArray()) {
                switch (ch) {
                    case '"' -> t.append("\\\"");
                    case '\\' -> t.append("\\\\");
                    case '\n' -> t.append("\\n");
                    default -> t.append(ch);
                }
            }
            return t.append('"').toString();
        }
        @Override public String toString() { return sb.toString(); }
    }
}
