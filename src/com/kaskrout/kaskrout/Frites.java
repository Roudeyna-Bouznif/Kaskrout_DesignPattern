package com.kaskrout.kaskrout;

import java.util.List;

/** Ingrédient : Frites (+0.8 DT). */
public class Frites extends IngredientDecorator {
    public Frites(Kaskrout k) { super(k); }

    @Override public double getPrix() { return enveloppe.getPrix() + 0.8; }
    @Override public String getDescription() { return enveloppe.getDescription() + " + Frites"; }
    @Override public List<String> getIngredients() { return avec("Frites"); }
}
