package model.entities;

import model.entities.Joueur;
import java.util.HashSet;
import java.util.Set;


import model.entities.unites.Unite;

import java.util.ArrayList;
import java.util.List;

public class Ecran {
    private int largeur;
    private int hauteur;
    private int turnNumber;
    private ArrayList<Joueur> joueurs;
    private Case[][] map;
    private List<Unite> objectList;

    /**
     * Constructeur pour initialiser l'écran avec des dimensions spécifiques
     * et une carte remplie de cases vides avec un terrain par défaut (Herbe).
     * 
     * @param largeur La largeur de l'écran (nombre de colonnes de la carte).
     * @param hauteur La hauteur de l'écran (nombre de lignes de la carte).
     */

    public Ecran(int largeur, int hauteur) {
        this.largeur = largeur;
        this.hauteur = hauteur;
        this.map = new Case[largeur][hauteur];
        objectList = new ArrayList<Unite>();

        // Initialisation de la carte avec des cases vides
        for (int x = 0; x < largeur; x++) {
            for (int y = 0; y < hauteur; y++) {
                map[x][y] = new Case(new Terrain()); // Valeur par défaut
            }
        }

        initializeObjectList();
        for(int i = 0; i < objectList.size(); i++){
            System.out.println(objectList.get(i).getNom());
        }
    }

    public void setCase(int x, int y, Case c) {
        if (x >= 0 && x < largeur && y >= 0 && y < hauteur) {
            map[x][y] = c;
        }
    }

    public Case getCase(int x, int y) {
        if (x >= 0 && x < largeur && y >= 0 && y < hauteur) {
            return map[x][y];
        }
        return null;
    }

    public Case[][] getMap(){
        return this.map;
    }

    public void initializeObjectList() {
        for (int x = 0; x < largeur; x++) {
            for (int y = 0; y < hauteur; y++) {
                if(getCase(x,y).getObjet() instanceof Unite) {
                    objectList.add((Unite) getCase(x,y).getObjet());
                }
            }
        }
    }

    public List<Unite> getObjectList() {
        return objectList;
    }

    public void addObjectList(Unite unite){
        objectList.add(unite);
    }

    public void removeObjectList(Unite unite){
        objectList.remove(unite);
    }

    public int getLargeur() {
        return largeur;
    }

    public int getHauteur() {
        return hauteur;
    }

    public void setJoueurs(ArrayList<Joueur> joueurs){
        this.joueurs = joueurs;
    }

    public ArrayList<Joueur> getJoueurs(){
        return this.joueurs;
    }

    /*Comptage tour jeu*/
    public void setTurnNumber(int turnNumber){
        this.turnNumber = turnNumber;
    }

    public int getTurnNumber(){
        return this.turnNumber;
    }


    /*Qui permet de récupérer tous les villages présent sur la map : Oeuvre dans le controle de la condition de victoire*/
    public Set<Village> getAllVillages() {
        Set<Village> allVillages = new HashSet<>();
        for (int x = 0; x < largeur; x++) {
            for (int y = 0; y < hauteur; y++) {
                if (map[x][y] != null && map[x][y].getObjet() instanceof Village) {
                    allVillages.add((Village) map[x][y].getObjet());
                }
            }
        }
        return allVillages;
    }

    /* Pour l'attaque Titan Explosif */
    public List<Coordonnees> getCasesDansRayon(Coordonnees centre, int rayon) {
        List<Coordonnees> cases = new ArrayList<>();
        
        for (int x = centre.getCordX() - rayon; x <= centre.getCordX() + rayon; x++) {
            for (int y = centre.getCordY() - rayon; y <= centre.getCordY() + rayon; y++) {
                if (x >= 0 && x < largeur && y >= 0 && y < hauteur) {
                    // Exclure la case centrale si nécessaire
                    if (!(x == centre.getCordX() && y == centre.getCordY())) {
                        cases.add(new Coordonnees(x, y));
                    }
                }
            }
        }
        return cases;
    }

}
