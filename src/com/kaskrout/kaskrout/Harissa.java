package com.kaskrout.kaskrout;

import java.util.List;

/** Ingrédient : Harissa (+0.2 DT). */
public class Harissa extends IngredientDecorator {
    public Harissa(Kaskrout k) { super(k); }

    @Override public double getPrix() { return enveloppe.getPrix() + 0.2; }
    @Override public String getDescription() { return enveloppe.getDescription() + " + Harissa"; }
    @Override public List<String> getIngredients() { return avec("Harissa"); }
}
