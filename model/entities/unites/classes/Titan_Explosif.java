package model.entities.unites.classes;

import java.util.ArrayList;
import java.util.List;

import model.entities.Case;
import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.Joueur;
import model.entities.unites.Unite;

public class Titan_Explosif extends Classe{
  private static final double DEFLAGRATION_RATIO = 0.15; // 15% des dégâts
  private static final double AUTO_DESTRUCTION_RATIO = 0.70; // 70% des PV max
  private static final double AUTO_DESTRUCTION_SEUIL = 0.50; // Seuil à 10% PV

  public Titan_Explosif() {
      super("Titan Explosif", 140, 80, 2, 1.8, 7); // atckC = 140, defC = 50, pvC = 450, movC = 5, porteeC = 1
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
            newY >= 0 && newY < ecran.getHauteur()) {
            cases.add(new Coordonnees(newX, newY));
        }
    }

    return cases;
}


      @Override
    public void attaqueClasse(Ecran ecran, Unite lanceur, Unite cible, boolean isCounterAttack) {
        // 1. Dégâts principaux
        int degatsBase = calculerDegats(lanceur, isCounterAttack);
        cible.degats(degatsBase);

        // 2. Dégâts de zone
        infligerDeflagration(ecran, lanceur, cible.getCoordonnees());

        // 3. Vérifier auto-destruction
        checkAutoDestruction(ecran, lanceur);
    }

    private void infligerDeflagration(Ecran ecran, Unite source, Coordonnees epicentre) {
        List<Coordonnees> casesAffectees = ecran.getCasesDansRayon(epicentre, 1); // Rayon de 1 case
        Joueur proprietaire = source.getProprietaire();

        for (Coordonnees coord : casesAffectees) {
            Case caseAffectee = ecran.getCase(coord.getCordX(), coord.getCordY());
            if (caseAffectee != null && caseAffectee.getObjet() instanceof Unite) {
                Unite cible = (Unite) caseAffectee.getObjet();
                
                if (!cible.getProprietaire().equals(proprietaire)) {
                    int degats = (int)(source.getAtk() * DEFLAGRATION_RATIO);
                    cible.degats(degats);
                }
            }
        }
    }

    private void checkAutoDestruction(Ecran ecran, Unite source) {
        double pourcentagePV = (double)source.getHp() / source.getMaxHp();
        
        if (pourcentagePV <= AUTO_DESTRUCTION_SEUIL) {
            declencherAutoDestruction(ecran, source);
            source.detruire(); // Supprime l'unité
        }
    }

    public void declencherAutoDestruction(Ecran ecran, Unite source) {
        List<Coordonnees> zoneExplosion = ecran.getCasesDansRayon(source.getCoordonnees(), 2); // Rayon de 2 cases
        Joueur proprietaire = source.getProprietaire();

        for (Coordonnees coord : zoneExplosion) {
            Case caseAffectee = ecran.getCase(coord.getCordX(), coord.getCordY());
            if (caseAffectee != null && caseAffectee.getObjet() instanceof Unite) {
                Unite cible = (Unite) caseAffectee.getObjet();
                
                if (!cible.getProprietaire().equals(proprietaire)) {
                    int degats = (int)(cible.getMaxHp() * AUTO_DESTRUCTION_RATIO);
                    cible.degats(degats);
                }
            }
        }
    }

  public boolean peutSeFaireExploser(Unite unite) {
      double pourcentagePV = (double) unite.getHp() / unite.getMaxHp();
      return pourcentagePV <= AUTO_DESTRUCTION_SEUIL;
  }
  
  protected int calculerDegats(Unite lanceur, boolean isCounterAttack) {
    return isCounterAttack ? (int)(lanceur.getAtk() * 0.3) : lanceur.getAtk();
}


  @Override
  public boolean canAttack() {
      return true;
  }
}
//Sacrifie ses PV pour une explosion dévastatrice(degat de zone)
