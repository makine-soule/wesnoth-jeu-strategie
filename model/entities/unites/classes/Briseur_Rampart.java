package model.entities.unites.classes;

import java.util.ArrayList;
import java.util.List;

import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.unites.Unite;

public class Briseur_Rampart extends Classe{

  public Briseur_Rampart() {
      super("Briseur Rampart", 90, 400, 3, 1.6, 6); // atckC = 90, defC = 80, pvC = 400, movC = 6, porteeC = 2
  }

    @Override
  public List<Coordonnees> getCasesAccessiblesClasse(Ecran ecran, Unite unite) {
    List<Coordonnees> cases = new ArrayList<>();
    int x = unite.getCoordonnees().getCordX(); // colonne
    int y = unite.getCoordonnees().getCordY(); // ligne

    int[][] attaques = {
        {-2, -2}, {-2, -1}, {-2, 0}, {-2, 1}, {-2, 2}, // haut
        {-1, -2},           /*       */       {-1, 2}, // gauche droite
        { 0, -2},           /* center */      { 0, 2},
        { 1, -2},           /*       */       { 1, 2},
        { 2, -2}, { 2, -1}, { 2, 0}, { 2, 1}, { 2, 2}  // bas
    };

    for (int[] d : attaques) {
        int newY = y + d[0]; // ligne
        int newX = x + d[1]; // colonne

        if (newX >= 0 && newX < ecran.getLargeur() &&
            newY >= 0 && newY < ecran.getHauteur() ) {
            cases.add(new Coordonnees(newX, newY));
        }
    }

    return cases;
}


  @Override
  public boolean canAttack() {
    return true;
  }

}
//Unité spécialisée en destruction des murs
