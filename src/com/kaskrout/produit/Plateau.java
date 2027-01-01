package com.kaskrout.produit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * COMPOSITE : contient des produits (kaskrouts, boissons… ou d'autres plateaux/menus).
 * Sert à la fois pour la COMMANDE du client et pour le PLATEAU préparé par le joueur.
 */
public class Plateau implements Produit {
    private final String nom;
    private final List<Produit> enfants = new ArrayList<>();

    public Plateau(String nom) { this.nom = nom; }

    public void ajouter(Produit p) { enfants.add(p); }
    public void vider() { enfants.clear(); }
    public boolean estVide() { return enfants.isEmpty(); }

    @Override public String getNom() { return nom; }
    @Override public List<Produit> getEnfants() { return Collections.unmodifiableList(enfants); }

    /** Prix = somme récursive des enfants. */
    @Override
    public double getPrix() {
        double total = 0;
        for (Produit p : enfants) {
            total += p.getPrix();
        }
        return total;
    }

    @Override
    public String getDescription() {
        List<String> parties = new ArrayList<>();
        for (Produit p : enfants) parties.add(p.getDescription());
        return nom + " [" + String.join(" | ", parties) + "]";
    }

    @Override
    public void collecterSignatures(List<String> signatures) {
        for (Produit p : enfants) {
            p.collecterSignatures(signatures);
        }
    }

    /** Liste triée des articles feuilles : deux plateaux identiques ont la même. */
    public List<String> signatures() {
        List<String> s = new ArrayList<>();
        collecterSignatures(s);
        Collections.sort(s);
        return s;
    }
}
