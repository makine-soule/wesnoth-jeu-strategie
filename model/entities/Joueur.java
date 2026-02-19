package model.entities;

import controller.GameController;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import model.entities.unites.Unite;
import model.talent.Talent;

public class Joueur {
    public static int id_counter = 0;
    public int id;
    private String nom;
    private Color couleur;
    private int nbGemmes;
    private List<Unite> unites;          // Les unités du joueur
    private Set<Village> villagesConquis; // Les villages conquis par le joueur
    private int nbrEnnemiAbattu;
    private GameController server;
    private int killStreak; // Pour le combo
    private static final int GEM_PER_KILL = 1; // Gemmes par kill
    private static final double COMBO_MULTIPLIER = 1.5; // Bonus de combo
    private static final int MAX_KILL_STREAK = 3; // Pour éviter l'explosion exponentielle
    private List<Talent> talents; // Liste des talents débloqués pour ce joueur

    public Joueur(String nom, Color couleur, GameController server) {
        this.nom = nom;
        this.couleur = couleur;
        this.nbGemmes = 5;
        this.server = server;
        this.unites = new ArrayList<Unite>();
        this.villagesConquis = new HashSet<>();
        this.talents = new ArrayList<>(); // Initialisation de la liste des talents
        this.id = id_counter;
        id_counter++;
    }

    /**
     * Récompense le joueur pour un kill avec système de combo
     * Garantit toujours un gain positif de gemmes
     */
    public void addEnnemiAbattu() {
        // Sécurité contre les streaks négatifs
        this.killStreak = Math.max(0, this.killStreak) + 1;
        this.nbrEnnemiAbattu++;
        
        // Calcul sécurisé des gemmes
        int gemmesGagnees = calculerGainCombo();
        this.nbGemmes += gemmesGagnees;
        
        System.out.printf("%s: Kill #%d (Streak x%d) -> +%d gemmes (Total: %d)%n",
            this.nom, nbrEnnemiAbattu, killStreak, gemmesGagnees, nbGemmes);
    }

    /**
     * Calcule le gain en gemmes avec protections contre :
     * - Les valeurs négatives
     * - L'overflow numérique
     */
    private int calculerGainCombo() {
        // Limite le streak pour éviter des gains trop importants
        int effectiveStreak = Math.min(this.killStreak, MAX_KILL_STREAK);
        
        // Calcul de base garanti positif
        double rawGain = GEM_PER_KILL * Math.pow(COMBO_MULTIPLIER, effectiveStreak - 1);
        
        // Protection contre l'arrondi à zéro
        return Math.max(1, (int) Math.round(rawGain));
    }

    public void resetKillStreak() {
        this.killStreak = 0;
    }

    private Set<String> unlockedTalents = new HashSet<>();

    /**
     * Débloque un talent si le joueur a assez de gemmes
     */
    public boolean unlockTalent(Talent talent) {
        if (nbGemmes >= talent.getCost()) {
            nbGemmes -= talent.getCost();
            talents.add(talent);
            applyTalentToUnits(talent);
            unlockedTalents.add(talent.getName());

            return true;
        }
        return false;
    }

    /**
     * Applique les bonus d'un talent à toutes les unités concernées du joueur
     */
    public void applyTalentToUnits(Talent talent) {
        for (Unite unite : unites) {
            if (unite.getRaceUnite().getNomRace().equalsIgnoreCase(talent.getRace())) {
                unite.applyBonus(
                    talent.getAtkBonus(),
                    talent.getPvBonus(),
                    talent.getMovBonus()
                );
            }
        }
    }

    private Set<String> unlockedClasses = new HashSet<>();

    public boolean unlockClass(String className) {
        if (nbGemmes >= server.creerClasseParType(className).getCout() && !unlockedClasses.contains(className)) {
            unlockedClasses.add(className);
            return true;
        }
        return false;
    }

    public Set<String> getUnlockedClasses() {
        return unlockedClasses;
    }

