package model.entities.unites.races;

import java.util.ArrayList;
import java.util.List;
import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.unites.Unite;

public class Orcs extends Race{

    public Orcs() {
        super("Orcs", 150, 280, 2, 1);
    }

@Override
public List<Coordonnees> getCasesAccessiblesRace(Ecran ecran, Unite unite, Boolean isAttack) {
    List<Coordonnees> cases = new ArrayList<>();

    int colonne = unite.getCoordonnees().getCordX(); // x
    int ligne = unite.getCoordonnees().getCordY();   // y

    // Déplacements : { deltaColonne, deltaLigne }
    int[][] deplacements = {
        { -2, 0 }, { -1, 0 }, // Gauche
        {  1, 0 }, {  2, 0 }, // Droite
        {  0, -2 }, { 0, -1 }, // Haut
        {  0, 1 }, {  0, 2 }  // Bas
    };

    for (int[] d : deplacements) {
        int newColonne = colonne + d[0];
        int newLigne = ligne + d[1];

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
//Excellent pour une attaque à l'ancienne ou une percée
//evolue a une vitesse normale 
//faible pv mais donnent des coup fort
