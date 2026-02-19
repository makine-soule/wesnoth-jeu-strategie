package model.entities.unites.classes;

import java.util.ArrayList;
import java.util.List;

import model.entities.Case;
import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.unites.Unite;

public class Cavalier extends Classe{

  public Cavalier() {
      super("Cavalier", 80, 320, 3, 1.3, 3); // atckC = 80, defC = 50, pvC = 320, movC = 12, porteeC = 2
  }

    @Override
  public List<Coordonnees> getCasesAccessiblesClasse(Ecran ecran, Unite unite) {
    List<Coordonnees> cases = new ArrayList<>();
    int x = unite.getCoordonnees().getCordX(); // colonne
    int y = unite.getCoordonnees().getCordY(); // ligne

    int[][] attaques = {
        {-1, -2}, // [1][0]
        {-1,  2}  // [1][4]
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
