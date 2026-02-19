package model.entities.unites.classes;

import java.util.ArrayList;
import java.util.List;

import model.entities.Case;
import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.unites.Unite;

public class Super_Cavalier extends Classe{

  public Super_Cavalier() {
      super("Super Cavalier", 90, 100, 6, 1.45, 6); // atckC = 90, defC = 60, pvC = 400, movC = 11, porteeC = 2
  }

    @Override
  public List<Coordonnees> getCasesAccessiblesClasse(Ecran ecran, Unite unite) {
    List<Coordonnees> cases = new ArrayList<>();
    int x = unite.getCoordonnees().getCordX(); // colonne
    int y = unite.getCoordonnees().getCordY(); // ligne

    int[][] attaques = {
        { -1, -2 }, // [1][0]
        { -1, 2 }, // [1][4]
        { -2, -2 }, // [0][0]
        { -2, 2 } // [0][4]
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
      // 1. Appliquer les dégâts de base
      int degats = calculerDegats(lanceur, isCounterAttack);
      cible.degats(degats);

      // 2. Tenter la poussée sur 3 cases
      pousserUnite(ecran, lanceur, cible);
  }

  private void pousserUnite(Ecran ecran, Unite lanceur, Unite cible) {
      Coordonnees direction = calculerDirection(lanceur.getCoordonnees(), cible.getCoordonnees());
      
      // Essayer de pousser sur 3, 2 ou 1 case selon les obstacles
      int distance = trouverDistancePossible(ecran, cible, direction);
      
      if (distance > 0) {
          Coordonnees nouvellePosition = new Coordonnees(
              cible.getCoordonnees().getCordX() + direction.getCordX() * distance,
              cible.getCoordonnees().getCordY() + direction.getCordY() * distance
          );
          
          deplacerUnite(ecran, cible, nouvellePosition);
      }
  }

  private int trouverDistancePossible(Ecran ecran, Unite cible, Coordonnees direction) {
      for (int distance = 3; distance >= 1; distance--) {
          Coordonnees nouvellePos = new Coordonnees(
              cible.getCoordonnees().getCordX() + direction.getCordX() * distance,
              cible.getCoordonnees().getCordY() + direction.getCordY() * distance
          );
          
          if (peutEtrePoussee(ecran, nouvellePos)) {
              return distance;
          }
      }
      return 0;
  }

  private Coordonnees calculerDirection(Coordonnees source, Coordonnees target) {
      int dx = Integer.compare(target.getCordX(), source.getCordX());
      int dy = Integer.compare(target.getCordY(), source.getCordY());
      return new Coordonnees(dx, dy);
  }

  private boolean peutEtrePoussee(Ecran ecran, Coordonnees nouvellePos) {
      // Vérifie si dans les limites de la carte
      if (ecran.getCase(nouvellePos.getCordX(), nouvellePos.getCordY()) == null) {
          return false;
      }

      // Vérifie si la case est libre
      Case caseCible = ecran.getCase(nouvellePos.getCordX(), nouvellePos.getCordY());
      return caseCible != null && caseCible.getObjet() == null;
  }

  private void deplacerUnite(Ecran ecran, Unite unite, Coordonnees nouvellePos) {
      // Retirer de l'ancienne position
      Case ancienneCase = ecran.getCase(unite.getCoordonnees().getCordX(), unite.getCoordonnees().getCordY());
      ancienneCase.setObjet(null);

      // Placer à la nouvelle position
      unite.move(nouvellePos);
      Case nouvelleCase = ecran.getCase(nouvellePos.getCordX(), nouvellePos.getCordY());
      nouvelleCase.setObjet(unite);
  }

  protected int calculerDegats(Unite lanceur, boolean isCounterAttack) {
    return isCounterAttack ? (int)(lanceur.getAtk() * 0.3) : lanceur.getAtk();
}


  @Override
  public boolean canAttack() {
      return true;
  }
  
}
//Charge plus puissante, armure renforcée
//Charge qui fait bouger l'ennemi d'une case (+10% dégâts)