    public boolean isClassUnlocked(String className) {
        return unlockedClasses.contains(className);
    }

    public Set<String> getUnlockedTalents() {
        return unlockedTalents;
    }

    

    public String getName() {
        return nom;
    }

    public int getNbGemmes() {
        return nbGemmes;
    }
    public void setNbGemmes(int nbGemmes) {
        this.nbGemmes = nbGemmes;
    }


    public void calculerGemmesDuTour() {
        // 1 gemme de base + 1 par village conquis
        this.nbGemmes += 1 + this.villagesConquis.size();
    }

    // Construire Unité
    public boolean canBuildUnite(int price){
        return this.nbGemmes >= price;
    }

    // Méthode pour ajouter une unité au joueur
    public void ajouterUnite(Unite unite) {
        this.unites.add(unite);
        // Appliquer tous les talents correspondants à la race de l'unité
        for (Talent talent : talents) {
            if (unite.getRaceUnite().getNomRace().equalsIgnoreCase(talent.getRace())) {
                unite.applyBonus(
                    talent.getAtkBonus(),
                    talent.getPvBonus(),
                    talent.getMovBonus()
                );
            }
        }
    }

    /**
     * supprimer une unité dans la liste
     * @param unite
     */
    public void removeUnite(Unite unite) {
        unites.remove(unite);
        if(!unites.contains(unite)){
            System.out.println("L'unite n'existe pas");
        }
    }

    /**
     * Connecter avec le serveur pour faire l'action de recrutement d'une unité
     * passer à la méthode playerRecruitingUnit au GameController
     * @param race
     * @param coordonnees
     */
    public void recruitUnit(String race, String classe, Coordonnees coordonnees, int cout){
        server.playerRecruitingUnit(race, classe, coordonnees, this, cout);
    }

    /**
     * Envoyer la commande d'attaquer au GameController
     * @param currentUnit
     * @param targetUnit
     */
    public void sendAttackCommand(Unite currentUnit, Unite targetUnit){
        /*Vérification que targetUnit est adverse */
        if(currentUnit.getProprietaire() != targetUnit.getProprietaire()){
            server.receiveAttackCommand(currentUnit, targetUnit);
        }
    }

    /**
     * Vérifie si toutes les unités ont épuisé leurs points de mouvement.
     * Si c'est le cas, réinitialise les points de mouvement de toutes les unités.
     */
    public boolean checkAndResetMovements() {
        boolean allUnitsOutOfMov = true;
        for (int i = 0; i < unites.size(); i++) {
            if (unites.get(i).getMov() > 0) {
                allUnitsOutOfMov = false;
                break;
            }else{
                allUnitsOutOfMov = true;
            }
        }
        if (allUnitsOutOfMov) {
            for (int i = 0; i < unites.size(); i++) {
                unites.get(i).resetMov();
            }
            System.out.println("Tous les points de mouvement ont été réinitialisés."); // Debug
        }

        return allUnitsOutOfMov;
    }

    // Méthode pour conquérir un village
    public void conquerirVillage(Village village) {
        village.setConquerant(this); // Le joueur devient le conquérant du village
        this.villagesConquis.add(village);
    }

    // Méthode pour vérifier si le joueur a conquis tous les villages
    public boolean aTousLesVillages(Set<Village> tousLesVillages) {
        return this.villagesConquis.containsAll(tousLesVillages);
    }




    // Getters
    public String getNom() {
        return nom;
    }
    public List<Talent> getTalents() {
        return talents;
    }

    public Color getCouleur() {
        return couleur;
    }

    public List<Unite> getUnites() {
        return unites;
    }

    public Set<Village> getVillagesConquis() {
        return villagesConquis;
    }

    public int getNbrEnnemiAbattu(){
        return this.nbrEnnemiAbattu;
    }



    /*Effets secondaires */
    // Méthode à ajouter
    public void traiterEffetsUnites(Ecran ecran) {
        for(Unite unite : unites) {
            unite.traiterEffetsPersistants(ecran);
        }
    }
}