package view;

import java.awt.*;
import java.awt.event.ActionEvent;

import javax.swing.*;

import controller.GameController;
import model.sound.AudioPlayer;

import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.HierarchyEvent;

//Vue du menu principal
//Herite de AbstractMenuView pour le syle des boutons et le fond 
//affiche Jouer options et quitter
public class HomeView extends AbstractMenuView {

    // Boutons du menu principal
    private JButton guideButton;
    private JButton playButton;
    private JButton settingsButton;
    private JButton exitButton;

    private JLabel pierreLabel;

    private ImageIcon questionIcon;
    private ImageIcon etonneIcon;

    public HomeView() {
        super();
        setLayout(new BorderLayout());

        // Image de fond
        setBackgroundImage("ressources/data/images/bg/menu_fenetre.png");

        // Lance la musique si elle est activée
        if (GameSettings.isMusicEnabled()) {
            AudioPlayer.setMusicIfEnabled("ressources/sons/musics/MenuWesnoth.wav");
        }

        // === PANEL DES BOUTONS ===
        JPanel buttonPanel = new JPanel(new GridLayout(5, 1, 0, 0));

        buttonPanel.setOpaque(false);

        // Création des boutons
        guideButton = new JButton("Guide");
        playButton = new JButton("Jouer");
        settingsButton = new JButton("Options");
        exitButton = new JButton("Quitter");

        // Stylisation
        styleWoodButton(guideButton);
        styleWoodButton(playButton);
        styleWoodButton(settingsButton);
        styleWoodButton(exitButton);

        // Pas de focus clavier
        guideButton.setFocusable(false);
        playButton.setFocusable(false);
        settingsButton.setFocusable(false);
        exitButton.setFocusable(false);

        // Ajout dans le panel
        buttonPanel.add(guideButton);
        buttonPanel.add(playButton);
        buttonPanel.add(settingsButton);
        buttonPanel.add(exitButton);

        // Panel centré
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);

        JPanel verticalBox = new JPanel(new GridBagLayout());
        verticalBox.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.SOUTH;
        gbc.weighty = 1;

        // 👉 Décalage vers le bas :
        gbc.insets = new Insets(530, 0, 0, 0);

        verticalBox.add(buttonPanel, gbc);
        centerPanel.add(verticalBox, BorderLayout.CENTER);

        // Permet de remplir toute la surface
        centerPanel.setAlignmentX(0.5f);
        centerPanel.setAlignmentY(0.5f);

        // Ajout au layout
        add(centerPanel, BorderLayout.CENTER);

        // === SPRITE DU NAIN ===
        questionIcon = resizeIcon("ressources/data/images/ui/PierreQuestion.png", 120, 120);
        etonneIcon = resizeIcon("ressources/data/images/ui/PierreEtonne.png", 120, 120);
        pierreLabel = new JLabel(questionIcon); // 🟢 on initialise correctement le JLabel ici

        // Panel du haut pour afficher le nain
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(pierreLabel, BorderLayout.EAST);
        topPanel.setAlignmentX(1f);
        topPanel.setAlignmentY(0f);
        add(topPanel, BorderLayout.NORTH);

        // === RACCOURCIS CLAVIER ===

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ENTER"), "startGame");
        getActionMap().put("startGame", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                playButton.doClick();
            }
        });

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("SPACE"), "showOptions");
        getActionMap().put("showOptions", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                settingsButton.doClick();
            }
        });

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "exitGame");
        getActionMap().put("exitGame", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("G"), "openGuide");
        getActionMap().put("openGuide", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                guideButton.doClick();
            }
        });
    }

    // A l'aide de Gamecontroller, on assigne les actions aux boutons
    public void setGameController(GameController gameController) {
        guideButton.addActionListener(e -> {
            gameController.getMainApp().afficherVue("Tutorial");
        });
        playButton.addActionListener(e -> {
            gameController.getMainApp().afficherVue("CampagneSettings");
        });

        exitButton.addActionListener(e -> System.exit(0));
        settingsButton.addActionListener(e -> gameController.showSettings());

        pierreLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                pierreLabel.setIcon(etonneIcon);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                pierreLabel.setIcon(questionIcon);
            }

            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                pierreLabel.setIcon(questionIcon);
                gameController.getMainApp().afficherVue("PierreInfo");
            }
        });
    }

    // Getters
    public JButton getPlayButton() {
        return playButton;
    }

    public JButton getExitButton() {
        return exitButton;
    }

    public JButton getGuideButton() {
        return guideButton;
    }

    public JButton getSettingsButton() {
        return settingsButton;
    }
}
