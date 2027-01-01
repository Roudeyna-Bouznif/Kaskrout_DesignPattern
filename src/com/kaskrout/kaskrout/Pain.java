package com.kaskrout.kaskrout;

import java.util.List;

/** Composant concret du DECORATOR : le pain nu. */
public class Pain implements Kaskrout {
    @Override public double getPrix() { return 0.5; }
    @Override public String getDescription() { return "Pain"; }
    @Override public List<String> getIngredients() { return List.of(); }
}
