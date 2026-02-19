package model.entities;

public class Objet {
    private String nom;

    /**
     * Constructeur pour initialiser un objet avec un nom spécifique.
     * 
     * @param nom Le nom de l'objet.
     */
    public Objet(String nom) {
        this.nom = nom;
    }

    public String getNom() {
        return nom;
    }
}
