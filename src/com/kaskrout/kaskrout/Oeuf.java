package com.kaskrout.kaskrout;

import java.util.List;

/** Ingrédient : Œuf (+0.5 DT). */
public class Oeuf extends IngredientDecorator {
    public Oeuf(Kaskrout k) { super(k); }

    @Override public double getPrix() { return enveloppe.getPrix() + 0.5; }
    @Override public String getDescription() { return enveloppe.getDescription() + " + Œuf"; }
    @Override public List<String> getIngredients() { return avec("Œuf"); }
}
