package model.entities.unites.classes;

import java.util.ArrayList;
import java.util.List;

import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.unites.Unite;

public class Tourmenteur_Sanguinaire extends Classe{
  public Tourmenteur_Sanguinaire() {
      super("Tourmenteur Sanguinaire", 130, 150, 7, 1.3, 6); // atckC = 130, defC = 60, pvC = 420, movC = 7, porteeC = 2
  }

    @Override
  public List<Coordonnees> getCasesAccessiblesClasse(Ecran ecran, Unite unite) {
    List<Coordonnees> cases = new ArrayList<>();
    int x = unite.getCoordonnees().getCordX(); // colonne
    int y = unite.getCoordonnees().getCordY(); // ligne

    int[][] attaques = {
        { -3, -2 }, { -3, 2 }, // [0,1] et [0,5]
        { -2, -1 }, { -2, 1 }, // [1,2] et [1,4]
        { -1, 0 }, // [2,3]
        { 0, -1 }, { 0, 1 }, // [3,2], [3,4]
        { 1, 0 }, // [4,3]
        { 2, -1 }, { 2, 1 }, // [5,2], [5,4]
        { 3, -2 }, { 3, 2 } // [6,1], [6,5]
    };

    for (int[] d : attaques) {
      int newY = y + d[0]; // ligne
      int newX = x + d[1]; // colonne

      if (newX >= 0 && newX < ecran.getLargeur() &&
          newY >= 0 && newY < ecran.getHauteur()) {
        cases.add(new Coordonnees(newX, newY));
      }
    }

    return cases;
  }

}
//Régénère sa vie en infligeant des dégâts(+10% de sa vie à chaque coup)
