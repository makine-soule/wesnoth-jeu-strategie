package controller;

import model.entities.Ecran;
import model.entities.Joueur;
import model.entities.Village;
import model.entities.unites.Unite;
import model.entities.unites.classes.Brise_Fer;
import view.BannerPanel;
import view.GameView;
import model.entities.Case;
import model.entities.Coordonnees;
import model.entities.Terrain;

import java.util.ArrayList;
import java.util.List;


public class GameLogic {
    private Ecran ecran;
    private GameController gameController;
    /*Pour actualiser l'affichage après déplacement de l'unité*/
    private GameView gameView;

    public GameLogic(Ecran ecran, GameController gameController, GameView gameView) {
        this.ecran = ecran;
        this.gameView = gameView;
        this.gameController = gameController;
    }


    /**
     * Vérifie si une case est menacée par au moins deux unités d'un même joueur.
     * Une case est considérée comme menacée si elle est dans la zone de déplacement
     * d'au moins deux unités du joueur spécifié.
     *
     * @param coords Les coordonnées de la case à vérifier.
     * @param joueur Le joueur dont les unités sont susceptibles de menacer la case.
     * @return true si la case est menacée par au moins deux unités du joueur, false sinon.
     */

    public boolean estCaseMenaceeParDeuxUnites(Coordonnees coords, Joueur joueur) {
        int count = 0;

        for (Unite unite : joueur.getUnites()) {
            List<Coordonnees> accessibleCells = unite.getAccessibleCells(ecran);
            if (accessibleCells.contains(coords)) {
                count++;
                if (count >= 2) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Vérifie si une unité est en zone de conflit.
     * Une unité est en zone de conflit si elle se trouve sur une case menacée par
     * au moins deux unités d'un autre joueur.
     *
     * @param unite L'unité à vérifier.
     * @return true si l'unité est en zone de conflit, false sinon.
     */

    public boolean estEnZoneDeConflit(Unite unite) {
       Coordonnees coords = unite.getCoordonnees();
       Joueur joueurAdverse = unite.getProprietaire();

       for (Joueur joueur : ecran.getJoueurs()) {
           if (!joueur.equals(joueurAdverse)) {
               if (estCaseMenaceeParDeuxUnites(coords, joueur)) {
                    return true;
               }
           }
       }

       return false;
   }

   /* Gère les conséquences d'une unité en zone de conflit.
   * Si l'unité est en zone de conflit, ses points de mouvement sont bloqués.
   * Si l'unité n'est plus en zone de conflit, ses points de mouvement sont rétablis
   * à leur valeur précédente.
   *
   * @param unite L'unité à gérer.
   */

    public void gererZoneDeConflit(Unite unite) {
        if (estEnZoneDeConflit(unite)) {
            // Sauvegarder les points de mouvement actuels avant de les restreindre
            if (unite.getMov() > 0) {
                unite.setPrevMovPoints(unite.getMov());
            }
    
            // Bloquer les mouvements de l'unité
            unite.setMov(0);
            gameView.showBanner("L'unité " + unite.getNom() + " est en zone de conflit et ne peut pas se déplacer !", BannerPanel.BannerType.DANGER, 2500);
            System.out.println("L'unité " + unite.getClass().getSimpleName() + " est en zone de conflit et ne peut pas se déplacer !");
        } else {
            // Rétablir les mouvements si l'unité n'est plus en zone de conflit
            unite.setMov(unite.getPrevMovPoints());
            gameView.showBanner("L'unité " + unite.getNom() + " n'est plus en zone de conflit. Ses mouvements sont rétablis !", BannerPanel.BannerType.INFO, 2000);
            System.out.println("L'unité " + unite.getClass().getSimpleName() + " n'est plus en zone de conflit. Ses mouvements sont rétablis !");
        }
    }

    /**
     * Retourne toutes les cases adjacentes à une unité donnée.
     *
     * @param unite L'unité pour laquelle calculer les cases adjacentes.
     * @return Une liste des coordonnées des cases adjacentes.
     */
    public List<Coordonnees> getAdjacentCells(Unite unite) {
        List<Coordonnees> adjacentCells = new ArrayList<>();
        int x = unite.getCoordonnees().getCordX();
        int y = unite.getCoordonnees().getCordY();

        // Ajouter les 8 cases adjacentes + la case actuelle
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                int newX = x + dx;
                int newY = y + dy;

                // Vérifier que la case est dans les limites de l'écran
                if (newX >= 0 && newX < ecran.getLargeur() && newY >= 0 && newY < ecran.getHauteur()) {
                    adjacentCells.add(new Coordonnees(newX, newY));
                }
            }
        }

        return adjacentCells;
    }

    public List<Coordonnees> setZoneInfluence(Village village) {
        List<Coordonnees> zoneInfluence = new ArrayList<>();
        Coordonnees villageCoords = village.getCoordonnees();
        int villageX = villageCoords.getCordX();
        int villageY = villageCoords.getCordY();
    
        // Définir les limites de la zone d'influence (4 cases dans chaque direction)
        int minX = Math.max(0, villageX - 2); // Ne pas dépasser le bord gauche de l'écran
        int maxX = Math.min(ecran.getLargeur() - 1, villageX + 2); // Ne pas dépasser le bord droit
        int minY = Math.max(0, villageY - 2); // Ne pas dépasser le bord supérieur
        int maxY = Math.min(ecran.getHauteur() - 1, villageY + 2); // Ne pas dépasser le bord inférieur

        // Parcourir toutes les cases dans la zone d'influence
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                zoneInfluence.add(new Coordonnees(x, y));
            }
        }

