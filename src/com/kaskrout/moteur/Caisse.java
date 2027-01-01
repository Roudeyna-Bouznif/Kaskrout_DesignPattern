package com.kaskrout.moteur;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class Caisse {

    private static Caisse instance;                  // l'instance unique

    public static final int DUREE_JOURNEE = 150;     // secondes (2 min 30)

    private double dinars;
    private int clientsServis;
    private int clientsPartis;
    private int tempsRestant;
    private double meilleurPourboire;
    private final List<String> journal = new ArrayList<>();
    private final Random hasard = new Random();

    private Caisse() {                               // constructeur PRIVÉ : personne ne fait new Caisse()
        reinitialiser();
    }

    public static synchronized Caisse getInstance() {
        if (instance == null) {
            instance = new Caisse();
        }
        return instance;
    }

    public void reinitialiser() {
        dinars = 0;
        clientsServis = 0;
        clientsPartis = 0;
        meilleurPourboire = 0;
        tempsRestant = DUREE_JOURNEE;
        journal.clear();
    }

    /** Fait avancer le chrono. */
    public void tick(int secondes) {
        tempsRestant = Math.max(0, tempsRestant - secondes);
    }

    public boolean estFermee() {
        return tempsRestant <= 0;
    }

    /** Score = prix de la commande + pourboire. */
    public void encaisser(double prix, double pourboire) {
        dinars += prix + pourboire;
        clientsServis++;
        meilleurPourboire = Math.max(meilleurPourboire, pourboire);
    }

    public void clientParti() {
        clientsPartis++;
    }

    public void log(String message) {
        journal.add("[" + getChrono() + "] " + message);
        System.out.println("  " + message);
    }

    public String getChrono() {
        return String.format("%d:%02d", tempsRestant / 60, tempsRestant % 60);
    }

    public double getDinars() { return dinars; }
    public int getClientsServis() { return clientsServis; }
    public int getClientsPartis() { return clientsPartis; }
    public int getTempsRestant() { return tempsRestant; }
    public double getMeilleurPourboire() { return meilleurPourboire; }
    public List<String> getJournal() { return journal; }
    public Random getHasard() { return hasard; }
}
