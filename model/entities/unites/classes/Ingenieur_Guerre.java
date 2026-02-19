package model.entities.unites.classes;

import java.util.ArrayList;
import java.util.List;

import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.unites.Unite;

public class Ingenieur_Guerre extends Classe{

  public Ingenieur_Guerre() {
      super("Ingénieur Guerre", 70, 80, 4, 1.6, 6); // atckC = 70, defC = 80, pvC = 400, movC = 6, porteeC = 3
  }

    @Override
  public List<Coordonnees> getCasesAccessiblesClasse(Ecran ecran, Unite unite) {
    List<Coordonnees> cases = new ArrayList<>();
    int x = unite.getCoordonnees().getCordX(); // colonne actuelle
    int y = unite.getCoordonnees().getCordY(); // ligne actuelle

    int minX = Math.max(0, x - 6);
    int maxX = Math.min(ecran.getLargeur() - 1, x + 5);
    int minY = Math.max(0, y - 6);
    int maxY = Math.min(ecran.getHauteur() - 1, y + 5);

    for (int i = minX; i <= maxX; i++) { // colonne
      for (int j = minY; j <= maxY; j++) { // ligne
        // Motif échiquier : (i + j) % 2 == 0
        if ((i != x || j != y) && (i + j) % 2 == 0) {
          cases.add(new Coordonnees(i, j));
        }
      }
    }

    return cases;
  }

  
  @Override
  public boolean canDefend(){
    return true;
  }
}
//Peut construire des murs défensifs instantanément, et casser les murs adverses
