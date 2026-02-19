package model.entities.unites.classes;

import java.util.ArrayList;
import java.util.List;

import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.unites.Unite;

public class Paladin extends Classe {

  public Paladin() {
      super("Paladin", 100, 230, 6, 2.9, 10); // atckC = 100, defC = 90, pvC = 450, movC = 7, porteeC = 2
  }
    @Override
public List<Coordonnees> getCasesAccessiblesClasse(Ecran ecran, Unite unite) {
    List<Coordonnees> cases = new ArrayList<>();
    int x = unite.getCoordonnees().getCordX(); // colonne
    int y = unite.getCoordonnees().getCordY(); // ligne

    int[][] attaques = {
        {-2, 0},              // [0,2]
        {-1, -2}, {-1, 2},    // [1,0], [1,4]
        {0, -2}, {0, 2},     // [2,0], [2,4]
        {1, -2}, {1, 2},      // [3,0], [3,4]
        {2, 0},            // [4,2]

        // Ajouts spécifiques :
        {-3, 0},              // au-dessus de [0,2]
        {0, -3},              // à gauche de [2,0]
        {0, 3},               // à droite de [2,4]
        {3, 0},                // en dessous de [4,2]
        {0, -4},
        {0, 4},
        {-4, 0},
        {4, 0}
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
//Guerrier sacré, augmente la défense de ses alliés
