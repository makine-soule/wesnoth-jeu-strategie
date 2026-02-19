package view;

import controller.GameController;
import controller.GameLogic;
import main.MainApplication;

import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.util.List;

import javax.swing.*;

import model.entities.Ecran;
import model.entities.Joueur;
import model.entities.Village;
import model.entities.unites.Unite;
import model.entities.unites.classes.Brise_Fer;
import model.entities.unites.races.Elfe;

/**
 * Classe principale de la vue du jeu, gère l'affichage global.
 */
public class GameView extends JPanel {
    private GameMapPanel gameMapPanel;
    private SidePanel sidePanel;
    private GameController gameController;
    private boolean attackAllowed, healAllowed;
    private InfoHeaderPanel infoHeaderPanel;
    private Village selectedVillage;
    private Ecran ecran;
    private MainGameLayout mainGameLayout;
    private TalentTreeWindow talentTreeWindow;
    private boolean musicAlreadyPlayed = false;
    private boolean fenetreConstructionOuverte = false;


    private MainApplication mainApplication;

    public GameView(MainApplication mainApplication) {
        this.setLayout(new BorderLayout());

        this.mainApplication = mainApplication;

        // Initialisation du layout principal
        mainGameLayout = new MainGameLayout(this);
        add(mainGameLayout, BorderLayout.CENTER);

        // Récupération des références aux composants
        gameMapPanel = mainGameLayout.getGameMapPanel();
        sidePanel = mainGameLayout.getSidePanel();
        infoHeaderPanel = mainGameLayout.getInfoHeaderPanel();

        // Configuration des listeners
        setupButtonListeners();

        // Initialisation des données du joueur si le contrôleur est déjà disponible
        if (gameController != null) {
            initializePlayerData();
        }

        this.addHierarchyListener((HierarchyEvent e) -> {
            boolean showing = (e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && this.isShowing();
            if (showing && GameSettings.isMusicEnabled() && !musicAlreadyPlayed) {
                model.sound.AudioPlayer.setMusicIfEnabled("ressources/sons/musics/Combat.wav"); // Musique de jeu
                musicAlreadyPlayed = true;
            }
        });

    }

    public void showBanner(String msg, BannerPanel.BannerType type, int durationMs) {
        mainApplication.showFloatingBanner(msg, type, durationMs);
    }

    public InfoHeaderPanel getInfoHeaderPanel() {
        return this.infoHeaderPanel;
    }

    public GameController getGameController() {
        return gameController;
    }

    public void afficherFenetreConstruire(Village village, Ecran ecran) {
        if (fenetreConstructionOuverte) {
            return; // Empêche l'ouverture d'une autre fenêtre
        }
        fenetreConstructionOuverte = true;
    
        FenetreModale modal = new FenetreModale(village, gameController.getPlayer(), gameMapPanel, ecran, gameController);
        
        modal.setLocationRelativeTo(this);
        
        // Lors de la fermeture, remettre le flag à false
        modal.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                fenetreConstructionOuverte = false;
            }
    
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                fenetreConstructionOuverte = false;
            }
        });
    
    }
    
    

    private void setupButtonListeners() {
        sidePanel.getBuildUnitLabel().addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                ouvrirFenetreModale();
            }
        });

        sidePanel.getTalentTreeLabel().addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                openTalentTree();
            }
        });
    }

    public void openTalentTree() {
        if (gameController != null && gameController.getPlayer() != null) {
            if (talentTreeWindow == null || !talentTreeWindow.isDisplayable()) {
                talentTreeWindow = new TalentTreeWindow(gameController.getPlayer());
                talentTreeWindow.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

                // ← ici on centre sur gameMapPanel
                talentTreeWindow.setLocationRelativeTo(gameMapPanel);

                talentTreeWindow.setVisible(true);
            } else {
                talentTreeWindow.toFront();
                talentTreeWindow.requestFocus();
            }
        }
    }

    public void detachListeners() {
        if (gameMapPanel != null) {
            gameMapPanel.stopUnitStateCheckingTimer();
        }
    }

    public void afficherEcranVictoire(Joueur winner, List<Joueur> allPlayers) {
        VictoryView victoryView = new VictoryView(winner, allPlayers, this::returnToMainMenu);
        mainApplication.getMainPanel().add(victoryView, "Victory");
        mainApplication.getCardLayout().show(mainApplication.getMainPanel(), "Victory");
    }

    /*
     * Qui s'occupe d'appeler la méthode pour arrêter tous les listeners et effectue
     * une redirection vers l'accueil
     */
    public void returnToMainMenu() {
        gameMapPanel.stopUnitStateCheckingTimer();

        SwingUtilities.invokeLater(() -> {
            if (gameController != null) {
                gameController.endGame();
            }
        });

        // Stop musique du jeu
        model.sound.AudioPlayer.stopMusic();
        musicAlreadyPlayed = false;

        // Rejouer la musique du menu
        if (GameSettings.isMusicEnabled()) {
            model.sound.AudioPlayer.setMusicIfEnabled("ressources/sons/musics/MenuWesnoth.wav");
        }

        MainApplication mainApplication = (MainApplication) SwingUtilities.getWindowAncestor(this);
        if (mainApplication != null) {
            mainApplication.getCardLayout().show(mainApplication.getMainPanel(), "Home");
        }

        resetGameView();
        System.out.println("Retour à la vue principale avec la nouvelle instance de MainApplication.");
    }

    private void resetGameView() {
        // Réinitialiser l'état des panels
        gameMapPanel.reset();
        sidePanel.reset();
        mainGameLayout.getInfoHeaderPanel().reset(); // Réinitialiser InfoHeaderPanel

        // Optionnel : Mettre à jour les informations du joueur si nécessaire
        refreshPlayerInfo();

        /* On reset le temps écoulé */
        infoHeaderPanel.reset();

        // S'assurer que la vue se redessine correctement
        revalidate();
        repaint();
    }

    public void setGameLogic(GameLogic gameLogic) {
        this.gameMapPanel.setGameLogic(gameLogic);
    }

    // Méthode pour mise à jour forcé InfoHeaderPanel
    public void refreshPlayerInfo() {
        if (gameController != null) {
            Joueur currentPlayer = gameController.getPlayer();
            int currentTurn = gameController.getTurnNumber();

            // Mise à jour non-bloquante dans l'EDT
            SwingUtilities.invokeLater(() -> {
                mainGameLayout.getInfoHeaderPanel().updatePlayerInfo(currentPlayer, currentTurn);
            });
        }
    }

    // Déselectionner Unités anciennement sélectionner
    public void deselectionnerCarte() {
        gameMapPanel.deselectionnerTout();
    }

    // Nouvelle méthode pour initialiser les données
    private void initializePlayerData() {
        Joueur currentPlayer = gameController.getPlayer();
        int currentTurn = gameController.getTurnNumber();

        // Mise à jour du header
        mainGameLayout.getInfoHeaderPanel().updatePlayerInfo(currentPlayer, currentTurn);

    }

    // Modifiez setGameController pour initialiser les données
    public void setGameController(GameController gameController) {
        this.gameController = gameController;
        this.gameMapPanel.setGameController(gameController);

        // Initialiser les données du joueur
        if (gameController != null) {
            initializePlayerData();
        }
    }

    public GameMapPanel getGameMapPanel() {
        return gameMapPanel;
    }

    public void setAttackAllowed(boolean aa) {
        this.attackAllowed = aa;
        attackEvent();
    }

    private void attackEvent() {
        if (attackAllowed) {
            Unite attaquant = gameMapPanel.getSelectedUnite();
            Unite cible = gameMapPanel.getTemporaryUnite();
            new FenetreModaleAttaque(
                    attaquant,
                    cible,
                    gameMapPanel,
                    ecran);
            /* Si unite encore en vie */
            if (cible.getHp() > 0) {
                afficherInfosUnite(cible);
            }
        }
    }

    public void setHealAllowed(boolean ha) {
        this.healAllowed = ha;
        healEvent();
    }

    private void healEvent() {
        if (healAllowed) {
            Unite soignant = gameMapPanel.getSelectedUnite();
            if (soignant.getRaceUnite() instanceof Elfe elfe) {
                System.out.println("\n\n" + "Soins restants ce tour: " + elfe.getSoinsRestants() + "\n\n");
            }
            Unite soigne = gameMapPanel.getTemporaryUnite();
            new FenetreModaleSoin(soignant, soigne, gameMapPanel, ecran);

            afficherInfosUnite(soigne);
        }
    }

    public void afficherInfosUnite(Unite unite) {
        if (unite != null) {
            sidePanel.setUniteSelectionnee(unite);
            sidePanel.setJoueurCourant(gameController.getPlayer());
            sidePanel.updateUnitInfo(unite);
        }
        refreshPlayerInfo(); // Mise à jour supplémentaire
    }

    public void afficherBoutonConstruire(Village village, Ecran ecran) {
        this.selectedVillage = village;
        this.ecran = ecran;
        sidePanel.setBuildUnitLabelVisible(true);
    }

    public void desafficherBoutonConstruire() {
        this.selectedVillage = null;
        sidePanel.setBuildUnitLabelVisible(false);
    }

    public void afficherInfosVillage(Village village) {
        // Si tu veux que ça désélectionne l'unité ou autre, fais-le ici
        sidePanel.afficherDefenseVillage(village.getDefense(), village.getMaxDefense());
    }

    public void masquerInfoVillage() {
        sidePanel.masquerDefenseVillage();
    }

    private void ouvrirFenetreModale() {
        if (selectedVillage != null && gameController != null) {
            new FenetreModale(
                selectedVillage, 
                gameController.getPlayer(), 
                gameMapPanel, 
                ecran,
                gameController
            );
        }
    }

    // Méthode pour mettre à jour les infos du joueur dans la header bar
    public void updatePlayerInfo() {
        if (gameController != null && gameController.getPlayer() != null) {
            mainGameLayout.getInfoHeaderPanel().updatePlayerInfo(
                    gameController.getPlayer(),
                    gameController.getTurnNumber());
        }
    }

    public void afficherFenetreDefenseVillage(Unite unite, Village village) {
        /* verification si l'unité à encore des points de défense pour le village */
        if (unite.getClasseUnite() instanceof Brise_Fer) {
            Brise_Fer current_unit = (Brise_Fer) unite.getClasseUnite();
            Joueur current_player = unite.getProprietaire();
            if (current_unit.getVillageReinforceActionsThisTurn() < current_player.getVillagesConquis().size()) {
                new FenetreModaleDefense(unite, village, gameMapPanel).setVisible(true);
            }
        }
    }

    public GameMapPanel getEcranView() {
        return gameMapPanel;
    }

    public void setEcran(Ecran ecran) {
        if (ecran == null) {
            System.err.println(" L'écran passé à setEcran est null !");
            return;
        }
        this.ecran = ecran;

        if (gameMapPanel != null) {
            gameMapPanel.afficherEcranDeJeu(ecran); // OK
        } else {
            System.err.println(" gameMapPanel est null dans setEcran !");
        }

        refreshPlayerInfo(); // Mise à jour après changement d'écran
    }

    public SidePanel getSidePanel(){
        return this.sidePanel;
    }

}
