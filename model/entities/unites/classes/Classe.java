package model.entities.unites.classes;

import java.util.List;

import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.unites.Interface_Unite;
import model.entities.unites.Unite;

public abstract class Classe implements Interface_Unite {

    private String classe;//nom de la classe
    private int atckC;//points attribués à l'attaque de la classe
    private int movC;//vitesse d'action de la classe
    private int pvC;
    private double mult;
    private boolean buffable;
    private int cout;




    public Classe(String classe,int atckC,int pvC,int movC, double mult, int cout){
        this.classe = classe;
        this.atckC = atckC;
        this.movC = movC;
        this.pvC = pvC;
        this.mult = mult;
        this.buffable = true;
        this.cout = cout;
    }

    public abstract List<Coordonnees> getCasesAccessiblesClasse(Ecran ecran, Unite unite);

    public String getNomclasse() {
        return classe;
    }
    public void setClasse(String classe) {
        this.classe = classe;
    }
    public int getAtckC() {
        return atckC;
    }
    public void setAtckC(int atckC) {
        this.atckC = atckC;
    }
    public int getPvC() {
        return pvC;
    }
    public void setPvC(int pvC) {
        this.pvC = pvC;
    }
    public int getMovC() {
        return movC;
    }

    public double getMult(){
        return this.mult;
    }

    public void setMovC(int movC) {
        this.movC = movC;
    }

    public void setMult(double mult){
        this.mult = mult;
    }

    public boolean getBuff(){
        return this.buffable;
    }

    public void setBuff(boolean buffable){
        this.buffable = buffable;
    }

    public int getCout(){
        return this.cout;
    }
    public void setCout(int cout){
        this.cout = cout;
    }

}
