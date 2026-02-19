package model.entities.unites;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.imageio.ImageIO;

import model.entities.Case;
import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.Joueur;
import model.entities.Objet;
import model.entities.unites.classes.Classe;
import model.entities.unites.races.Race;
import model.entities.unites.races.Elfe;
import model.talent.Talent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Unite extends Objet {
    private int hp, maxHp;
    private int atk, def;
    private int mov, maxMov;
    private int range;
    private int prevMovPoints; // Points de mouvement avant restriction
    private Coordonnees coordonnees;
    private List<Coordonnees> attackRangeCells;
    private Joueur proprietaire;
    private boolean alreadyAttack;
    private Map<Unite, List<EffetPersistant>> effetsPersistants = new HashMap<>(); // Effets secondaires



    // Sprite :
    private BufferedImage sprite;

    /*Utile pour le mécanisme de production d'unité */
    private Classe classe;
    private Race race;
    private int id;
    private int ownerID;

    private boolean dejaJoue;
private int mouvementRestant;



    /**
     * Constructeur de l'unité
     * @param classe classe de l'unité
     * @param race race de l'unité
     * @param coordonnees coordonnées de l'unité
     * @param proprietaire joueur propriétaire de l'unité
     */
    public Unite(Classe classe, Race race, Coordonnees coordonnees, Joueur proprietaire) {
        super(race.getNomRace() + "_" + classe.getNomclasse());
        this.proprietaire = proprietaire;
        this.coordonnees = coordonnees;
        this.hp = classe.getPvC() + race.getPvR();
        this.maxHp = this.hp;
        this.atk = classe.getAtckC() + race.getAtckR();
        this.mov = classe.getMovC() + race.getMovR();
        this.maxMov = this.mov;
        this.attackRangeCells = new ArrayList<Coordonnees>();
        
        this.race=race;
        this.classe = classe;

        this.sprite = loadSprite(classe, race);
    }


    
    /**
     * Charge le sprite d'une unité selon sa classe et sa race
     * @param classe La classe de l'unité (Guerrier, Archer...)
     * @param race La race de l'unité (Orc, Humain...)
     * @return BufferedImage le sprite chargé ou null si échec
     * @note Tente d'abord le chargement depuis le filesystem, puis depuis les ressources JAR
     */
    private BufferedImage loadSprite(Classe classe, Race race) {
        String path = "ressources/data/images/sprites/" + race.getNomRace() + "/" 
                    + (classe.getClass().getSimpleName() + "_" + race.getClass().getSimpleName() + ".png").toLowerCase();

        try {
            // Essai 1: Chargement depuis le système de fichiers
            File file = new File(path);
            if (file.exists()) return ImageIO.read(file);
            
            // Essai 2: Chargement depuis les ressources
            InputStream is = getClass().getClassLoader().getResourceAsStream(path);
            if (is != null) return ImageIO.read(is);
            
        } catch (IOException e) {
            System.err.println("Erreur chargement sprite: " + path);
        }
        
        return null;
    }
    public BufferedImage getSprite() {
        return this.sprite;
    }


    /**
     * Applique des bonus aux stats de l'unité
     */
    public void applyBonus(int atk, int pv, int mov) {
        this.atk += atk;
        this.maxHp += pv;
        this.maxMov += mov;
    }

    //getters



    public int getHp() {
        return hp;
    }
    public int getMaxHp() {
        return maxHp;
    }

    public int getAtk() {
        return atk;
    }

    public int getDef() {
        return def;
    }

    public int getMov() {
        return mov;
    }

    public int getMaxMov() {
        return maxMov;
    }

    public Coordonnees getCoordonnees() {
        return coordonnees;
    }

    public Joueur getProprietaire() {
        return proprietaire;
    }

    public int getRange() {
        return range;
    }

    public int getPrevMovPoints() {
        return prevMovPoints;
    }

    public Race getRaceUnite(){
        return this.race;
    }

    public Classe getClasseUnite(){
        return this.classe;
    }

    public Boolean getalreadyAttack(){
        return alreadyAttack;
    }

    //setters
    public void setHp(int hp) {
        this.hp = hp;
    }

    public void setMaxHp(int maxHp) {
        this.maxHp = maxHp;
        this.hp=maxHp;
    }

    public void setAtk(int atk) {
        this.atk = atk;
    }
    
    public void setDef(int def) {
        this.def = def;
    }

    public void setMov(int mov) {
        this.mov = mov;
    }

    public void setProprietaire(Joueur proprietaire) {
        this.proprietaire = proprietaire;
    }

    
    public void setPrevMovPoints(int prevMovPoints) {
        this.prevMovPoints = prevMovPoints;
    }

    public void setalreadyAttack(Boolean b){
        this.alreadyAttack = b;
    }

    public void degats(int attaque){
        setHp(this.hp - attaque);
    }



    /*Reda */

    public List<Coordonnees> getAccessibleCells(Ecran ecran) {
        return race.getCasesAccessiblesRace(ecran, this, false);
    }

    public List<Coordonnees> getAttackRangeCells(Ecran ecran) {
        calculateAttackRangeCells(ecran);
        return attackRangeCells;
    }


    /*Mouvement Unite */

    /**
     * Réinitialise les points de mouvement de l'unité à leur valeur maximale.
     */
    public void resetMov() {
        this.mov = this.maxMov;
    }

    /**
     * Epuiser Mouvements Unité
     */

    public void epuiserMouvements() {
        this.mov = 0;
    }

    /**
     * Déplace l'unité vers de nouvelles coordonnées.
     *
     * @param coordonnees Les nouvelles coordonnées de l'unité.
     */
    public void move(Coordonnees coordonnees) {
        this.coordonnees = coordonnees;
    }

    private void calculateAttackRangeCells(Ecran ecran) {
        Set<Coordonnees> result = new HashSet<>();

        result.addAll(race.getCasesAccessiblesRace(ecran, this, true));
        result.addAll(classe.getCasesAccessiblesClasse(ecran, this));

        this.attackRangeCells = new ArrayList<>(result);
    }

    public void setUniteID(int id) {
        this.id = id;
    }

    public void setOwnerID(int ownerID) {
        this.ownerID = -1;
    }


    // Classe interne pour les effets
    public static class EffetPersistant {
        private final String nomEffet;
        private final Class<? extends Classe> classeOrigine;
        private int toursRestants;
        private final double pourcentageDegats;

        public EffetPersistant(String nom, Class<? extends Classe> classe, int tours, 
                            double pourcentage) {
            this.nomEffet = nom;
            this.classeOrigine = classe;
            this.toursRestants = tours;
            this.pourcentageDegats = pourcentage;
        }
    }

    // Méthodes à ajouter
    public void appliquerEffet(Unite cible, EffetPersistant effet) {
        effetsPersistants.computeIfAbsent(cible, k -> new ArrayList<>()).add(effet);
        System.out.printf("%s applique %s sur %s (%d tours)%n",
            this.getNom(), effet.nomEffet, cible.getNom(), effet.toursRestants);
    }

    public void traiterEffetsPersistants(Ecran ecran) {
        Iterator<Map.Entry<Unite, List<EffetPersistant>>> it = effetsPersistants.entrySet().iterator();
        
        while (it.hasNext()) {
            Map.Entry<Unite, List<EffetPersistant>> entry = it.next();
            Unite cible = entry.getKey();
            List<EffetPersistant> effets = entry.getValue();
            
            Iterator<EffetPersistant> effetIt = effets.iterator();
            while (effetIt.hasNext()) {
                EffetPersistant effet = effetIt.next();
                
                // Appliquer les dégâts
                int degats = (int)(this.getAtk() * effet.pourcentageDegats);
                cible.degats(degats);
                
                System.out.printf("%s subit %d dégâts de %s (%s) - %d tours restants%n",
                    cible.getNom(), degats, this.getNom(), effet.nomEffet, effet.toursRestants - 1);
                
                // Décrémenter et supprimer si terminé
                if (--effet.toursRestants <= 0) {
                    effetIt.remove();
                    System.out.printf("%s se dissipe sur %s%n", effet.nomEffet, cible.getNom());
                }
            }
            
            if (effets.isEmpty()) {
                it.remove();
            }
        }
    }

    public void annulerTousEffets() {
        effetsPersistants.clear();
    }


    /*Destruction Unité */
    public void detruire(){
        this.hp = 0;
    }

    /*Soigner*/
    public void soigner(int soin){
        this.hp += soin;
    }

    public void setDejaJoue(boolean dejaJoue) {
        this.dejaJoue = dejaJoue;
    }
    
    public void setMouvementRestant(int mouvementRestant) {
        this.mouvementRestant = mouvementRestant;
    }
    




}
