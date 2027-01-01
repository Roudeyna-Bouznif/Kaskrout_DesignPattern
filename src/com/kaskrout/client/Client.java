package com.kaskrout.client;

import com.kaskrout.moteur.Caisse;
import com.kaskrout.produit.Plateau;

/** CONTEXTE du patron State : il délègue tout ce qui dépend de l'humeur à son EtatClient. */
public class Client {
    private final String nom;
    private final Plateau commande;      // Composite
    private final int patienceMax;
    private double patience;
    private EtatClient etat;

    public Client(String nom, Plateau commande, int patienceMax) {
        this.nom = nom;
        this.commande = commande;
        this.patienceMax = patienceMax;
        this.patience = patienceMax;
        this.etat = new ClientPatient();
    }

    // ---- Délégation à l'état (State) ----
    public void attendre() { etat.attendre(this); }
    public boolean estParti() { return etat.estParti(); }

    /**
     * Le joueur sert un plateau. Bon plateau → paie prix + pourboire (selon l'humeur).
     * Mauvais plateau → c'est l'état qui décide de la réaction.
     */
    public boolean recevoir(Plateau plateau) {
        if (plateau.signatures().equals(commande.signatures())) {
            double prix = commande.getPrix();
            double pourboire = prix * etat.tauxPourboire();
            Caisse.getInstance().encaisser(prix, pourboire);
            Caisse.getInstance().log(String.format("%s %s paie %.2f DT + %.2f DT de pourboire",
                    etat.getEmoji(), nom, prix, pourboire));
            return true;
        }
        etat.mauvaisPlateau(this);
        return false;
    }

    // ---- Utilisé par les états ----
    public void changerEtat(EtatClient nouvel) {
        if (!nouvel.getClass().equals(etat.getClass())) {
            Caisse.getInstance().log(nom + " : " + etat.getEmoji() + " " + etat.getNom()
                    + " → " + nouvel.getEmoji() + " " + nouvel.getNom());
        }
        etat = nouvel;
    }

    public void retirerPatience(double secondes) { patience = Math.max(0, patience - secondes); }
    public double ratioPatience() { return patience / patienceMax; }

    public String getNom() { return nom; }
    public Plateau getCommande() { return commande; }
    public EtatClient getEtat() { return etat; }
    public double getPatience() { return patience; }
    public int getPatienceMax() { return patienceMax; }
}
