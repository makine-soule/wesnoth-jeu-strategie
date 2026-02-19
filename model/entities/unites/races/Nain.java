package model.entities.unites.races;

import java.util.ArrayList;
import java.util.List;
import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.unites.Unite;

public class Nain extends Race{
    public Nain() {
        super("Nain", 120, 330, 1, 2);
    }

    @Override
    public List<Coordonnees> getCasesAccessiblesRace(Ecran ecran, Unite unite, Boolean isAttack) {
        List<Coordonnees> cases = new ArrayList<>();

        int colonne = unite.getCoordonnees().getCordX(); // X
        int ligne = unite.getCoordonnees().getCordY();   // Y

        // Déplacements dans les 8 directions autour (deltaLigne, deltaColonne)
        int[][] deplacements = {
            { -1, -1 }, { -1, 0 }, { -1, 1 },
            {  0, -1 },           {  0, 1 },
            {  1, -1 }, {  1, 0 }, {  1, 1 }
        };

        for (int[] d : deplacements) {
            int newLigne = ligne + d[0];
            int newColonne = colonne + d[1];

            boolean dansLimites = newLigne >= 0 && newLigne < ecran.getHauteur()
                                && newColonne >= 0 && newColonne < ecran.getLargeur();

            if (dansLimites) {
                boolean caseLibre = ecran.getCase(newColonne, newLigne).getObjet() == null;

                if (isAttack || caseLibre) {
                    cases.add(new Coordonnees(newColonne, newLigne));
                }
            }
        }

        return cases;
    }

}
//sont des tanks qui sont offensifs
//sont des sacs à pv, assez dur à s'en debarasser 
//peuvent construire en 1s un mur entre eux et l'adversaire