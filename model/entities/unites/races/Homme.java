package model.entities.unites.races;

import java.util.ArrayList;
import java.util.List;
import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.unites.Unite;

public class Homme extends Race{

    
    public Homme() {
        super("Homme", 20, 130, 2, 3);
    }

    @Override
    public List<Coordonnees> getCasesAccessiblesRace(Ecran ecran, Unite unite, Boolean isAttack) {
        List<Coordonnees> cases = new ArrayList<>();

        int colonne = unite.getCoordonnees().getCordX(); // colonne (X)
        int ligne = unite.getCoordonnees().getCordY();   // ligne (Y)

        // Déplacements relatifs : {deltaLigne, deltaColonne}
        int[][] deplacements = {
            { -2,  0 }, // haut 2 cases
            { -1, -1 }, // haut-gauche
            { -1,  1 }, // haut-droite
            {  0, -2 }, // gauche 2 cases
            {  0,  2 }, // droite 2 cases
            {  1, -1 }, // bas-gauche
            {  1,  1 }, // bas-droite
            {  2,  0 }  // bas 2 cases
        };

        for (int[] dep : deplacements) {
            int newLigne = ligne + dep[0];   // Y
            int newColonne = colonne + dep[1]; // X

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
//race assez banale qui evolue tres rapidement 