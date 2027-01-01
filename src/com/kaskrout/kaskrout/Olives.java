package com.kaskrout.kaskrout;

import java.util.List;

/** Ingrédient : Olives (+0.3 DT). */
public class Olives extends IngredientDecorator {
    public Olives(Kaskrout k) { super(k); }

    @Override public double getPrix() { return enveloppe.getPrix() + 0.3; }
    @Override public String getDescription() { return enveloppe.getDescription() + " + Olives"; }
    @Override public List<String> getIngredients() { return avec("Olives"); }
}
