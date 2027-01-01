package com.kaskrout.produit;

import java.util.List;

/**
 * PATRON COMPOSITE — composant commun.
 * Une boisson, un kaskrout, un menu ou une commande entière se manipulent pareil :
 * getPrix() marche sur un seul article comme sur tout un plateau (calcul récursif).
 */
public interface Produit {
    String getNom();
    double getPrix();
    String getDescription();

    /** Enfants (vide pour une feuille). */
    default List<Produit> getEnfants() { return List.of(); }

    /** Ajoute la « signature » de chaque article feuille (sert à comparer plateau et commande). */
    void collecterSignatures(List<String> signatures);
}
