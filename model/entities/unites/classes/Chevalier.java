package model.entities.unites.classes;

import java.util.ArrayList;
import java.util.List;

import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.unites.Unite;

public class Chevalier extends Classe{

  public Chevalier() {
    super("Chevalier", 100, 170, 2, 1.2, 2); // atckC = 100, defC = 70, pvC = 400, movC = 9, porteeC = 2
}

@Override
public List<Coordonnees> getCasesAccessiblesClasse(Ecran ecran, Unite unite) {
    List<Coordonnees> cases = new ArrayList<>();
    int x = unite.getCoordonnees().getCordX(); // colonne
    int y = unite.getCoordonnees().getCordY(); // ligne

    // Première ligne du carré 6x6 sauf la dernière case ([0][5]), décalée vers la droite
    int[][] attaques = {
        {-3, -2}, {-3, -1}, {-3, 0}, {-3, 1}, {-3, 2}
    };

    for (int[] d : attaques) {
        int newY = y + d[0]; // ligne
        int newX = x + d[1]; // colonne (décalé d'une case vers la droite)

        if (newX >= 0 && newX < ecran.getLargeur() &&
            newY >= 0 && newY < ecran.getHauteur()) {
            cases.add(new Coordonnees(newX, newY));
        }
    }

    return cases;
}

}
//Défense solide
