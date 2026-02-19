package model.entities;

import java.util.ArrayList;
import java.util.List;
import model.entities.unites.races.Race;

/**
 * Représente un village dans le jeu.
 * Un village peut être conquis par un joueur.
 */
public class Village extends Objet{
    private boolean isOccupied; // Indique si le village est occupé
    private Joueur conquerant;  // Le joueur qui a conquis le village (null si non conquis)
    private Race race_unite_conquerante; // La race le l'unité qui capture le village
    private Coordonnees coords_village;
    private List<Coordonnees> zone_influence; // zone d'influence village
    private int defense = 0; // Nouveau champ
    private final int DEFENSE_MAX = 100; // Constante

    /**
     * Constructeur par défaut.
     * Un village est initialement non occupé et sans conquérant.
     */
    public Village(Coordonnees coords_village) {
        super("village"); /*Le nom du village n'a pas d'importance pour le moment*/
        this.isOccupied = false;
        this.conquerant = null;
        this.coords_village = coords_village;
        this.zone_influence = null;
    }

    /**
     * Vérifie si le village est occupé.
     *
     * @return true si le village est occupé, false sinon.
     */
    public boolean isOccupied() {
        return isOccupied;
    }

    /**
     * Définit l'état d'occupation du village.
     *
     * @param occupied true si le village est occupé, false sinon.
     */
    public void setOccupied(boolean occupied) {
        isOccupied = occupied;
    }

    /**
     * Obtient le joueur qui a conquis le village.
     *
     * @return Le joueur conquérant, ou null si le village n'est pas conquis.
     */
    public Joueur getConquerant() {
        return conquerant;
    }

    public Coordonnees getCoordonnees(){
        return this.coords_village;
    }

    /**
     * Définit le joueur qui a conquis le village.
     *
     * @param conquerant Le joueur conquérant.
     */
    public void setConquerant(Joueur conquerant) {
        this.conquerant = conquerant;
        this.isOccupied = (conquerant != null); // Le village est occupé si un conquérant est défini
    }

    public List<Coordonnees> getZoneInfluence(){
        return this.zone_influence;
    }

    public void setZoneInfluence(List<Coordonnees> zone_influence){
        this.zone_influence =  zone_influence;
    }

    /**
     * Réinitialise le village (libère le village).
     */
    public void liberer() {
        this.conquerant = null;
        this.isOccupied = false;
    }

    /* Récupérer la race de l'unité conquérante */
    public Race getRaceUniteConquerante(){
        return race_unite_conquerante;
    }

    public void setRaceUniteConquerante(Race r){
        this.race_unite_conquerante = r;
    }

    @Override
    public String toString() {
        if (isOccupied) {
            return "Village conquis par " + conquerant.getNom();
        } else {
            return "Village libre";
        }
    }

    public int getMaxDefense(){
        return this.DEFENSE_MAX;
    }

    public int getDefense() {
        return defense;
    }

    public void setDefense(int defense) {
        this.defense = Math.min(Math.max(0, defense), DEFENSE_MAX);
    }

    public void augmenterDefense(int montant) {
        setDefense(this.defense + montant);
    }

    public void reduireDefense(int degats) {
        setDefense(this.defense - degats);
    }
}