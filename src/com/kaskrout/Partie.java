package com.kaskrout;

import com.kaskrout.client.Client;
import com.kaskrout.kaskrout.Frites;
import com.kaskrout.kaskrout.Fromage;
import com.kaskrout.kaskrout.Harissa;
import com.kaskrout.kaskrout.Kaskrout;
import com.kaskrout.kaskrout.Oeuf;
import com.kaskrout.kaskrout.Olives;
import com.kaskrout.kaskrout.Pain;
import com.kaskrout.kaskrout.Thon;
import com.kaskrout.moteur.Caisse;
import com.kaskrout.produit.Boisson;
import com.kaskrout.produit.Menu;
import com.kaskrout.produit.Plateau;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.UnaryOperator;

/**
 * Orchestration d'une journée au stand (partagée par la version console et la version web).
 * Le comportement est dans les patrons ; ici on ne fait qu'enchaîner les actions.
 */
public class Partie {

    /** Catalogue des ingrédients : clé → « comment envelopper le kaskrout » (Decorator). */
    public static final Map<String, UnaryOperator<Kaskrout>> INGREDIENTS = new LinkedHashMap<>();
    public static final Map<String, Double> PRIX_INGREDIENTS = new LinkedHashMap<>();
    public static final Map<String, Double> BOISSONS = new LinkedHashMap<>();
    static {
        INGREDIENTS.put("Harissa", Harissa::new);  PRIX_INGREDIENTS.put("Harissa", 0.2);
        INGREDIENTS.put("Thon", Thon::new);        PRIX_INGREDIENTS.put("Thon", 1.5);
        INGREDIENTS.put("Œuf", Oeuf::new);         PRIX_INGREDIENTS.put("Œuf", 0.5);
        INGREDIENTS.put("Frites", Frites::new);    PRIX_INGREDIENTS.put("Frites", 0.8);
        INGREDIENTS.put("Olives", Olives::new);    PRIX_INGREDIENTS.put("Olives", 0.3);
        INGREDIENTS.put("Fromage", Fromage::new);  PRIX_INGREDIENTS.put("Fromage", 0.7);
        BOISSONS.put("Citronnade", 1.5);
        BOISSONS.put("Boga", 1.2);
        BOISSONS.put("Eau", 0.5);
    }
    private static final String[] PRENOMS = {"Amine", "Salma", "Yassine", "Ines", "Hamza", "Rania",
            "Oussema", "Mariem", "Skander", "Eya", "Fedi", "Nour", "Ghassen", "Chaima"};

    private final Caisse caisse = Caisse.getInstance();        // Singleton
    private final Random hasard = caisse.getHasard();
    private final Plateau plateau = new Plateau("Plateau");    // Composite (préparé par le joueur)
    private Kaskrout enPreparation;                             // Decorator (en cours de garniture)
    private Client client;                                      // State
    private int numeroClient = 0;

    public Partie() {
        caisse.reinitialiser();
        caisse.log("🥖 Le stand ouvre ! Tu as " + Caisse.DUREE_JOURNEE / 60 + " min "
                + Caisse.DUREE_JOURNEE % 60 + " s pour gagner un max de dinars.");
        nouveauClient();
    }

    // ================= Temps =================
    /** Une seconde passe. */
    public synchronized void tick() {
        if (estTerminee()) return;
        caisse.tick(1);
        client.attendre();
        if (client.estParti()) {
            caisse.log("🚪 " + client.getNom() + " est parti sans payer…");
            caisse.clientParti();
            nouveauClient();
        }
        if (estTerminee()) {
            caisse.log("🔒 Fin de la journée ! Le stand ferme.");
        }
    }

    // ================= Actions du joueur =================
    public synchronized void nouveauPain() {
        if (estTerminee()) return;
        enPreparation = new Pain();
    }

    public synchronized void ajouterIngredient(String nom) {
        if (estTerminee()) return;
        UnaryOperator<Kaskrout> garnir = INGREDIENTS.get(nom);
        if (garnir == null) return;
        if (enPreparation == null) enPreparation = new Pain();
        enPreparation = garnir.apply(enPreparation);            // on ENVELOPPE le kaskrout existant
    }

    public synchronized void poserSurPlateau() {
        if (estTerminee() || enPreparation == null) return;
        plateau.ajouter(enPreparation);
        enPreparation = null;
    }

    public synchronized void ajouterBoisson(String nom) {
        if (estTerminee() || !BOISSONS.containsKey(nom)) return;
        plateau.ajouter(new Boisson(nom, BOISSONS.get(nom)));
    }

    public synchronized void jeter() {
        if (estTerminee()) return;
        enPreparation = null;
        plateau.vider();
        caisse.log("🗑️ Tu jettes tout et tu recommences.");
    }

    public synchronized void servir() {
        if (estTerminee()) return;
        if (plateau.estVide()) {
            caisse.log("⚠️ Le plateau est vide !");
            return;
        }
        boolean ok = client.recevoir(plateau);
        plateau.vider();
        if (ok) {
            nouveauClient();
        } else if (client.estParti()) {
            caisse.clientParti();
            nouveauClient();
        }
    }

    public boolean estTerminee() { return caisse.estFermee(); }

    // ================= Génération des clients et commandes =================
    private void nouveauClient() {
        numeroClient++;
        Plateau commande = genererCommande();
        int nbArticles = commande.signatures().size();
        int patience = 20 + 9 * nbArticles;
        String nom = PRENOMS[hasard.nextInt(PRENOMS.length)];
        client = new Client(nom, commande, patience);
        caisse.log("🙋 " + nom + " arrive (client n°" + numeroClient + ").");
    }

    private Plateau genererCommande() {
        Plateau commande = new Plateau("Commande");
        int nbKaskrouts = hasard.nextInt(100) < 30 ? 2 : 1;
        if (hasard.nextInt(100) < 40) {                          // un menu = un composite dans le composite
            Menu menu = new Menu();
            menu.ajouter(kaskroutAleatoire());
            menu.ajouter(boissonAleatoire());
            commande.ajouter(menu);
            nbKaskrouts--;
        }
        for (int i = 0; i < nbKaskrouts; i++) {
            commande.ajouter(kaskroutAleatoire());
        }
        if (commande.getEnfants().stream().noneMatch(p -> p instanceof Menu) && hasard.nextInt(100) < 35) {
            commande.ajouter(boissonAleatoire());
        }
        return commande;
    }

    private Kaskrout kaskroutAleatoire() {
        Kaskrout k = new Pain();
        if (hasard.nextInt(100) < 70) k = new Harissa(k);       // le classique !
        List<String> autres = new ArrayList<>(INGREDIENTS.keySet());
        autres.remove("Harissa");
        Collections.shuffle(autres, hasard);
        int nb = 1 + hasard.nextInt(3);                          // 1 à 3 garnitures
        for (int i = 0; i < nb; i++) {
            k = INGREDIENTS.get(autres.get(i)).apply(k);
        }
        return k;
    }

    private Boisson boissonAleatoire() {
        List<String> noms = new ArrayList<>(BOISSONS.keySet());
        String nom = noms.get(hasard.nextInt(noms.size()));
        return new Boisson(nom, BOISSONS.get(nom));
    }

    // ================= Accès =================
    public Client getClient() { return client; }
    public Plateau getPlateau() { return plateau; }
    public Kaskrout getEnPreparation() { return enPreparation; }
}
