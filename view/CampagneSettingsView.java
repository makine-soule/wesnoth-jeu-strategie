package view;

import javax.swing.*;

import main.MainApplication;
import model.sound.AudioPlayer;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.HierarchyEvent;
import java.util.Objects;

public class CampagneSettingsView extends AbstractMenuView {
    private int nbJoueurs = -1;
    private String typeMap = "";
    private int idTailleMap = -1;

    private JLabel backgroundLabel;

    private JPanel nbJoueursPanel = new JPanel();
    private JButton DeuxJ = new JButton("2 joueurs");
    private JButton TroisJ = new JButton("3 joueurs");
    private JButton QuatreJ = new JButton("4 joueurs");
    private JButton CinqJ = new JButton("5 joueurs");
    private JButton SixJ = new JButton("6 joueurs");
    private JButton SeptJ = new JButton("7 joueurs");

    private JPanel typeMapPanel = new JPanel();
    private JButton Desertique = new JButton("Désertique");
    private JButton Lacs = new JButton("Lacs");
    private JButton Archipel = new JButton("Archipel");
    private JButton Continents = new JButton("Continents");

    private JPanel tailleMapPanel = new JPanel();
    private JButton Petite = new JButton("Petite");
    private JButton Moyenne = new JButton("Moyenne");
    private JButton Grande = new JButton("Grande");
    private JButton Immense = new JButton("Immense");

    private JButton valider = new JButton("Valider");

    private final ImageIcon boisIcon = new ImageIcon("ressources/data/images/ui/bois.png");
    private final ImageIcon boisSelectIcon = new ImageIcon("ressources/data/images/ui/bois_select.png");

    private JButton resetButton = new JButton("Réinitialiser");
    private boolean musicAlreadyPlayed = false;

