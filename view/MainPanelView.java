package view;

import controller.GameController;
import main.MainApplication;
import model.sound.AudioPlayer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.HierarchyEvent;
import java.io.File;

public class MainPanelView extends AbstractMenuView {

    private final JButton hostButton;
    private final JButton joinButton;
    private final JButton menuButton;

    private CardLayout cardLayout;
    private JPanel mainPanel;
    private final MainApplication mainApp;
    private final GameController gameController;
    private boolean musicAlreadyPlayed = false;


    public MainPanelView(GameController gameController, MainApplication mainApp) {
        super();
        this.gameController = gameController;
        this.mainApp = mainApp;

        setLayout(new BorderLayout());

        // Fond
        setBackgroundImage("ressources/data/images/bg/Multi.png");

        // === PANEL DES BOUTONS HOST & JOIN ===
        JPanel buttonPanel = new JPanel(new GridBagLayout());
        buttonPanel.setOpaque(false);

        // Création des boutons
        hostButton = new JButton("Inviter");
        joinButton = new JButton("Rejoindre");
        menuButton = new JButton("Menu");

        // Stylisation
        styleWoodButton(hostButton);
        styleWoodButton(joinButton);
        styleWoodButton(menuButton);

        hostButton.setFocusable(false);
        joinButton.setFocusable(false);
        menuButton.setFocusable(false);

        // Positionnement horizontal des boutons
        GridBagConstraints gbcButtons = new GridBagConstraints();
        gbcButtons.gridy = 0;

        // Host à gauche
        gbcButtons.gridx = 0;
        gbcButtons.anchor = GridBagConstraints.EAST;
        gbcButtons.weightx = 0.5;
        gbcButtons.insets = new Insets(0, 40, 0, 10); // marge pour équilibrer
        buttonPanel.add(hostButton, gbcButtons);

        // Glue au centre (colonne vide extensible)
        gbcButtons.gridx = 1;
        gbcButtons.weightx = 0;
        gbcButtons.fill = GridBagConstraints.HORIZONTAL;
        buttonPanel.add(Box.createHorizontalStrut(800), gbcButtons); // ou Box.createGlue()

        // Join à droite
        gbcButtons.gridx = 2;
        gbcButtons.anchor = GridBagConstraints.WEST;
        gbcButtons.weightx = 0.5;
        gbcButtons.insets = new Insets(0, 10, 0, 40);
        gbcButtons.fill = GridBagConstraints.NONE;
        buttonPanel.add(joinButton, gbcButtons);

        // === PANEL CENTRAL ===
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);

        JPanel verticalBox = new JPanel(new GridBagLayout());
        verticalBox.setOpaque(false);

        // === TITRE "MULTIJOUEUR" ===
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setOpaque(false);

        GridBagConstraints gbcTitle = new GridBagConstraints();
        gbcTitle.gridx = 0;
        gbcTitle.gridy = 0;
        gbcTitle.gridwidth = 3;
        gbcTitle.insets = new Insets(50, -80, 30, 0); // décalage vers la gauche
        gbcTitle.anchor = GridBagConstraints.LINE_START; // ancre à gauche (au lieu de CENTER)

        JLabel titleLabel = new JLabel("MULTIJOUEUR   ", SwingConstants.CENTER);
        try {
            Font customFont = Font.createFont(Font.TRUETYPE_FONT, new File("ressources/data/fonts/typo.TTF"))
                    .deriveFont(48f);
            titleLabel.setFont(customFont);
        } catch (Exception e) {
            titleLabel.setFont(new Font("Serif", Font.BOLD, 48));
            System.err.println("Police fantasy non trouvée.");
        }
        titleLabel.setForeground(new Color(255, 215, 0)); // Doré
        titleLabel.setOpaque(false);

        contentPanel.add(titleLabel, gbcTitle);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.weighty = 1;
        gbc.insets = new Insets(150, 0, 0, 0); // espace vertical modéré

        verticalBox.add(buttonPanel, gbc);
        centerPanel.add(contentPanel, BorderLayout.NORTH);

        // Ajoute les boutons au centre
        centerPanel.add(verticalBox, BorderLayout.CENTER);

        // Ajoute le tout à la vue
        add(centerPanel, BorderLayout.CENTER);

        // === BOUTON "Menu" EN BAS AU CENTRE ===
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setOpaque(false);
        bottomPanel.add(menuButton);
        add(bottomPanel, BorderLayout.SOUTH);


        menuButton.addActionListener(e -> {
            AudioPlayer.stopMusic();
            musicAlreadyPlayed = false; // Permet de relancer MultiOst si on revient du menu
            if (GameSettings.isMusicEnabled()) {
                AudioPlayer.setMusicIfEnabled("ressources/sons/musics/MenuWesnoth.wav");
            }
            mainApp.afficherVue("Home");
        });
        

        // ESCAPE pour revenir au menu
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "backToPrevious");
        getActionMap().put("backToPrevious", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                menuButton.doClick();
            }
        });

        // Joue la musique multijoueur seulement quand la vue devient visible
        this.addHierarchyListener((HierarchyEvent e) -> {
            boolean showing = (e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && this.isShowing();
            if (showing && GameSettings.isMusicEnabled() && !musicAlreadyPlayed) {
                AudioPlayer.setMusicIfEnabled("ressources/sons/musics/MultiOst.wav");
                musicAlreadyPlayed = true;
            }
        });
        

    }

    public void setCardLayout(CardLayout cardLayout) {
        this.cardLayout = cardLayout;
    }

    public void setMainPanel(JPanel mainPanel) {
        this.mainPanel = mainPanel;
    }
}
