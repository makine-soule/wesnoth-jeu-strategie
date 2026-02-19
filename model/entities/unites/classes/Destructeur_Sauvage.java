package model.entities.unites.classes;

import java.util.ArrayList;
import java.util.List;

import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.unites.Unite;


public class Destructeur_Sauvage extends Classe{

  // Configuration des seuils et bonus
  private static final double[] PV_SEUILS = {0.7, 0.5, 0.3, 0.1};
  private static final double[] ATK_BONUS = {0.10, 0.20, 0.35, 0.50}; // Bonus bien plus élevé

  public Destructeur_Sauvage() {
      super("Destructeur Sauvage", 130, 100, 6, 1.6, 8); // atckC = 130, defC = 30, pvC = 370, movC = 8, porteeC = 1
  }

    @Override
  public List<Coordonnees> getCasesAccessiblesClasse(Ecran ecran, Unite unite) {
    List<Coordonnees> cases = new ArrayList<>();
    int centerX = unite.getCoordonnees().getCordX(); // colonne
    int centerY = unite.getCoordonnees().getCordY(); // ligne

    int[][] attaques = {
        { -4, 0 },
        { 4, 0 }, // [0][2] - vertical vers le haut
        { 1, -1 }, // [5][1] - bas-gauche
        { 1, 1 }, // [5][3] - bas-droite
        { -1, 1 },
        { -1, -1 },
        { -3, 3 },
        { -3, -3 },
        { 3, 3 },
        { 3, -3 },
        { 0, -4 },
        { 0, 4 }

    };

    for (int[] d : attaques) {
      int newY = centerY + d[0]; // ligne
      int newX = centerX + d[1]; // colonne

      if (newX >= 0 && newX < ecran.getLargeur() &&
          newY >= 0 && newY < ecran.getHauteur()) {

        cases.add(new Coordonnees(newX, newY));
      }
    }

    return cases;
  }

  @Override
  public void attaqueClasse(Ecran ecran, Unite lanceur, Unite cible, boolean isCounterAttack) {
      double pvPercent = (double)lanceur.getHp() / lanceur.getMaxHp();
      double bonusPV = calculateDamageBonus(pvPercent);
      double bonusCombo = 0.05; // +5% par attaque consécutive
      
      int degatsBase = calculerDegats(lanceur, isCounterAttack);
      int degatsTotaux = (int)(degatsBase * (1 + bonusPV + bonusCombo));
      
      cible.degats(degatsTotaux);
      
  }

  private double calculateDamageBonus(double pvPercent) {
      for (int i = 0; i < PV_SEUILS.length; i++) {
          if (pvPercent <= PV_SEUILS[i]) {
              return ATK_BONUS[i];
          }
      }
      return 0;
  }

  protected int calculerDegats(Unite lanceur, boolean isCounterAttack) {
    return isCounterAttack ? (int)(lanceur.getAtk() * 0.3) : lanceur.getAtk();
}


  @Override
  public boolean canAttack() {
      return true;
  }

}
