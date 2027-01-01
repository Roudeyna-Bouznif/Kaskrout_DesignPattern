package com.kaskrout.client;

/** Client qui regarde sa montre : +10 % de pourboire. */
public class ClientPresse extends EtatClientAbstrait {
    @Override public double tauxPourboire() { return 0.10; }
    @Override public String getNom() { return "Pressé"; }
    @Override public String getEmoji() { return "😐"; }
}
