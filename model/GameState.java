package model;

import java.io.Serializable;
import java.util.*;

import model.entities.Ecran;
import model.entities.Joueur;

/**
 * Ce class sauvegarde les données d'une partie au mémoire cache
 * avec les structures de données de java.
 * Ces données peut être sauvegarder aussi au fichier json au locale si nécessaire
 */
public class GameState implements Serializable {

    private static final long serialVersionUID = 1L;

    private ArrayList<Joueur> joueurs;
    private Ecran ecran;
    private ArrayList<String> names;

    private int playerTurnIndex;
    private int turnNumber;

    public GameState() {
        this.joueurs = new ArrayList<>();
        this.playerTurnIndex = 0;
        this.turnNumber = 0;
        this.names = new ArrayList<>();
        ecran = new Ecran(20,20);
    }

    public int getPlayerTurnIndex() {
        return playerTurnIndex;
    }

    public void setPlayerTurnIndex(int playerTurnIndex) {
        this.playerTurnIndex = playerTurnIndex;
    }

    public int getTurnNumber() {
        return turnNumber;
    }

    public void setTurnNumber(int turnNumber) {
        this.turnNumber = turnNumber;
    }

    public void setEcran(Ecran ecran) {
        this.ecran = ecran;
    }

    public void setJoueurs(ArrayList<Joueur> joueurs) {
        this.joueurs = joueurs;
    }

    public Ecran getEcran() {
        return ecran;
    }

    public void setNamesList(ArrayList<String> names) {
        this.names = names;
    }

    public ArrayList<String> getNamesList() {
        return names;
    }

    public void addJoueur(Joueur joueur) {
        this.joueurs.add(joueur);
    }

    public ArrayList<Joueur> getJoueurs() {
        return this.joueurs;
    }

    public Joueur getJoueur(int index) {
        int i = 0;
        for (Joueur j : this.joueurs) {
            if(i == index) {
                return j;
            }
            i++;
        }
        return null;
    }


}
