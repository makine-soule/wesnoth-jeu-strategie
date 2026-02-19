package model.entities.unites.classes;

import java.util.ArrayList;
import java.util.List;

import model.entities.Case;
import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.Objet;
import model.entities.unites.Unite;

public class Tireur_Delite extends Classe{

  public Tireur_Delite() {
      super("TireurDelite", 85, 150, 6, 1.4, 8); // atckC = 85, defC = 40, pvC = 400, movC = 12, porteeC = 6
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
              { 2, 2 } // [4][4]
      };

      for (int[] d : attaques) {
          int newX = centerY + d[0]; // ligne
          int newY = centerX + d[1]; // colonne

          if (newX >= 0 && newX < ecran.getHauteur() &&
                  newY >= 0 && newY < ecran.getLargeur()) {
              cases.add(new Coordonnees(newY, newX));
          }
      }

      return cases;
  }



  @Override
  public void attaqueClasse(Ecran ecran, Unite lanceur, Unite cible, boolean isCounterAttack) {
      // 1. Dégâts à la cible principale
      int degatsBase = calculerDegats(lanceur, isCounterAttack);
      cible.degats(degatsBase);
  
      // 2. Dégâts de zone secondaires
      List<Coordonnees> trajectory = getTrajectory(lanceur.getCoordonnees(), cible.getCoordonnees());
  
      for (Coordonnees coord : trajectory) {
          // Skip position départ et cible principale (déjà traitée)
          if (coord.equals(lanceur.getCoordonnees()) || coord.equals(cible.getCoordonnees())) {
              continue;
          }
          Case caseActuelle = ecran.getCase(coord.getCordX(), coord.getCordY());
          
          if (caseActuelle != null) {
              Objet objet = caseActuelle.getObjet();
              
              if (objet instanceof Unite) {
                  Unite uniteTouchee = (Unite) objet;
                  
                  if (!uniteTouchee.getProprietaire().equals(lanceur.getProprietaire())) {
                      int degatsSecondaires = (int)(lanceur.getAtk() * 0.30);
                      uniteTouchee.degats(degatsSecondaires);
                  }
              }
          }
      }
  }
  
  // Bresenham corrigé
  private List<Coordonnees> getTrajectory(Coordonnees start, Coordonnees end) {
      List<Coordonnees> line = new ArrayList<>();
      int x1 = start.getCordX(), y1 = start.getCordY(); // CORRIGÉ ICI
      int x2 = end.getCordX(), y2 = end.getCordY();
      
      int dx = Math.abs(x2 - x1);
      int dy = Math.abs(y2 - y1);
      int sx = x1 < x2 ? 1 : -1;
      int sy = y1 < y2 ? 1 : -1;
      int err = dx - dy;
      
      while (true) {
          line.add(new Coordonnees(x1, y1));
          if (x1 == x2 && y1 == y2) break;
          
          int e2 = 2 * err;
          if (e2 > -dy) {
              err -= dy;
              x1 += sx;
          }
          if (e2 < dx) {
              err += dx;
              y1 += sy;
          }
      }
      return line;
  }

  protected int calculerDegats(Unite lanceur, boolean isCounterAttack) {
    return isCounterAttack ? (int)(lanceur.getAtk() * 0.3) : lanceur.getAtk();
}


  @Override
  public boolean canAttack() {
    return true;
  }

}
