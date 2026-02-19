package controller;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import javax.swing.*;
import main.MainApplication;
import model.entities.Campagne;
import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.Joueur;
import model.entities.unites.*;
import model.entities.unites.classes.*;
import model.entities.unites.races.*;
import model.services.CampagneService;
import view.CampagneSettingsView;
import view.GameView;
import view.HomeView;
import view.InfoHeaderPanel;
import view.SettingsView;

/**
 * Ce class combine les autres classes de controlleur pour faire dérouler une
 * partie.
 * Il déroule une partie, calcule les inputs et commandes de joueurs, vérifier
 * la condition
 * de victoire et défaite.
 *
 * Autrement dit, c'est le class principal de controlleur.
 */
public class GameController {
    private CampagneService campagneService;
    private List<Joueur> playerList;
    private AttackCommandController AttackController;
    private Ecran ecran;
    private Campagne campagne;

    private boolean isWin;
    private int playerTurnIndex;
    private int turnNumber;

    private HomeView homeView;
    private CampagneSettingsView campagneSettingsView;
    private GameView gameView;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private GameLogic gameLogic;

    private MainApplication mainApp;

    /**
     * Il récupère les boutons de HomeView et leur ajoute des actions.
     * Il gère la logique métier et l'affichage.
     */
    public GameController(CardLayout cardLayout, JPanel mainPanel, HomeView homeView, CampagneSettingsView campagneSettingsView, GameView gameView, MainApplication mainApp) {
        this.cardLayout = cardLayout;
        this.mainPanel = mainPanel;
        this.gameView = gameView;
        this.mainApp = mainApp;
        this.playerList = new ArrayList<>();
        this.playerTurnIndex = 0;
        this.turnNumber = 0;
        this.campagneService = new CampagneService(this, ecran);
        this.AttackController = new AttackCommandController(ecran);
        this.homeView = homeView;
        this.campagneSettingsView = campagneSettingsView;

        this.campagneSettingsView.getValiderButton().addActionListener(e -> {
        if (!Objects.equals(campagneSettingsView.getTypeMap(), "")
                && campagneSettingsView.getIdTailleMap() != -1
                && campagneSettingsView.getNbJoueurs() != -1) {
                    campagneSettingsView.setMusicAlreadyPlayed(false);
            int idTailleMap = campagneSettingsView.getIdTailleMap();
            String typeMap = campagneSettingsView.getTypeMap();
            int nbJoueurs = campagneSettingsView.getNbJoueurs();
            this.playerList = initNbJoueurs(nbJoueurs);
            initEcran(idTailleMap, typeMap);
            startGame();
        } else {
            campagneSettingsView.afficherErreurStylisee("Veuillez sélectionner tous les paramètres");

            campagneSettingsView.reset();
        }
    });
    }

    public void setCampagneSettings(){
        cardLayout.show(this.mainPanel, "CampagneSettings");
    }

    public void initEcran(int idTailleMap, String typeMap){
        ArrayList<Joueur> joueurSet;
        joueurSet = new ArrayList<>(playerList);
        this.campagne = campagneService.genererCampagne(idTailleMap, typeMap, joueurSet);
        this.ecran = campagne.getEcran();
    }

    public void startGame() {
        if (campagne == null) {
            System.err.println("Erreur : Impossible de charger la campagne !");
            return;
        }

//        // Récupération et mise à jour des joueurs et de l'écran
//        this.ecran = campagne.getEcran(); // important !
//        for (Joueur joueur : campagne.getJoueurs()) {
//            System.out.println(joueur.getName() + " " + joueur.getNbGemmes() + " " + joueur.getUnites().size());
//        }
          //this.playerList = new ArrayList<>(campagne.getJoueurs()); // bien re-remplir playerList
          this.ecran.setJoueurs(new ArrayList<>(playerList)); // propager dans ecran

        // Initialisation logique de jeu
        gameLogic = new GameLogic(ecran, this, gameView);

        // Mise à jour de la vue
        gameView.setGameController(this);
        gameView.setGameLogic(gameLogic);
        gameView.setEcran(ecran);

        // On lance le temps écoulé
        gameView.getInfoHeaderPanel().startTimer();

        // Affichage
        cardLayout.show(mainPanel, "Game");
    }

