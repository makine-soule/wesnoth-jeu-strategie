package model.entities.unites.classes;

import java.util.ArrayList;
import java.util.List;

import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.unites.Unite;
import model.entities.unites.Unite.EffetPersistant;

public class Chasseur_Fantome extends Classe{
  private static final int DUREE_TOURS = 3;
  private static final double POURCENTAGE_DEGATS = 0.25;

  public Chasseur_Fantome() {
      super("Chasseur Fantome", 90, 450, 8, 1.45, 8); // atckC = 90, defC = 45, pvC = 450, movC = 13, porteeC = 7
  }

    @Override
  public List<Coordonnees> getCasesAccessiblesClasse(Ecran ecran, Unite unite) {
    List<Coordonnees> cases = new ArrayList<>();
    int centerX = unite.getCoordonnees().getCordX(); // colonne
    int centerY = unite.getCoordonnees().getCordY(); // ligne

    int[][] attaques = {
        { -3, -3 },
        { -2, -2 }, // [0][0]
        { -2, 2 }, // [0][4]
        { -3, 3 },
        { 2, -2 }, // [4][0]
        { 2, 2 },
        { 3, -3 },
        { 3, 3 } // [4][4]
    };

    for (int[] d : attaques) {
      int newY = centerY + d[0];// ligne
      int newX = centerX + d[1];// colonne

      if (newX >= 0 && newX < ecran.getHauteur() &&
          newY >= 0 && newY < ecran.getLargeur()) {
        cases.add(new Coordonnees(newY, newX));
      }
    }

    return cases;
  }

  @Override
  public void attaqueClasse(Ecran ecran, Unite lanceur, Unite cible, boolean isCounterAttack) {
      // Dégâts initiaux
      int degatsInitiaux = (int)(lanceur.getAtk() * POURCENTAGE_DEGATS);
      cible.degats(degatsInitiaux);
      
      // Création de l'effet
      EffetPersistant effet = new EffetPersistant(
          "Malédiction spectrale",
          this.getClass(),
          DUREE_TOURS - 1,
          POURCENTAGE_DEGATS
      );
      
      lanceur.appliquerEffet(cible, effet);
 
  }

  @Override
  public boolean canAttack(){
    return true;
  }
}
//Archer rapide, furtif, attaque empoisonnée(-25pv par tour), evolution pour elfes tireur d'elite
