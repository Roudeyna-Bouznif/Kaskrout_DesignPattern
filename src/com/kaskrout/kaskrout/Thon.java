package com.kaskrout.kaskrout;

import java.util.List;

/** Ingrédient : Thon (+1.5 DT). */
public class Thon extends IngredientDecorator {
    public Thon(Kaskrout k) { super(k); }

    @Override public double getPrix() { return enveloppe.getPrix() + 1.5; }
    @Override public String getDescription() { return enveloppe.getDescription() + " + Thon"; }
    @Override public List<String> getIngredients() { return avec("Thon"); }
}
