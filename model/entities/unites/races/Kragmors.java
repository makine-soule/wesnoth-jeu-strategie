package model.entities.unites.races;

import java.util.ArrayList;
import java.util.List;
import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.unites.Unite;

public class Kragmors extends Race{

    public Kragmors() {
        super("Kragmors", 50, 300, 1, 1);
    }
    
    @Override
    public List<Coordonnees> getCasesAccessiblesRace(Ecran ecran, Unite unite, Boolean isAttack) {
        List<Coordonnees> cases = new ArrayList<>();

        int colonne = unite.getCoordonnees().getCordX(); // x
        int ligne = unite.getCoordonnees().getCordY();   // y

        // Déplacements relatifs : {deltaLigne, deltaColonne}
        int[][] deplacements = {
            { -1,  0 }, // haut
            {  1,  0 }, // bas
            {  0, -1 }, // gauche
            {  0,  1 }  // droite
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


    
}
//sont des Tanks très lent mais qui frappent tres fort
//n'evolue pas
//peuvent exploser pour eliminer les ennemis aux alentours 