    public CampagneSettingsView() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 10, 5, 10);

        init();
        initPanelNbJoueurs();
        initPanelTypeMap();
        initTailleMap();

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 1;
        gbc.weighty = 0.1;
        add(wrapWithLabel("Nombre de joueurs", nbJoueursPanel), gbc);

        gbc.gridy = 2;
        add(wrapWithLabel("Taille de la carte", tailleMapPanel), gbc);

        gbc.gridy = 3;
        add(wrapWithLabel("Type de carte", typeMapPanel), gbc);

        styleWoodButton(valider);
        valider.setFont(loadGameFont(22f));
        valider.setForeground(new Color(255, 215, 0));
        valider.setPreferredSize(new Dimension(220, 80)); // Taille réelle de l'image
        valider.setMinimumSize(new Dimension(220, 80));
        valider.setMaximumSize(new Dimension(220, 80));

        // Positionnement du bouton sans l'étirer
        gbc.gridy = 4;
        gbc.weighty = 0.1;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.NONE; // empêche de s'étirer sur la ligne
        add(valider, gbc);

        // === BOUTON MENU EN BAS À GAUCHE ===
        JButton menuButton = new JButton("Menu");
        styleWoodButton(menuButton);
        menuButton.setFont(loadGameFont(18f));
        menuButton.setForeground(new Color(255, 215, 0));
        menuButton.addActionListener(e -> {
            AudioPlayer.stopMusic(); //stoppe la musique de cette vue
            musicAlreadyPlayed = false; // permet à la musique de rejouer plus tard
            if (GameSettings.isMusicEnabled()) {
                AudioPlayer.setMusicIfEnabled("ressources/sons/musics/MenuWesnoth.wav");
            }
            ((MainApplication) SwingUtilities.getWindowAncestor(this)).afficherVue("Home");
        });
        
        // === Panneau bas avec bouton Menu à gauche et Réinitialiser à droite ===
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);

        // Bouton Menu à gauche
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 40, 20));
        left.setOpaque(false);
        left.add(menuButton);

        // Bouton Réinitialiser à droite
        styleWoodButton(resetButton);
        resetButton.setFont(loadGameFont(18f));
        resetButton.setForeground(new Color(255, 215, 0));
        resetButton.addActionListener(e -> reset());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 40, 20));
        right.setOpaque(false);
        right.add(resetButton);

        // Ajout dans le panel bas
        bottomPanel.add(left, BorderLayout.WEST);
        bottomPanel.add(right, BorderLayout.EAST);

        GridBagConstraints gbcBottom = new GridBagConstraints();
        gbcBottom.gridx = 0;
        gbcBottom.gridy = 5;
        gbcBottom.fill = GridBagConstraints.HORIZONTAL;
        gbcBottom.anchor = GridBagConstraints.SOUTH;
        add(bottomPanel, gbcBottom);

        // ESCAPE → retour au menu principal
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "retourMenu");
        getActionMap().put("retourMenu", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                AudioPlayer.stopMusic(); // même logique ici
                musicAlreadyPlayed = false; // idem ici
                if (GameSettings.isMusicEnabled()) {
                    AudioPlayer.setMusicIfEnabled("ressources/sons/musics/MenuWesnoth.wav");
                }
                ((MainApplication) SwingUtilities.getWindowAncestor(CampagneSettingsView.this)).afficherVue("Home");
            }
        });
        

        gbc.gridy = 4;
        gbc.weighty = 0.1;
        gbc.anchor = GridBagConstraints.CENTER;
        add(valider, gbc);

        this.addHierarchyListener((HierarchyEvent e) -> {
            boolean showing = (e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && this.isShowing();
            if (showing && GameSettings.isMusicEnabled() && !musicAlreadyPlayed) {
                AudioPlayer.setMusicIfEnabled("ressources/sons/musics/Preparation_Victoire.wav");
                musicAlreadyPlayed = true;
            }
        });

    }

    private void init() {
        JLabel titre = new JLabel("Paramètres de la campagne");
        titre.setFont(loadGameFont(36f)); // police fantasy
        titre.setForeground(new Color(255, 215, 0)); // doré

        titre.setHorizontalAlignment(SwingConstants.CENTER);

        setBackgroundImage("ressources/data/images/bg/table2.png"); // ou menu_fenetre.png

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.NORTH;

        add(titre, gbc);
    }

    private void initPanelNbJoueurs() {
        nbJoueursPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));

        nbJoueursPanel.setOpaque(false);
        JButton[] b = { DeuxJ, TroisJ, QuatreJ, CinqJ, SixJ, SeptJ };
        int[] nbJoueursValues = { 2, 3, 4, 5, 6, 7 };
        for (int i = 0; i < b.length; i++) {
            nbJoueursPanel.add(b[i]);
            initButtonStyle(b[i]);
            int value = nbJoueursValues[i];
            JButton current = b[i];
            b[i].addActionListener(e -> {
                setNbJoueurs(value);
                updateTailleMapButtons();
                setButtonSelected(current, b);
            });
        }
    }

    private void initPanelTypeMap() {
        typeMapPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));

        typeMapPanel.setOpaque(false);

        JButton[] b = { Desertique, Lacs, Archipel, Continents };
        String[] typeMapValues = { "Désertique", "Lacs", "Archipel", "Continents" };
        for (int i = 0; i < b.length; i++) {
            typeMapPanel.add(b[i]);
            initButtonStyle(b[i]);
            String value = typeMapValues[i];
            JButton current = b[i];
            b[i].addActionListener(e -> {
                setTypeMap(value);
                setButtonSelected(current, b);
            });
        }
    }

    private void initTailleMap() {
        tailleMapPanel.setLayout(new GridLayout(1, 4, 10, 10)); // plus stable visuellement

        tailleMapPanel.setOpaque(false);

        JButton[] b = { Petite, Moyenne, Grande, Immense };
        int[] tailleMapValues = { 14, 16, 28, 29 };
        for (int i = 0; i < b.length; i++) {
            tailleMapPanel.add(b[i]);
            initButtonStyle(b[i]);
            int value = tailleMapValues[i];
            JButton current = b[i];
            b[i].addActionListener(e -> {
                setIdTailleMap(value);
                setButtonSelected(current, b);
            });
        }
    }

    protected void initButtonStyle(JButton b) {
        styleWoodButton(b); // méthode héritée de AbstractMenuView
        b.setFont(loadGameFont(20f));
        b.setForeground(new Color(255, 215, 0));

        // Ajout des dimensions fixes pour des hitboxes précises
        Dimension buttonSize = new Dimension(200, 80); // même taille que l'icône
        b.setPreferredSize(buttonSize);
        b.setMinimumSize(buttonSize);
        b.setMaximumSize(buttonSize);
    }

    private void setButtonSelected(JButton selected, JButton[] group) {
        for (JButton b : group) {
            if (b == selected) {
                b.setIcon(resizeIcon("ressources/data/images/ui/bois_select.png", 200, 80));
            } else {
                b.setIcon(resizeIcon("ressources/data/images/ui/bois.png", 200, 80));
            }
        }
    }

    private void updateTailleMapButtons() {
        //Cache ou montre chaque bouton selon le nombre de joueurs
        Petite.setVisible(nbJoueurs == 2 || nbJoueurs == 3 || nbJoueurs == -1);
        Moyenne.setVisible(nbJoueurs == 2 || nbJoueurs == 3 || nbJoueurs == 4 || nbJoueurs == 5 || nbJoueurs == -1);
        Grande.setVisible(nbJoueurs == 4 || nbJoueurs == 5 || nbJoueurs == 6 || nbJoueurs == 7 || nbJoueurs == -1);
        Immense.setVisible(nbJoueurs == 6 || nbJoueurs == 7 || nbJoueurs == -1);

        setIdTailleMap(-1);

        JButton[] tailleButtons = { Petite, Moyenne, Grande, Immense };
        for (JButton b : tailleButtons) {
            b.setIcon(resizeIcon("ressources/data/images/ui/bois.png", 200, 80));
        }
    }

    public void setNbJoueurs(int nbJoueurs) {
        this.nbJoueurs = nbJoueurs;
    }

    public void setTypeMap(String typeMap) {
        this.typeMap = typeMap;
    }

    public void setIdTailleMap(int idTailleMap) {
        this.idTailleMap = idTailleMap;
    }

    public int getNbJoueurs() {
        return nbJoueurs;
    }

    public String getTypeMap() {
        return typeMap;
    }

    public int getIdTailleMap() {
        return idTailleMap;
    }

    public JButton getValiderButton() {
        return valider;
    }

    public void reset() {
        nbJoueurs = -1;
        typeMap = "";
        idTailleMap = -1;

        JButton[] joueursButtons = { DeuxJ, TroisJ, QuatreJ, CinqJ, SixJ, SeptJ };
        for (JButton b : joueursButtons) {
            b.setIcon(resizeIcon("ressources/data/images/ui/bois.png", 200, 80));
        }

        JButton[] typeButtons = { Desertique, Lacs, Archipel, Continents };
        for (JButton b : typeButtons) {
            b.setIcon(resizeIcon("ressources/data/images/ui/bois.png", 200, 80));
        }

        JButton[] tailleButtons = { Petite, Moyenne, Grande, Immense };
        for (JButton b : tailleButtons) {
            b.setIcon(resizeIcon("ressources/data/images/ui/bois.png", 200, 80));
        }

        updateTailleMapButtons();
    }

    private JPanel wrapWithLabel(String labelText, JPanel contentPanel) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(loadGameFont(22f));
        label.setForeground(new Color(255, 215, 0));
        label.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        wrapper.add(label, BorderLayout.WEST);
        wrapper.add(contentPanel, BorderLayout.CENTER);

        return wrapper;
    }

    public void afficherVueDepuisMenu() {
        reset(); //Réinitialise tous les choix
    }

    public void afficherErreurStylisee(String message) {
        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "Erreur", true);
        dialog.setUndecorated(true);
        dialog.setLayout(new BorderLayout());

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(50, 0, 0));
        panel.setBorder(BorderFactory.createLineBorder(new Color(200, 0, 0), 4));

        JLabel label = new JLabel(message, SwingConstants.CENTER);
        label.setFont(loadGameFont(20f));
        label.setForeground(new Color(255, 215, 0));
        label.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JButton okButton = new JButton("Fermer");
        styleWoodButton(okButton);
        okButton.setFont(loadGameFont(16f));
        okButton.addActionListener(e -> dialog.dispose());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.add(okButton);

        panel.add(label, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.getContentPane().add(panel);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    public void setMusicAlreadyPlayed(boolean value) {
        this.musicAlreadyPlayed = value;
    }
    

}
