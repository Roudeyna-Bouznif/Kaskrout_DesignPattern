package com.kaskrout.kaskrout;

import java.util.List;

/** Ingrédient : Fromage (+0.7 DT). */
public class Fromage extends IngredientDecorator {
    public Fromage(Kaskrout k) { super(k); }

    @Override public double getPrix() { return enveloppe.getPrix() + 0.7; }
    @Override public String getDescription() { return enveloppe.getDescription() + " + Fromage"; }
    @Override public List<String> getIngredients() { return avec("Fromage"); }
}