        village.setZoneInfluence(zoneInfluence);
    
        return zoneInfluence;
    }
    /**
    * Vérifie si toutes les unités ont épuisé leurs points de mouvement.
    * Si c'est le cas, réinitialise les points de mouvement de toutes les unités.
    */
    public void checkAndResetMovements() {
        boolean allUnitsExhausted = true;

    // Parcourir toutes les cases de l'écran pour trouver les unités
        for (int y = 0; y < ecran.getHauteur(); y++) {
            for (int x = 0; x < ecran.getLargeur(); x++) {
                Case currentCase = ecran.getCase(x, y);
                if (currentCase != null && currentCase.getObjet() instanceof Unite) {
                    Unite unite = (Unite) currentCase.getObjet();
                    if (unite.getMov() > 0) {
                        // Si au moins une unité a encore des points de mouvement, on ne réinitialise pas
                        allUnitsExhausted = false;
                        break;
                    }
                }
            }
            if (!allUnitsExhausted) {
                break;
            }
        }

        // Si toutes les unités ont épuisé leurs points de mouvement, on les réinitialise
        if (allUnitsExhausted) {
            for (int y = 0; y < ecran.getHauteur(); y++) {
                for (int x = 0; x < ecran.getLargeur(); x++) {
                    Case currentCase = ecran.getCase(x, y);
                    if (currentCase != null && currentCase.getObjet() instanceof Unite) {
                        Unite unite = (Unite) currentCase.getObjet();
                        unite.resetMov(); // Réinitialiser les points de mouvement de l'unité
                    }
                }
            }
            gameView.showBanner("Tous les points de mouvement ont été réinitialisés.", BannerPanel.BannerType.INFO, 2000);
        }
    }

    /**
     * Déplace une unité sur la carte à la position (x, y). 
     * Vérifie si la case cible se trouve dans la zone d'influence d'un village capturé par un autre joueur.
     * Si c'est le cas, le mouvement de l'unité est restreint.
     *
     * @param unite L'unité à déplacer.
     * @param x     La coordonnée X de la case cible.
     * @param y     La coordonnée Y de la case cible.
     * @throws IllegalArgumentException Si la case cible est hors des limites de la carte ou déjà occupée.
     * @throws IllegalStateException    Si l'unité n'a plus de points de mouvement disponibles.
     */

    public void moveUnite(Unite unite, int x, int y) {
    // Vérifier si l'unité est en zone de conflit
    if (estEnZoneDeConflit(unite)) {
        System.out.println("L'unité " + unite.getClass().getSimpleName() + " est en zone de conflit et ne peut pas se déplacer !");
        gameView.showBanner(unite.getNom() + " ne peut avancer que d'une case dans la zone ennemie !", BannerPanel.BannerType.WARNING, 2000);
        return; // Bloquer le déplacement
    }

    // Calculer la distance entre la position actuelle et la destination
    int oldX = unite.getCoordonnees().getCordX();
    int oldY = unite.getCoordonnees().getCordY();
    
    // Calcul de la distance
    int distance = Math.abs(x - oldX) + Math.abs(y - oldY);

    // Décrémente les points de mouvement en fonction de la distance
    if(ecran.getCase(unite.getCoordonnees().getCordX(), unite.getCoordonnees().getCordY()).getTerrain().getType() == "Eau"){
        distance *= 2;
    }

    // Vérification des points de mouvement
    if (unite.getMov() < distance) {
        gameView.showBanner("L'unité " + unite.getNom() + " n'a pas assez de points de mouvement.", BannerPanel.BannerType.DANGER, 2000);
        throw new IllegalStateException("L'unité n'a pas assez de points de mouvement pour atteindre cette destination !");
    }

    // Vérifier si la case cible est dans la zone d'influence d'un village capturé
    Case targetCase = ecran.getCase(x, y);
    if (targetCase.getObjet() == null) {
        for (Village village : ecran.getAllVillages()) {
            if (village.getConquerant() != null && !village.getConquerant().equals(unite.getProprietaire())) {
                List<Coordonnees> zoneInfluence = village.getZoneInfluence();
                // Restriction de mouvement dans zoneInfluence adverse
                if (zoneInfluence.contains(new Coordonnees(x, y))) {
                    unite.setMov(1); // Restreindre le mouvement dans la zone d'influence
                }
            }
        }
        unite.setMov(unite.getMov() - distance);

        // Déplacer l'unité
        unite.move(new Coordonnees(x, y));

        Terrain terrainDestination = ecran.getCase(x, y).getTerrain();
        Case caseDestination = new Case(terrainDestination);
        caseDestination.setObjet(unite);

        Terrain terrainDepart = ecran.getCase(oldX, oldY).getTerrain();
        ecran.setCase(x, y, caseDestination);
        ecran.setCase(oldX, oldY, new Case(terrainDepart));
    }
}


    /**
     * Vérifie l'état du jeu pour toutes les unités.
    */
    public void verifierEtatDuJeu() {
        for (Joueur joueur : ecran.getJoueurs()) {
            for (Unite unite : joueur.getUnites()) {
                gererZoneDeConflit(unite);
            }
        }
    }

    /**
     * Tente de capturer un village pour le joueur propriétaire de l'unité.
     * La capture est impossible si une unité adverse est présente dans la zone d'influence du village.
     *
     * @param unite   L'unité qui tente de capturer le village.
     * @param village Le village à capturer.
     * @param x       La coordonnée X du village.
     * @param y       La coordonnée Y du village.
     * @param ecran   L'écran de jeu contenant les informations sur les cases et les villages.
    */
    public void capturerVillage(Unite unite, Village village, int x, int y, Ecran ecran) {
        // Si village a une défense > 0, il faut d'abord l'attaquer
        if (village.getDefense() > 0) {
            /*Verification si l'unité peut encore attaqué */
            if(!unite.getalreadyAttack()){
                int degats;
                /*Plus de dégâts si l'unité est de classe BriseFer */
                if(unite.getClasseUnite() instanceof Brise_Fer){
                    degats =  (int)Math.ceil(unite.getAtk() * 0.5);
                }
                else{
                degats =  (int)Math.ceil(unite.getAtk() * 0.2);
                }
                village.reduireDefense(degats);
                
                System.out.println("Attaque du village! Défense restante: " + village.getDefense());
                if (village.getDefense() > 0) {
                    return; // Le village résiste encore
                }
                else{
                    village.setDefense(0);
                }
            }

        }

        Joueur joueur = unite.getProprietaire();
        Joueur ancienProprietaire = village.getConquerant();    
        /*On ajoute au champ du village la race conquerante */
        village.setRaceUniteConquerante(unite.getRaceUnite());
        // Vérifier si une unité du joueur est dans la zone d'influence
        List<Coordonnees> zoneInfluence = setZoneInfluence(village);
        boolean canCapture = true;
    
        /*Verification si l'unité du joueur propriétaire est dans la zone d'influence */
        for (Coordonnees coords : zoneInfluence) {
            Case caseInfluence = ecran.getCase(coords.getCordX(), coords.getCordY());
            if (caseInfluence != null && caseInfluence.getObjet() instanceof Unite) {
                Unite uniteInfluence = (Unite) caseInfluence.getObjet();
                if (uniteInfluence.getProprietaire().equals(ancienProprietaire)) {
                    canCapture = false;
                    break;
                }
            }
        }
    
        if (canCapture) {
            if (ancienProprietaire != null) {
                ancienProprietaire.getVillagesConquis().remove(village);
            }
    
            joueur.getVillagesConquis().add(village);
            village.setConquerant(joueur);

            gameView.showBanner(joueur.getName() + " a capturé le village !", BannerPanel.BannerType.INFO, 2500);
    
            if (joueur.aTousLesVillages(ecran.getAllVillages())) {
                gameView.showBanner("🎉 " + joueur.getName() + " remporte la partie !", BannerPanel.BannerType.INFO, 3000);
                Joueur winner = joueur;
                List<Joueur> allPlayers = gameController.getPlayerList();
                gameView.afficherEcranVictoire(winner, allPlayers);
            }
        }
    }

    /**
     * Gère le combat entre deux unités et les récompenses associées
     * @param attaquant L'unité qui attaque
     * @param cible L'unité cible
     */
    public void gererCombatAvecRecompenses(Unite attaquant, Unite cible) {
        // Sauvegarde des HP initiaux
        int hpCibleInitial = cible.getHp();
        int hpAttaquantInitial = attaquant.getHp();
        
        // Exécution de l'attaque
        calculateAttack(attaquant, cible);
        
        // Vérification des kills et récompenses
        if (cible.getHp() <= 0 && hpCibleInitial > 0) {
            recompenserKill(attaquant.getProprietaire());
        }
        
        if (attaquant.getHp() <= 0 && hpAttaquantInitial > 0) {
            recompenserKill(cible.getProprietaire());
        }
    }

    /**
     * Qui permet de récompenser le Joueur en gemme par rapport à son nombre de kill
     * @param joueur
     */
    private void recompenserKill(Joueur joueur) {
        joueur.addEnnemiAbattu();
    }

    private void calculateAttack(Unite attaquant, Unite cible) {
        attaquant.getClasseUnite().attaqueClasse(ecran, attaquant, cible, false);
        System.out.println(attaquant.getNom() + " attaque " + cible.getNom());
        
        if(cible.getAttackRangeCells(ecran).contains(attaquant.getCoordonnees())) {
            cible.getClasseUnite().attaqueClasse(ecran, cible, attaquant, true);
            System.out.println(cible.getNom() + " contre-attaque " + attaquant.getNom());
        }
    }
}