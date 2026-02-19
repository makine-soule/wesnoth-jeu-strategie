package view;

import main.MainApplication;
import model.sound.AudioPlayer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;

//Vue des parametres du jeux(active/desactive le plein ecran, la musique, les effets sonores)
//Elle herite de AbstractMenuView, du coup elle a image de fond et style
public class SettingsView extends AbstractMenuView {

    // retour menu principal
    private JButton backButton;
    // index aleatoire pour le fond et l'image qui sont liés
    private int indexFond;

    public SettingsView(MainApplication mainApp) {
        super();
        // Choisit un fond et une musique aleatoire(1-4)
        this.indexFond = aleatoireTaverneIndex();
        setBackgroundImage("ressources/data/images/bg/taverne" + indexFond + ".png");

        // Joue la musique liee au fond
        SwingUtilities.invokeLater(() -> {
            if (GameSettings.isMusicEnabled() && this.isShowing()) {
                AudioPlayer.setMusicIfEnabled("ressources/sons/musics/taverne" + indexFond + "Music.wav");
            }
        });

        setLayout(new BorderLayout());

        // Panel de positionnement
        JPanel alignTopLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 30, 30));
        alignTopLeft.setOpaque(false);

        // Panel des composants
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 20, 15, 20);
        gbc.anchor = GridBagConstraints.WEST;

        // Titre
        JLabel titleLabel = new JLabel("OPTIONS", SwingConstants.CENTER);
        try {
            Font customFont = Font.createFont(Font.TRUETYPE_FONT, new File("ressources/data/fonts/typo.TTF"))
                    .deriveFont(48f); // Police fantasy plus grande
            titleLabel.setFont(customFont);
        } catch (Exception e) {
            titleLabel.setFont(new Font("Serif", Font.BOLD, 48));
            System.err.println("Police fantasy non trouvée.");
        }
        titleLabel.setForeground(new Color(255, 215, 0)); // Doré
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        titleLabel.setOpaque(false); // Fond transparent
        contentPanel.add(titleLabel, gbc);
        gbc.gridwidth = 1;

        // Plein écran
        // Mode Plein Écran
        JLabel fullscreenToggle = new JLabel();
        JPanel fullscreenRow = createOptionRow("Mode Plein Écran", GameSettings.isFullscreenEnabled(), () -> {
            boolean newValue = !GameSettings.isFullscreenEnabled();
            GameSettings.setFullscreenEnabled(newValue);
            fullscreenToggle.setIcon(getToggleIcon(newValue));
            if (newValue)
                mainApp.activerPleinEcran();
            else
                mainApp.activerModeFenetre();
        }, fullscreenToggle);
        gbc.gridy++;
        contentPanel.add(fullscreenRow, gbc);

        // Musique
        JLabel musicToggle = new JLabel();
        JPanel musicRow = createOptionRow("Musique", GameSettings.isMusicEnabled(), () -> {
            boolean newValue = !GameSettings.isMusicEnabled();
            GameSettings.setMusicEnabled(newValue);
            musicToggle.setIcon(getToggleIcon(newValue));

            if (newValue) {
                AudioPlayer.setMusicIfEnabled("ressources/sons/musics/taverne" + indexFond + "Music.wav");

            } else {
                AudioPlayer.stopMusic();
            }
        }, musicToggle);
        gbc.gridy++;
        contentPanel.add(musicRow, gbc);

        // Effets sonores
        JLabel soundToggle = new JLabel();
        JPanel soundRow = createOptionRow("Effets sonores", GameSettings.isSoundEnabled(), () -> {
            boolean newValue = !GameSettings.isSoundEnabled();
            GameSettings.setSoundEnabled(newValue);
            soundToggle.setIcon(getToggleIcon(newValue));
        }, soundToggle);
        gbc.gridy++;
        contentPanel.add(soundRow, gbc);

        alignTopLeft.add(contentPanel);
        add(alignTopLeft, BorderLayout.NORTH);

        // Nouveau panneau pour placer le bouton en bas à gauche
        JPanel bottomLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 40, 20));
        bottomLeft.setOpaque(false);

        backButton = new JButton("Menu");// Retour menu principal
        styleWoodButton(backButton);
        backButton.addActionListener(e -> {
            // Stoppe la musique des options
            model.sound.AudioPlayer.stopMusic();

            // Relance la musique du menu principal si activée
            if (GameSettings.isMusicEnabled()) {
                model.sound.AudioPlayer.setMusicIfEnabled("ressources/sons/musics/MenuWesnoth.wav");
            }

            // Revenir au menu principal
            mainApp.afficherVue("Home");

        });

        bottomLeft.add(backButton);

        // Ajoute ce panneau en bas de la fenêtre
        add(bottomLeft, BorderLayout.SOUTH);

        // Raccourci : ESPACE pour quitter les paramètres
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "backToPrevious");
        getActionMap().put("backToPrevious", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                backButton.doClick(); // Simule un clic sur le bouton "Menu"
            }
        });

    }

    // Icone on et off redimensionne pour les boutons
    private ImageIcon getToggleIcon(boolean state) {
        String path = state ? "ressources/data/images/ui/on.png" : "ressources/data/images/ui/off.png";
        ImageIcon icon = new ImageIcon(path);
        Image scaled = icon.getImage().getScaledInstance(140, 130, Image.SCALE_SMOOTH);

        return new ImageIcon(scaled);
    }

    // retourne 1 à 4
    private int aleatoireTaverneIndex() {
        return (int) (Math.random() * 4) + 1; // génère 1 à 4
    }

    // Ligne d'option composee d'un texte sur fond de bois, cliquable
    private JPanel createOptionRow(String labelText, boolean initialState, Runnable toggleAction,
            JLabel toggleIconRef) {
        JPanel rowPanel = new JPanel();
        rowPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 0)); // 20px entre bois et bouton
        rowPanel.setOpaque(false);

        // Fond bois avec texte
        JLabel background = new JLabel();
        ImageIcon boisIcon = new ImageIcon("ressources/data/images/ui/bois.png");
        Image scaledBois = boisIcon.getImage().getScaledInstance(300, 80, Image.SCALE_SMOOTH);
        background.setIcon(new ImageIcon(scaledBois));
        background.setLayout(new BorderLayout());
        background.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setForeground(new Color(255, 215, 0));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        try {
            Font customFont = Font.createFont(Font.TRUETYPE_FONT, new File("ressources/data/fonts/typo.TTF"))
                    .deriveFont(20f);
            label.setFont(customFont);
        } catch (Exception e) {
            label.setFont(new Font("Serif", Font.BOLD, 20));
            System.err.println("Police fantasy non trouvée.");
        }

        background.add(label, BorderLayout.CENTER);

        // Icône on/off
        toggleIconRef.setIcon(getToggleIcon(initialState));
        toggleIconRef.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toggleIconRef.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                toggleAction.run();
            }
        });

        rowPanel.add(background);
        rowPanel.add(toggleIconRef);

        return rowPanel;
    }

}
