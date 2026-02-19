package model.entities.unites.classes;

import java.util.ArrayList;
import java.util.List;

import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.unites.Unite;

public class Brise_Fer extends Classe{

  private int defenseVillageRestant;

  public Brise_Fer() {
      super("Brise Fer", 100, 380, 3, 1.49,6); // atckC = 100, defC = 60, pvC = 380, movC = 7, porteeC = 2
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

    /*Gestion protection villlage */

    public void resetVillageReinforceActions() {
        this.defenseVillageRestant = 0;
    }

    public int getVillageReinforceActionsThisTurn() {
        return this.defenseVillageRestant;
    }

    public void incrementVillageReinforceActions() {
        this.defenseVillageRestant++;
    }


  @Override
  public boolean canAttack() {
    return true;
  }

  @Override
  public boolean canDefend(){
    return true;
  }
}
//Tank offensif ou defensif, attaque lourde, et bonus pres des villages a defendre(+10% defense pour tout le monde)
