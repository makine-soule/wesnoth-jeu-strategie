package model.entities;

public class Case {
    private Terrain terrain;
    private Objet objet; // Optionnel, peut être nul si la case ne contient pas d'objet

    // Constructeur pour initialiser une case avec un terrain
    public Case(Terrain terrain) {
        this.terrain = terrain;
        this.objet = null; // Initialisation de l'objet à null, il peut être défini plus tard
    }

    // Méthode pour obtenir le terrain de la case
    public Terrain getTerrain() {
        return terrain;
    }

    // Méthode pour obtenir l'objet de la case (peut être null si la case n'a pas d'objet)
    public Objet getObjet() {
        return objet;
    }

    // Méthode pour définir un objet dans la case
    public void setObjet(Objet objet) {
        this.objet = objet;
    }
}
