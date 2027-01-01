package com.kaskrout.client;

/** Client parti : il n'attend plus, ne réagit plus, ne paie plus. */
public class ClientParti implements EtatClient {
    @Override public void attendre(Client c) { }
    @Override public void mauvaisPlateau(Client c) { }
    @Override public double tauxPourboire() { return 0.0; }
    @Override public boolean estParti() { return true; }
    @Override public String getNom() { return "Parti"; }
    @Override public String getEmoji() { return "🚪"; }
}
