package com.kaskrout.client;

/**
 * PATRON STATE — l'humeur du client.
 * Le Client (contexte) délègue à son état : attendre, réagir à un mauvais plateau, donner un pourboire.
 * Aucun if/switch sur l'humeur dans la classe Client.
 */
public interface EtatClient {
    void attendre(Client c);                 // appelé chaque seconde
    void mauvaisPlateau(Client c);           // le joueur s'est trompé de commande
    double tauxPourboire();                  // 0.30 = +30 % du prix
    boolean estParti();
    String getNom();
    String getEmoji();
}
