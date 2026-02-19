package model.entities.unites.classes;

import java.util.ArrayList;
import java.util.List;

import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.unites.Unite;
import model.entities.unites.Unite.EffetPersistant;

public class Maitre_Poison extends Classe{
  private static final int DUREE_TOURS = 4;
  private static final double POURCENTAGE_DEGATS = 0.20; // 20% par tour

  public Maitre_Poison() {
      super("Maitre Poison", 65, 18, 6, 1.27, 5); // atckC = 65, defC = 40, pvC = 300, movC = 9, porteeC = 3
  }

    @Override
  public List<Coordonnees> getCasesAccessiblesClasse(Ecran ecran, Unite unite) {
    List<Coordonnees> cases = new ArrayList<>();
    int x = unite.getCoordonnees().getCordX(); // colonne
    int y = unite.getCoordonnees().getCordY(); // ligne

    int[][] attaques = {
        { -5, 0 },
        { -3, 0 }, // [0,5]
        { -4, -4 }, { -4, -3 }, { -4, -1 }, { -4, 0 }, { -4, 1 }, { -4, 3 }, { -4, 4 }, // ligne 1
        { -3, -4 }, { -3, 4 }, // ligne 2
        { -1, -4 }, { -1, 4 }, // ligne 4
        { 0, -5 }, { 0, -4 }, { 0, -3 }, { 0, 3 }, { 0, 4 }, { 0, 5 }, // ligne 5
        { 1, -4 }, { 1, 4 }, // ligne 6
        { 3, -4 }, { 3, 0 }, { 3, 4 }, // ligne 8
        { 4, -4 }, { 4, -3 }, { 4, -1 }, { 4, 0 }, { 4, 1 }, { 4, 3 }, { 4, 4 }, // ligne 9
        { 5, 0 } // [10,5]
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


  @Override
  public void attaqueClasse(Ecran ecran, Unite lanceur, Unite cible, boolean isCounterAttack) {
      // 1. Dégâts initiaux
      int degatsInitiaux = (int)(calculerDegats(lanceur, isCounterAttack) * 0.3); // 30% immédiats
      cible.degats(degatsInitiaux);
      
      // 2. Application de l'effet toxique
      EffetPersistant poison = new EffetPersistant(
          "Toxine mortelle",
          this.getClass(),
          DUREE_TOURS,
          POURCENTAGE_DEGATS
      );
      
      lanceur.appliquerEffet(cible, poison);
  }

  protected int calculerDegats(Unite lanceur, boolean isCounterAttack) {
    return isCounterAttack ? (int)(lanceur.getAtk() * 0.3) : lanceur.getAtk();
}


  @Override
  public boolean canAttack(){
    return true;
  }
}
