package com.kaskrout.kaskrout;

import com.kaskrout.produit.Produit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * PATRON DECORATOR — composant commun.
 * Le pain nu ET le pain garni d'ingrédients sont tous des Kaskrout.
 * (C'est aussi une feuille du Composite, puisqu'un Kaskrout est un Produit.)
 */
public interface Kaskrout extends Produit {

    List<String> getIngredients();

    @Override
    default String getNom() { return "Kaskrout"; }

    @Override
    default void collecterSignatures(List<String> signatures) {
        List<String> tries = new ArrayList<>(getIngredients());
        Collections.sort(tries);                       // l'ordre des ingrédients n'a pas d'importance
        signatures.add("Kaskrout:" + String.join(",", tries));
    }
}
