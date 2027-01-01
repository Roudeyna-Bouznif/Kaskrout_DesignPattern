package com.kaskrout.client;

import com.kaskrout.moteur.Caisse;

/** Comportement commun + transitions automatiques selon la patience restante. */
public abstract class EtatClientAbstrait implements EtatClient {

    public static final int PENALITE_ERREUR = 8;   // secondes de patience perdues

    @Override
    public void attendre(Client c) {
        c.retirerPatience(1);
        verifierSeuils(c);
    }

    @Override
    public void mauvaisPlateau(Client c) {
        Caisse.getInstance().log("😤 " + c.getNom() + " : « Ce n'est pas ma commande ! » (−" + PENALITE_ERREUR + " s de patience)");
        c.retirerPatience(PENALITE_ERREUR);
        verifierSeuils(c);
    }

    @Override public boolean estParti() { return false; }

    /** Patience > 60 % : Patient · ≤ 60 % : Pressé · ≤ 25 % : Énervé · 0 : Parti. */
    protected void verifierSeuils(Client c) {
        double r = c.ratioPatience();
        if (r <= 0) {
            c.changerEtat(new ClientParti());
        } else if (r <= 0.25) {
            c.changerEtat(new ClientEnerve());
        } else if (r <= 0.60) {
            c.changerEtat(new ClientPresse());
        }
    }
}
