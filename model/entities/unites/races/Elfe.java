package model.entities.unites.races;

import java.util.ArrayList;
import java.util.List;

import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.unites.Unite;

public class Elfe extends Race{
    private int soinsRestants;
    
    public Elfe() {
        super("Elfe", 25,  150, 3, 3);

    }

    @Override
    public List<Coordonnees> getCasesAccessiblesRace(Ecran ecran, Unite unite, Boolean isAttack) {
        List<Coordonnees> cases = new ArrayList<>();

        int ligne = unite.getCoordonnees().getCordY();     // ligne = Y
        int colonne = unite.getCoordonnees().getCordX();   // colonne = X

        // Déplacements relatifs : [deltaLigne, deltaColonne]
        int[][] deplacements = {
            { -2,  0 },  // sommet du triangle (plus haut)
            { -1,  0 },
            {  0, -1 }, { 0, 0 }, { 0, 1 },
            {  1, -2 }, { 1, 0 }, { 1, 2 },
            {  2,  0 }   // une case en dessous
        };

        for (int[] d : deplacements) {
            int newLigne = ligne + d[0];
            int newColonne = colonne + d[1];

            boolean dansLimites = newLigne >= 0 && newLigne < ecran.getHauteur() &&
                                newColonne >= 0 && newColonne < ecran.getLargeur();

        if (dansLimites) {
            boolean caseLibre = ecran.getCase(newColonne, newLigne).getObjet() == null;

            if (isAttack || caseLibre) {
                cases.add(new Coordonnees(newColonne, newLigne));
            }
        }
        }

        return cases;
    }


    @Override
    public boolean canHeal() {
        return soinsRestants > 0;
    }

    public void initialiserSoinTour(int nbAllies) {
        this.soinsRestants = Math.max(0, nbAllies - 1);
    }

    public void consommerSoin() {
        if (soinsRestants > 0) soinsRestants--;
    }

    public int getSoinsRestants() {
        return soinsRestants;
    }
}
//sont tres rapide
//evolue normalement 
//sont tres fort pour les attaques à distance  et pour lancer des malus ou des bonus et se guerir 
