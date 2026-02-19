package model.entities.unites.races;

import java.util.List;
import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.unites.Interface_Unite;
import model.entities.unites.Unite;

public abstract class Race implements Interface_Unite {
    
    private String race;//nom de la race
    private int atckR;//points attribués à l'attaque de la race
    private int defR;//points attribués à la defense de la race
    private int porteeR; //portée attaque
    private int movR;//vitesse d'action de la race
    private int pvR;//point de vie de la race
    private boolean attaquable;

    public Race(String race,int atckR, int pvR,int movR, int porteeR){
        this.race = race;
        this.atckR = atckR;
        this.pvR = pvR;
        this.movR = movR;
        this.porteeR = porteeR;
        this.attaquable = true;
    }

    public abstract List<Coordonnees> getCasesAccessiblesRace(Ecran ecran, Unite unite, Boolean isAttack);


    public String getNomRace() {
        return race;
    }
    public void setRace(String race) {
        this.race = race;
    }
    public int getAtckR() {
        return atckR;
    }
    public void setAtckR(int atckR) {
        this.atckR = atckR;
    }
    public int getPvR() {
        return pvR;
    }
    public void setPvR(int pvR) {
        this.pvR = pvR;
    }
    public int getPorteeR() {
        return porteeR;
    }
    public void setPorteeR(int porteeR) {
        this.porteeR = porteeR;
    }

    public int getMovR() {
        return movR;
    }
    public void setMovR(int movR) {
        this.movR = movR;
    }
}
