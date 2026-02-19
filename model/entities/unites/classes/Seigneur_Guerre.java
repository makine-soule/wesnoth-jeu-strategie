package model.entities.unites.classes;

import java.util.ArrayList;
import java.util.List;

import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.unites.Unite;

public class Seigneur_Guerre extends Classe{

  public Seigneur_Guerre() {
      super("Seigneur Guerre", 120, 100, 8, 1.4, 8); // atckC = 120, defC = 80, pvC = 500, movC = 6, porteeC = 1
  }
  @Override
  public List<Coordonnees> getCasesAccessiblesClasse(Ecran ecran, Unite unite) {
    List<Coordonnees> cases = new ArrayList<>();
    int x = unite.getCoordonnees().getCordX(); // colonne
    int y = unite.getCoordonnees().getCordY(); // ligne

    for (int i = 0; i < ecran.getLargeur(); i++) { // colonne
      for (int j = 0; j < ecran.getHauteur(); j++) { // ligne
        if ((i != x || j != y)) {
          cases.add(new Coordonnees(i, j)); // i = colonne, j = ligne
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
//Orc vétéran, booste les alliés autour(+10% pour alliés, +20% pour alliés orcs)
