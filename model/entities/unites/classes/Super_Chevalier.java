package model.entities.unites.classes;

import java.util.ArrayList;
import java.util.List;

import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.unites.Unite;

public class Super_Chevalier extends Classe{

  public Super_Chevalier() {
      super("Super Chevalier", 110, 200, 5, 1.4, 5); // atckC = 110, defC = 80, pvC = 450, movC = 8, porteeC = 2
  }

    @Override
public List<Coordonnees> getCasesAccessiblesClasse(Ecran ecran, Unite unite) {
    List<Coordonnees> cases = new ArrayList<>();
    int x = unite.getCoordonnees().getCordX(); // colonne
    int y = unite.getCoordonnees().getCordY(); // ligne

    // Offsets pour atteindre les colonnes 0 à 4 depuis la position centrale (ligne 2 ou 3)
    int[][] attaques = {
        {-3, -2}, {-3, -1}, {-3, 0}, {-3, 1}, {-3, 2}, // ligne 0
        {3, -2}, {3, -1}, {3, 0}, {3, 1}, {3, 2}       // ligne 5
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



}
//Version ultime du Chevalier, plus lourd mais puissant
//Mur humain (ignore les attaques qui font reculer d'une case du super cavalier)
