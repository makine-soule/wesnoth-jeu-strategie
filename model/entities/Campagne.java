package model.entities;

import model.entities.unites.Unite;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class Campagne {
    private Ecran ecran;
    private ArrayList<Joueur> joueurs;

    // Constructeur de la classe Campagne qui initialise l'écran et la troupe
    public Campagne(Ecran ecran, ArrayList<Joueur> joueurs) {
        this.ecran = ecran;
        this.joueurs = joueurs;
    }

    // Méthode pour obtenir l'écran de la campagne
    public Ecran getEcran() {
        return ecran;
    }

    // Méthode pour obtenir la troupe (ensemble d'unités)
    // Méthode pour obtenir la troupe triée par id sans modifier Joueur
    public Set<Joueur> getJoueurs() {
        // Convertir en List pour trier avec un Comparator
        List<Joueur> sortedList = new ArrayList<>(joueurs);
        sortedList.sort(Comparator.comparingInt(joueur -> joueur.id));  // Trie par id

        return new LinkedHashSet<>(sortedList);  // Retourne un Set trié
    }
}
