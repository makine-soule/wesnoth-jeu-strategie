package model.entities.unites.races;

import java.util.ArrayList;
import java.util.List;
import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.unites.Unite;

public class Shorguls extends Race{

    public Shorguls() {
        super("Shorguls", 30, 120, 3, 2);
    }

    @Override
    public List<Coordonnees> getCasesAccessiblesRace(Ecran ecran, Unite unite, Boolean isAttack) {
        List<Coordonnees> cases = new ArrayList<>();

        int colonne = unite.getCoordonnees().getCordX(); // X = colonne
        int ligne = unite.getCoordonnees().getCordY();   // Y = ligne

        int[][] deplacements = {
            { -2, -2 }, { -2, 2 },
            { -1, -1 }, { -1, 1 },
            {  1, -1 }, {  1, 1 },
            {  2, -2 }, {  2, 2 }
        };

        for (int[] d : deplacements) {
            int newLigne = ligne + d[0];      // d[0] = delta ligne
            int newColonne = colonne + d[1];  // d[1] = delta colonne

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
//peuple tortionnaire, adorateur du carnage et qui chasse pour le plaisir de chasser et de tuer 
//font saigner les adversaires et ont un pourcentage de chance de les empoisonner
//n'evolue pas 