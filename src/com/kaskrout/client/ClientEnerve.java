package com.kaskrout.client;

import com.kaskrout.moteur.Caisse;

/** Client énervé : aucun pourboire, et à la moindre erreur il s'en va. */
public class ClientEnerve extends EtatClientAbstrait {

    @Override
    public void mauvaisPlateau(Client c) {
        Caisse.getInstance().log("🤬 " + c.getNom() + " jette le plateau et s'en va !");
        c.changerEtat(new ClientParti());
    }

    @Override public double tauxPourboire() { return 0.0; }
    @Override public String getNom() { return "Énervé"; }
    @Override public String getEmoji() { return "😡"; }
}
