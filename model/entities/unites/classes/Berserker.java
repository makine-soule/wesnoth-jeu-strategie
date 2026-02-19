package model.entities.unites.classes;

import java.util.ArrayList;
import java.util.List;

import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.unites.Unite;

public class Berserker extends Classe{
  // Seuils de PV pour les bonus d'attaque
  private static final double[] PV_SEUILS = {0.8, 0.6, 0.4, 0.2};
  private static final double[] ATK_BONUS = {0.03, 0.06, 0.10, 0.15};

  public Berserker() {

    super("Berserker", 120, 70, 3, 1.5, 8); // atckC = 120, defC = 20, pvC = 350, movC = 10, porteeC = 1
  }

  @Override
  public List<Coordonnees> getCasesAccessiblesClasse(Ecran ecran, Unite unite) {
    List<Coordonnees> cases = new ArrayList<>();
    int centerX = unite.getCoordonnees().getCordX();
    int centerY = unite.getCoordonnees().getCordY();

    int[][] attaques = {
        { -4, 0 }, // 4 cases en haut
        { 4, 0 }, // 4 cases en bas
        { 1, -1 }, // bas gauche
        { 1, 1 }, // bas droite
        { -1, 1 }, // haut droite
        { -1, -1 } // haut gauche
    };

    for (int[] d : attaques) {
      int newY = centerY + d[0];
      int newX = centerX + d[1];

      if (newX >= 0 && newX < ecran.getLargeur() && newY >= 0 && newY < ecran.getHauteur()) {
        cases.add(new Coordonnees(newX, newY));
      }
    }

    return cases;
  }


  @Override
  public void attaqueClasse(Ecran ecran, Unite lanceur, Unite cible, boolean isCounterAttack) {
      double pvPercent = (double)lanceur.getHp() / lanceur.getMaxHp();
      double bonus = calculateDamageBonus(pvPercent);
      
      int degatsBase = calculerDegats(lanceur, isCounterAttack);
      int degatsBonus = (int)(degatsBase * bonus);
      int degatsTotaux = degatsBase + degatsBonus;
      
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