    private ArrayList<Joueur> initNbJoueurs(int nbJoueurs) {
        ArrayList<Joueur> setJoueurs = new ArrayList<>();
        Color[] c = {
                Color.RED,
                Color.BLUE,
                Color.GREEN,
                Color.YELLOW,
                Color.ORANGE,
                Color.MAGENTA,
                Color.CYAN
        };
        for (int i = 0; i < nbJoueurs; i++) {
            // Création du joueur avec la couleur
            Joueur j = new Joueur("Joueur " + (i + 1), c[i], this);
            // Chargement des unités du joueur
            j.ajouterUnite(creerUniteParRaceEtClasse("Homme", "Chevalier", new Coordonnees(i+1, i+1), j));

            setJoueurs.add(j);
        }
        return setJoueurs;
    }

    public void addPlayerList(Joueur joueur) {
        playerList.add(joueur);
    }

    /**
     * Vérifier si l'une unité est morte ou pas. Si c'est le cas,
     * on supprime l'unité sur l'écran et dans la liste des unités de joueur
     */
    public void checkingUnitState() {
        for (int i = 0; i < ecran.getObjectList().size(); i++) {
            Unite unit = ecran.getObjectList().get(i);

            if (unit.getHp() <= 0) {
                ecran.getObjectList().remove(i);
                ecran.getCase(unit.getCoordonnees().getCordX(), unit.getCoordonnees().getCordY()).setObjet(null);
                unit.getProprietaire().removeUnite(unit);
                gameView.getEcranView().repaint();
                gameView.getEcranView().getAccessibleCells().clear();
                gameView.getEcranView().getAttackRangeCells().clear();
            }
        }
        turnControlling();
    }

    /**
     * Affiche les options du jeu (à implémenter plus tard).
     */
    public void showSettings() {
        // Stoppe la musique actuelle avant de passer à SettingsView
        model.sound.AudioPlayer.stopMusic();

        //Supprime l'ancienne vue Settings s'il y en a une
        for (Component comp : mainPanel.getComponents()) {
            if (comp instanceof SettingsView) {
                mainPanel.remove(comp);
            }
        }

        //Crée une nouvelle vue Settings avec son fond et sa musique associée
        SettingsView settingsView = new SettingsView(mainApp);
        mainPanel.add(settingsView, "Settings");

        //Affiche la vue des options
        cardLayout.show(mainPanel, "Settings");
    }

    /**
     * Recevoir le commande d'attaquer de joueur et le transmettre à
     * AttackCommandController
     *
     * @param currentUnit l'unité de joueur en courant
     * @param targetUnit  l'unité ennemie
     */
    public void receiveAttackCommand(Unite currentUnit, Unite targetUnit) {
        gameLogic.gererCombatAvecRecompenses(currentUnit, targetUnit);
        /* changement d'affichage si unité adverse et morte */
        if (targetUnit.getHp() <= 0) {
            gameView.setAttackAllowed(false);
            gameView.afficherInfosUnite(currentUnit);
        }
        /* affichage standard dans le cas où les deux unités sont mortes */
        else if (currentUnit.getHp() <= 0) {
            gameView.setAttackAllowed(false);
            gameView.afficherInfosUnite(null);
        } else {
            gameView.afficherInfosUnite(targetUnit); // Actualisation immédiate
        }
    }

    /**
     * @return le Player dans le tour actuel
     */
    public Joueur getPlayer() {
        return playerList.get(playerTurnIndex);
    }

    public List<Joueur> getPlayerList(){
        return playerList;
    }

    public int getTurnNumber() {
        return turnNumber;
    }

    /**
     * Contrôler le système de tour
     */
    public void turnControlling() {
        if (playerList.get(playerTurnIndex).checkAndResetMovements()) {
            // 1. Traitement des effets persistants du joueur courant avant changement de tour
            if (playerTurnIndex == playerList.size() - 1) {
                playerList.get(playerTurnIndex).traiterEffetsUnites(ecran);
            }

            // 2. Préparer à passer au joueur suivant
            this.playerTurnIndex++;

            // 3. Si on dépasse le dernier joueur, c’est la fin d’un round complet
            if (this.playerTurnIndex >= playerList.size()) {
                this.playerTurnIndex = 0;
                this.turnNumber++;
                ecran.setTurnNumber(turnNumber);

                // *** Gain de gemmes pour tous les joueurs ***
                for (Joueur joueur : playerList) {
                    joueur.calculerGemmesDuTour();
                    joueur.resetKillStreak(); // Reset de combo kill si prévu par tour complet
                }
            }

            // 4. Nouveau joueur actif
            Joueur currentPlayer = playerList.get(playerTurnIndex);

            // 5. Réinitialisations spécifiques à certaines races/classes
            List<Unite> unites = currentPlayer.getUnites();
            for (Unite u : unites) {
                if (u.getRaceUnite() instanceof Elfe elfe) {
                    int nbAllies = unites.size();
                    elfe.initialiserSoinTour(nbAllies);
                }

                if (u.getClasseUnite() instanceof Brise_Fer brise_Fer) {
                    brise_Fer.resetVillageReinforceActions();
                }

                u.setalreadyAttack(false); // Réautorise les attaques
            }

            // *** Debug et affichage console ***
            System.out.println("Tour " + turnNumber + " - Joueur: " + currentPlayer.getNom() +
                            " - Villages: " + currentPlayer.getVillagesConquis().size() +
                            " - Gemmes: " + currentPlayer.getNbGemmes());
        }
    }


