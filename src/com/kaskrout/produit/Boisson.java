package com.kaskrout.produit;

import java.util.List;

/** FEUILLE du Composite. */
public class Boisson implements Produit {
    private final String nom;
    private final double prix;

    public Boisson(String nom, double prix) {
        this.nom = nom;
        this.prix = prix;
    }

    @Override public String getNom() { return nom; }
    @Override public double getPrix() { return prix; }
    @Override public String getDescription() { return nom; }
    @Override public void collecterSignatures(List<String> signatures) { signatures.add("Boisson:" + nom); }
}
