package com.kaskrout.kaskrout;

import java.util.ArrayList;
import java.util.List;

/**
 * PATRON DECORATOR — décorateur abstrait.
 * Il EST un Kaskrout (implements) et A un Kaskrout (enveloppe).
 * Par défaut il délègue tout ; chaque ingrédient ajoute son prix, son nom à la description et à la liste.
 */
public abstract class IngredientDecorator implements Kaskrout {
    protected final Kaskrout enveloppe;

    protected IngredientDecorator(Kaskrout enveloppe) {
        this.enveloppe = enveloppe;
    }

    public Kaskrout getEnveloppe() { return enveloppe; }

    @Override public double getPrix() { return enveloppe.getPrix(); }
    @Override public String getDescription() { return enveloppe.getDescription(); }
    @Override public List<String> getIngredients() { return enveloppe.getIngredients(); }

    /** Petit utilitaire : liste de l'enveloppe + un ingrédient. */
    protected List<String> avec(String ingredient) {
        List<String> liste = new ArrayList<>(enveloppe.getIngredients());
        liste.add(ingredient);
        return liste;
    }
}