    public void playerRecruitingUnit(String race, String classe, Coordonnees coord, Joueur owner, int cout) {
        Unite unite = creerUniteParRaceEtClasse(race, classe, coord, owner);
        owner.ajouterUnite(unite);
        owner.setNbGemmes(owner.getNbGemmes()-cout);
        ecran.getCase(coord.getCordX(), coord.getCordY()).setObjet(unite);
        ecran.addObjectList(unite);
    }

    private Unite creerUniteParRaceEtClasse(String race, String classe, Coordonnees coord, Joueur proprietaire) {
        Classe classeObj = creerClasseParType(classe);
        Race raceObj = creerRaceParType(race);

        return new Unite(classeObj, raceObj, coord, proprietaire);
    }

    private Race creerRaceParType(String race) {
        switch (race) {
            case "Elfe": return new Elfe();
            case "Homme": return new Homme();
            case "Kragmors": return new Kragmors();
            case "Nain": return new Nain();
            case "Orcs": return new Orcs();
            case "Shorguls": return new Shorguls();
            default:
                System.err.println("Race inconnue: " + race);
                return null;
        }
    }

    public Classe creerClasseParType(String classe) {
        switch (classe) {
            case "Archer": return new Archer();
            case "Berserker": return new Berserker();
            case "Briseur Rampart": return new Briseur_Rampart();
            case "Brise Fer": return new Brise_Fer();
            case "Cavalier": return new Cavalier();
            case "Chasseur Fantome": return new Chasseur_Fantome();
            case "Chevalier": return new Chevalier();
            case "Croisé": return new Croise();
            case "Destructeur Sauvage": return new Destructeur_Sauvage();
            case "Ingénieur guerre": return new Ingenieur_Guerre();
            case "Maitre Poison": return new Maitre_Poison();
            case "Paladin": return new Paladin();
            case "Seigneur Guerre": return new Seigneur_Guerre();
            case "Super Archer": return new Super_Archer();
            case "Super Cavalier": return new Super_Cavalier();
            case "Super Chevalier": return new Super_Chevalier();
            case "Tireur Delite": return new Tireur_Delite();
            case "Titan Explosif": return new Titan_Explosif();
            case "Tourmenteur Sanguinaire": return new Tourmenteur_Sanguinaire();
            default:
                System.err.println("Classe inconnue: " + classe);
                return null;
        }
    }

    public Joueur getPlayer(int index) {
        if (index >= 0 && index < playerList.size()) {
            return playerList.get(index);
        }
        return null;
    }


    public void endGame() {
        // 1. Arrêter toutes les opérations en cours
        if (gameView != null) {
            gameView.getEcranView().repaint();
        }

        // 2. Réinitialiser les données de jeu
        playerTurnIndex = 0;
        turnNumber = 0;
        campagne = null;
        campagneSettingsView.reset();
        ecran = new Ecran(0,0);

        gameView.getInfoHeaderPanel().reset();

        // 3. Nettoyer la logique du jeu
        if (gameLogic != null) {
            gameLogic = null;
        }

        System.out.println("Partie terminée et ressources nettoyées.");
    }

    public MainApplication getMainApp() {
        return this.mainApp;
    }

    public GameView getGameView() {
        return gameView;
    }


    public int getPlayerTurnIndex(){
        return playerTurnIndex;
    }

    public void setPlayerTurnIndex(int playerTurnIndex) {
        this.playerTurnIndex = playerTurnIndex;
    }

    public void setTurnNumber(int turnNumber) {
        this.turnNumber = turnNumber;
    }



}
