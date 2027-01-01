package com.kaskrout.produit;

/** Un composite spécial : kaskrout + boisson, avec 10 % de réduction. */
public class Menu extends Plateau {
    public static final double REDUCTION = 0.10;

    public Menu() { super("Menu Étudiant"); }

    @Override
    public double getPrix() {
        return super.getPrix() * (1 - REDUCTION);
    }
}
