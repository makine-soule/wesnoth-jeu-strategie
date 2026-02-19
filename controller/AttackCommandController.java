package controller;

import model.entities.Ecran;
import model.entities.unites.Unite;


public class AttackCommandController {

    private Ecran ecran;

    public AttackCommandController(Ecran ecran) {
        this.ecran = ecran;
    }

    /**
     * Méthode de gérer les attaques entre deux unités
     * @param currentUnite
     * @param targetUnite
     */
    protected void calculateAttack(Unite currentUnite, Unite targetUnite){
        /* Unité courrante attaque Unité adverse */
        currentUnite.getClasseUnite().attaqueClasse(ecran, currentUnite, targetUnite, false);
        System.out.println(currentUnite.getNom() + " attacks " + targetUnite.getNom());
        /*On vérifie que l'unité courrante est dans la portée de l'attaque de l'unité ciblé*/
        if(targetUnite.getAttackRangeCells(ecran).contains(currentUnite.getCoordonnees())){
            /*Unité adverse repost 30% de son attaque*/
            targetUnite.getClasseUnite().attaqueClasse(ecran, currentUnite, targetUnite, false);    
            System.out.println(targetUnite.getNom() + " attacks " + currentUnite.getNom());
        }
    }
}
