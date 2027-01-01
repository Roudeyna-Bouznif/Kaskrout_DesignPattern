package com.kaskrout.client;

/** Client de bonne humeur : +30 % de pourboire. */
public class ClientPatient extends EtatClientAbstrait {
    @Override public double tauxPourboire() { return 0.30; }
    @Override public String getNom() { return "Patient"; }
    @Override public String getEmoji() { return "😊"; }
}
