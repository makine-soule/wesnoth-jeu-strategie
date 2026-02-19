package view;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.HierarchyEvent;
import java.io.File;

import javax.swing.*;
import model.entities.Joueur;

/**
 * Panel d'en-tête affichant les informations de jeu et le menu principal
 * 
 * @responsibility Afficher les stats joueur, gérer le chronomètre et le menu
 * @components JLabels pour infos, Timer pour chrono, JPopupMenu pour actions
 */
public class InfoHeaderPanel extends AbstractMenuView {
    private JLabel gemmesLabel;
    private JLabel tourLabel;
    private JLabel unitesLabel;
    private JLabel villagesLabel;
    private JLabel timeLabel;
    private JLabel currentTurnLabel, currentPlayerLabel;
    private Timer gameTimer;
    private long startTime;
    private GameView gameView;

    /**
     * Constructeur initialisant la barre d'information
     * 
     * @param gameView La vue parente pour les callbacks
     * @setup Crée les labels, bouton menu et initialise le timer
     */
    public InfoHeaderPanel(GameView gameView) {
        setBackgroundImage("ressources/data/images/bg/Herbe.png"); // par exemple
        setMaximumSize(new Dimension(1910, 60));
        setMinimumSize(new Dimension(1910, 60));

        this.gameView = gameView;
        setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));
        setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        setBackground(new Color(240, 240, 240));

        // Bouton Menu
        JButton menuButton = new JButton("Quitter");
        menuButton.setPreferredSize(new Dimension(160, 50)); // définis une taille raisonnable
        this.styleWoodButton(menuButton); // puis applique le style

        menuButton.setFont(loadGameFont(16f));

        menuButton.addActionListener(e -> confirmQuit());

        // === ESCAPE = quitter la partie ===
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke("ESCAPE"), "quitGame");
        getActionMap().put("quitGame", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                confirmQuit(); // appel la même méthode que le bouton
            }
        });

        // Labels d'information
        gemmesLabel = createInfoLabel("Gemmes : ");
        tourLabel = createInfoLabel("Tour : ");
        unitesLabel = createInfoLabel("Unités : ");
        villagesLabel = createInfoLabel("Villages : ");
        currentPlayerLabel = createInfoLabel("Joueur : ");
        timeLabel = createInfoLabel("Temps écoulé : 0min00sec");

        add(menuButton);
        add(Box.createHorizontalStrut(20));
        add(gemmesLabel);
        add(tourLabel);
        add(unitesLabel);
        add(villagesLabel);
        add(currentPlayerLabel);
        add(timeLabel);

        // Initialisation Timer
        gameTimer = new Timer(1000, e -> updateTimer());

    }

    /**
     * Démarre le chronomètre de partie
     * 
     * @action Reset le temps et démarre le timer
     */
    public void startTimer() {
        startTime = System.currentTimeMillis();
        timeLabel.setText("Temps écoulé : 0min00sec");
        gameTimer.start();
    }

    /**
     * Crée un label stylisé pour les informations
     * 
     * @param text Texte à afficher
     * @return JLabel configuré avec police et marges
     */
    private JLabel createInfoLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Georgia", Font.PLAIN, 16)); // police classe
        label.setForeground(Color.WHITE); // couleur blanche
        label.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        return label;
    }

    /**
     * Met à jour l'affichage du chronomètre
     * 
     * @calculated Basé sur startTime
     * @format "XminYYsec"
     */
    private void updateTimer() {
        long elapsedMillis = System.currentTimeMillis() - startTime;
        long minutes = (elapsedMillis / 1000) / 60;
        long seconds = (elapsedMillis / 1000) % 60;
        timeLabel.setText(String.format("Temps écoulé : %dmin%02dsec", minutes, seconds));
    }

    /**
     * Confirmation avant quitter la partie
     * 
     * @action Stop timer + retour au menu principal
     * @warning Non-annulable après confirmation
     */
    private void confirmQuit() {
        new FenetreConfirmationQuitter(SwingUtilities.getWindowAncestor(this), () -> {
            gameTimer.stop();
            gameView.returnToMainMenu();
        });
    }

    /**
     * Met à jour les informations joueur
     * 
     * @param joueur Joueur courant
     * @param tour   Numéro du tour actuel
     * @update Gemmes, unités, villages, nom joueur
     */
    public void updatePlayerInfo(Joueur joueur, int tour) {
        gemmesLabel.setText("Gemmes : " + joueur.getNbGemmes());
        tourLabel.setText("Tour : " + tour);
        unitesLabel.setText("Unités : " + joueur.getUnites().size());
        currentPlayerLabel.setText("Joueur : " + joueur.getName());
        villagesLabel.setText("Villages : " + joueur.getVillagesConquis().size());
        this.revalidate();
        this.repaint();
    }

    /**
     * Arrête le chronomètre
     * 
     * @usage Lors de pause/fin de partie
     */
    public void stopTimer() {
        gameTimer.stop();
    }

    /**
     * Réinitialise complètement le panel
     * 
     * @action 1. Reset labels 2. Stop timer 3. Reset chrono
     */
    public void reset() {
        // Réinitialisation des labels d'information
        gemmesLabel.setText("Gemmes : 0");
        tourLabel.setText("Tour : 0");
        unitesLabel.setText("Unités : 0");
        villagesLabel.setText("Villages : 0");
        currentPlayerLabel.setText("Joueur : ");
        gameTimer.stop();
        startTime = 0;
    }

    @Override
    protected void styleWoodButton(JButton button) {
        // Assure-toi que le bouton a une taille définie avant d'appeler cette méthode
        Dimension size = button.getPreferredSize();

        // Charge et redimensionne l'image du bois à la taille exacte du bouton
        ImageIcon boisTexture = new ImageIcon("ressources/data/images/ui/bois.png");
        Image scaled = boisTexture.getImage().getScaledInstance(size.width, size.height, Image.SCALE_SMOOTH);
        boisTexture = new ImageIcon(scaled);

        // Applique le style graphique
        button.setIcon(boisTexture);
        button.setHorizontalTextPosition(SwingConstants.CENTER);
        button.setVerticalTextPosition(SwingConstants.CENTER);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        // Applique la police personnalisée
        try {
            Font customFont = Font.createFont(Font.TRUETYPE_FONT, new File("ressources/data/fonts/typo.TTF"))
                    .deriveFont(26f);
            button.setFont(customFont);
        } catch (Exception e) {
            button.setFont(new Font("Serif", Font.BOLD, 26));
            System.err.println("Police fantasy non trouvée.");
        }

        // Couleur et survol
        button.setForeground(new Color(255, 215, 0));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setForeground(Color.WHITE);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setForeground(new Color(255, 215, 0));
            }
        });
    }

}