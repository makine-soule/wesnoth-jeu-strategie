package view;

import java.awt.*;
import javax.swing.*;

/**
 * Conteneur principal organisant la disposition des composants du jeu
 * @responsibility Gérer le layout global de l'interface de jeu
 * @layout BorderLayout avec 3 zones principales
 */
public class MainGameLayout extends JPanel {
    private GameMapPanel gameMapPanel;
    private MiniMapPanel miniMapPanel;
    private InfoHeaderPanel infoHeaderPanel;
    private SidePanel sidePanel;
    

    /**
     * Constructeur initialisant la structure de l'interface
     * @param gameView La vue parente du jeu
     * @organization 1. Header (Nord) 2. Carte (Centre) 3. SidePanel (Est)
     * @dimensions Header: 60px, SidePanel: 250px
     */
    public MainGameLayout(GameView gameView) {
        setLayout(new BorderLayout());
        
        // Header (60px de haut)
        infoHeaderPanel = new InfoHeaderPanel(gameView);
        infoHeaderPanel.setPreferredSize(new Dimension(getWidth(), 60));
        add(infoHeaderPanel, BorderLayout.NORTH);
        
        // Carte principale (prend tout l'espace restant)
        gameMapPanel = new GameMapPanel(gameView);
        add(gameMapPanel, BorderLayout.CENTER);
        
        // SidePanel (250px de large)
        sidePanel = new SidePanel(gameView);
        sidePanel.setPreferredSize(new Dimension(250, getHeight()));
        add(sidePanel, BorderLayout.EAST);
    }

    // Méthodes d'accès aux composants
    public GameMapPanel getGameMapPanel() { return gameMapPanel; }
    // public MiniMapPanel getMiniMapPanel() { return miniMapPanel; }
    public InfoHeaderPanel getInfoHeaderPanel() { return infoHeaderPanel; }
    public SidePanel getSidePanel() { return sidePanel; }
}