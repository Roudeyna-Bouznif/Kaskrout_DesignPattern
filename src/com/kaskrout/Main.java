package com.kaskrout;

import com.kaskrout.moteur.Caisse;
import com.kaskrout.produit.Produit;
import com.kaskrout.kaskrout.Kaskrout;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * 🥪 KASKROUT EXPRESS — version console (tour par tour : chaque action prend 3 secondes).
 * Version web : com.kaskrout.web.ServeurWeb
 */
public class Main {
    private static final Scanner IN = new Scanner(System.in);
    private static final int SECONDES_PAR_ACTION = 3;

    public static void main(String[] args) {
        System.out.println("""
                ╔════════════════════════════════════════╗
                ║        🥪  KASKROUT EXPRESS  🥪          ║
                ╚════════════════════════════════════════╝
                Prépare les kaskrouts commandés, sers vite, gagne un max de dinars !
                """);
        Partie partie = new Partie();
        List<String> ingredients = new ArrayList<>(Partie.INGREDIENTS.keySet());
        List<String> boissons = new ArrayList<>(Partie.BOISSONS.keySet());

        while (!partie.estTerminee()) {
            afficher(partie);
            System.out.println("[1-6] Ingrédient : " + numeroter(ingredients, 1));
            System.out.println("[7-9] Boisson    : " + numeroter(boissons, 7));
            System.out.println("[P] Poser le kaskrout sur le plateau   [S] Servir   [J] Jeter   [Q] Quitter");
            System.out.print("> ");
            String choix = IN.hasNextLine() ? IN.nextLine().trim().toUpperCase() : "Q";
            if (choix.equals("Q")) break;
            switch (choix) {
                case "P" -> partie.poserSurPlateau();
                case "S" -> partie.servir();
                case "J" -> partie.jeter();
                default -> {
                    try {
                        int n = Integer.parseInt(choix);
                        if (n >= 1 && n <= 6) partie.ajouterIngredient(ingredients.get(n - 1));
                        else if (n >= 7 && n <= 9) partie.ajouterBoisson(boissons.get(n - 7));
                    } catch (NumberFormatException ignored) {
                        System.out.println("Choix invalide.");
                        continue;
                    }
                }
            }
            for (int i = 0; i < SECONDES_PAR_ACTION; i++) partie.tick();
        }

        Caisse c = Caisse.getInstance();
        System.out.println("\n════════ 🔒 FIN DE LA JOURNÉE ════════");
        System.out.printf("💰 Recette : %.2f DT%n", c.getDinars());
        System.out.println("✅ Clients servis : " + c.getClientsServis() + "   🚪 Partis : " + c.getClientsPartis());
    }

    private static void afficher(Partie p) {
        Caisse c = Caisse.getInstance();
        System.out.printf("%n──── ⏱ %s   💰 %.2f DT   ✅ %d   🚪 %d ────%n",
                c.getChrono(), c.getDinars(), c.getClientsServis(), c.getClientsPartis());
        System.out.printf("%s %s (%s) — patience %.0f/%d s%n", p.getClient().getEtat().getEmoji(),
                p.getClient().getNom(), p.getClient().getEtat().getNom(),
                p.getClient().getPatience(), p.getClient().getPatienceMax());
        System.out.println("🧾 Commande :");
        afficherProduit(p.getClient().getCommande(), "   ");
        Kaskrout k = p.getEnPreparation();
        System.out.println("🔪 En préparation : " + (k == null ? "—" : k.getDescription()
                + String.format(" (%.2f DT)", k.getPrix())));
        System.out.println("🍽️ Plateau : " + (p.getPlateau().estVide() ? "vide" : ""));
        for (Produit e : p.getPlateau().getEnfants()) afficherProduit(e, "   ");
    }

    private static void afficherProduit(Produit p, String indent) {
        for (Produit enfant : p.getEnfants().isEmpty() ? List.of(p) : p.getEnfants()) {
            if (!enfant.getEnfants().isEmpty()) {
                System.out.printf("%s📦 %s (%.2f DT)%n", indent, enfant.getNom(), enfant.getPrix());
                afficherProduit(enfant, indent + "   ");
            } else {
                System.out.printf("%s• %s (%.2f DT)%n", indent, enfant.getDescription(), enfant.getPrix());
            }
        }
    }

    private static String numeroter(List<String> l, int debut) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < l.size(); i++) sb.append('[').append(debut + i).append("] ").append(l.get(i)).append("  ");
        return sb.toString();
    }
}
