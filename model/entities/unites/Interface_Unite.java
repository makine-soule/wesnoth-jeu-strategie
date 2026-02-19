package model.entities.unites;

import model.entities.Coordonnees;
import model.entities.Ecran;

public interface Interface_Unite {

    /**
     * @param ecran dans le cas où attaque classe
     * @param targetUnit l'unité ennemie
     * @param isCounterAttack true si c'est une contre-attaque
     */
    public default void attaqueClasse(Ecran ecran, Unite lanceur, Unite cible, boolean isCounterAttack) {
        int baseAttack = lanceur.getAtk();
        int finalAttack = isCounterAttack ? (int)(baseAttack * 0.3) : baseAttack;
        
        // System.out.println(this.getNom() + " attaque " + targetUnit.getNom() + 
        //                 (isCounterAttack ? " (contre-attaque)" : "") + 
        //                 " avec " + finalAttack + " de puissance");
        
        cible.degats(finalAttack);
    }

    public default void defend(Ecran ecran, Unite lanceur, Unite cible){
        System.out.println();
    }
    public default void heal(Ecran ecran, Unite soigneur, Unite cible){
        System.out.println();
    }

    public default void teleport(Ecran ecran, Unite lanceur, Unite cible, Coordonnees destination){
        System.out.println();
    }

    public default void buff(Ecran ecran, Unite lanceur, Unite cible){
        System.out.println();
    }

    public default boolean canAttack(){
        return false;
    }

    public default boolean canDefend(){
        return false;
    }

    public default boolean canHeal(){
        return false;
    }

    public default boolean canTeleport(){
        return false;
    }

    public default boolean canBuff(){
        return false;
    }
}
