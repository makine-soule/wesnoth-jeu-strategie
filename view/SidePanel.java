package view;

import java.awt.*;
import java.awt.event.HierarchyEvent;
import javax.swing.*;
import model.entities.unites.Unite;
import model.entities.Joueur;

/**
 * Panneau latéral d'affichage des informations d'unité et des actions
 * 
 * @responsibility Afficher les stats unités et fournir les boutons d'actions
 * @components JLabels, JProgressBars, JButtons
 * @layout BoxLayout vertical avec espacement
 */
public class SidePanel extends AbstractMenuView {
    private JLabel unitNameLabel;
    private JLabel pvTextLabel;
    private JLabel movTextLabel;
    private JProgressBar pvBar;
    private JProgressBar movBar;
    private JLabel ownerLabel;
    private JLabel buildUnitLabel;
    private JLabel talentTreeLabel;
    private JLabel passTourLabel;
    private JLabel epuiserMouvementsLabel;
    private GameView gameView;
    private Joueur joueurCourant;
    private Unite uniteSelectionnee;
    private JProgressBar villageDefenseBar;

    /**
     * Constructeur initialisant le panneau latéral
     * 
     * @setup 1. Crée tous les composants 2. Organise le layout 3. Initialise l'état
     * @design Couleur fond gris clair, largeur fixe 250px
     */
    public SidePanel(GameView gameView) {
        this.gameView = gameView;
        setBackgroundImage("ressources/data/images/bg/Tronc.png");
        setBackground(Color.LIGHT_GRAY);
        setPreferredSize(new Dimension(250, -1));
        setLayout(new BorderLayout());

        initializeComponents();
    }

    public void setJoueurCourant(Joueur joueur) {
        this.joueurCourant = joueur;
    }

    private void initializeComponents() {
        unitNameLabel = new JLabel("");
        unitNameLabel.setFont(loadGameFont(18f));
        unitNameLabel.setForeground(Color.WHITE);
        unitNameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        pvTextLabel = createStyledLabel("PV");
        movTextLabel = createStyledLabel("Mouvements");

        ownerLabel = createStyledLabel("");

        pvBar = createStyledBar(new Color(30, 60, 150));
        movBar = createStyledBar(new Color(200, 120, 0));

        buildUnitLabel = createYellowLabel("<html>Constuire<br> Unité</html>");
        talentTreeLabel = createYellowLabel("Talents");
        passTourLabel = createYellowLabel("Passer Tour");
        buildUnitLabel.setVisible(false);
        talentTreeLabel.setVisible(true);

        passTourLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (joueurCourant != null && gameView != null && gameView.getGameController() != null) {
                    for (Unite unite : joueurCourant.getUnites()) {
                        unite.epuiserMouvements();
                    }
                    gameView.getGameController().turnControlling();
                    joueurCourant = gameView.getGameController().getPlayer();
                    setUniteSelectionnee(null);
                    updateUnitInfo(null);
                    gameView.deselectionnerCarte();
                    gameView.refreshPlayerInfo();
                }
            }
        });

        epuiserMouvementsLabel = createYellowLabel("<html>Épuiser<br>Mouvements</html>");

        epuiserMouvementsLabel.setVisible(false); // ne s'affiche que si une unité est sélectionnée

        epuiserMouvementsLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (joueurCourant != null && uniteSelectionnee != null &&
                        uniteSelectionnee.getProprietaire().equals(joueurCourant)) {
                    uniteSelectionnee.epuiserMouvements();
                    updateUnitInfo(uniteSelectionnee);
                    gameView.refreshPlayerInfo();
                    gameView.deselectionnerCarte();
                }
            }
        });

        villageDefenseBar = new JProgressBar(0, 100);
        villageDefenseBar.setStringPainted(true);
        villageDefenseBar.setForeground(Color.GREEN.darker());
        villageDefenseBar.setBackground(Color.WHITE);
        villageDefenseBar.setAlignmentX(Component.LEFT_ALIGNMENT);

        villageDefenseBar.setVisible(false);

        unitNameLabel.setVisible(false);
        pvBar.setVisible(false);
        movBar.setVisible(false);
        pvTextLabel.setVisible(false);
        movTextLabel.setVisible(false);
        ownerLabel.setVisible(false);

        JPanel mainContentPanel = new JPanel();
        mainContentPanel.setLayout(new BoxLayout(mainContentPanel, BoxLayout.Y_AXIS));
        mainContentPanel.setOpaque(false);

        // === Panel regroupant la barre de défense + les boutons ===
        JPanel defenseAndActionsPanel = new JPanel();
        defenseAndActionsPanel.setLayout(new BoxLayout(defenseAndActionsPanel, BoxLayout.Y_AXIS));
        defenseAndActionsPanel.setOpaque(false);
        defenseAndActionsPanel.add(createFullWidthProgressBar(villageDefenseBar));

        mainContentPanel.add(createFullWidthPanel(ownerLabel));
        mainContentPanel.add(Box.createVerticalStrut(10));
        mainContentPanel.add(createFullWidthPanel(unitNameLabel));
        mainContentPanel.add(Box.createVerticalStrut(10));
        mainContentPanel.add(createFullWidthPanel(pvTextLabel));
        mainContentPanel.add(createFullWidthProgressBar(pvBar));
        mainContentPanel.add(createFullWidthPanel(movTextLabel));
        mainContentPanel.add(createFullWidthProgressBar(movBar));
        mainContentPanel.add(defenseAndActionsPanel);
        mainContentPanel.add(createFullWidthProgressBar(villageDefenseBar));
        mainContentPanel.add(Box.createVerticalGlue());

        // Ajout au centre du panneau
        add(mainContentPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setOpaque(false);

        bottomPanel.add(createFullWidthPanel(buildUnitLabel));
        bottomPanel.add(Box.createVerticalStrut(140));
        bottomPanel.add(createFullWidthPanel(epuiserMouvementsLabel));
        bottomPanel.add(Box.createVerticalStrut(140));
        bottomPanel.add(createFullWidthPanel(talentTreeLabel));
        bottomPanel.add(Box.createVerticalStrut(160));
        bottomPanel.add(createFullWidthPanel(passTourLabel));
        bottomPanel.add(Box.createVerticalStrut(100));

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(loadGameFont(13f));
        label.setForeground(Color.WHITE);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JProgressBar createStyledBar(Color color) {
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setStringPainted(true);
        bar.setForeground(color);
        bar.setBackground(Color.DARK_GRAY);
        bar.setAlignmentX(Component.LEFT_ALIGNMENT);
        return bar;
    }

    public void setUniteSelectionnee(Unite unite) {
        this.uniteSelectionnee = unite;
    }

    private JPanel createFullWidthPanel(Component component) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.setOpaque(false);

        panel.add(Box.createHorizontalGlue());
        panel.add(component);
        panel.add(Box.createHorizontalGlue());

        return panel;
    }

    private JPanel createFullWidthProgressBar(JProgressBar bar) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(bar, BorderLayout.CENTER);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, bar.getPreferredSize().height));
        panel.setOpaque(false);
        return panel;
    }

    public void updateUnitInfo(Unite unite) {
        if (unite != null) {
            unitNameLabel.setVisible(true);
            pvBar.setVisible(true);
            movBar.setVisible(true);
            ownerLabel.setVisible(true);
            talentTreeLabel.setVisible(true);

            unitNameLabel.setText("<html>" + unite.getClasseUnite().getNomclasse() + "<br>"
                    + unite.getRaceUnite().getNomRace() + "</html>");

            pvBar.setMaximum(unite.getMaxHp());
            pvBar.setValue(unite.getHp());
            pvBar.setString("PV : " + unite.getHp() + " / " + unite.getMaxHp());
            pvBar.setFont(new Font("Arial", Font.PLAIN, 10));
            pvBar.setForeground(Color.BLACK);
            pvBar.setBackground(Color.LIGHT_GRAY);

            movBar.setMaximum(unite.getMaxMov());
            movBar.setValue(unite.getMov());
            movBar.setString("Mov : " + unite.getMov() + " / " + unite.getMaxMov());
            movBar.setFont(new Font("Arial", Font.PLAIN, 10));
            movBar.setForeground(Color.ORANGE.darker());
            movBar.setBackground(Color.LIGHT_GRAY);

            ownerLabel.setText(unite.getProprietaire().getName());
            ownerLabel.setFont(loadGameFont(38f));
            ownerLabel.setForeground(unite.getProprietaire().getCouleur());

            epuiserMouvementsLabel.setVisible(
                    joueurCourant != null &&
                            unite.getProprietaire() != null &&
                            unite.getProprietaire().equals(joueurCourant) &&
                            unite.getMov() > 0);

        } else {
            displayNoUnitSelected();
        }

        revalidate();
        repaint();
    }

    private void displayNoUnitSelected() {
        unitNameLabel.setVisible(false);
        epuiserMouvementsLabel.setVisible(false);
        pvBar.setVisible(false);
        movBar.setVisible(false);
        ownerLabel.setVisible(false);

        revalidate();
        repaint();
    }

    public void setBuildUnitLabelVisible(boolean visible) {
        buildUnitLabel.setVisible(visible);
    }

    public void afficherDefenseVillage(int defense, int defenseMax) {
        villageDefenseBar.setVisible(true);
        villageDefenseBar.setMaximum(defenseMax);
        villageDefenseBar.setValue(defense);
        villageDefenseBar.setString("Def Vill : " + defense + " / " + defenseMax);
        villageDefenseBar.setFont(new Font("Arial", Font.PLAIN, 10));
        villageDefenseBar.setForeground(Color.GREEN.darker());       // barre verte
        villageDefenseBar.setBackground(Color.LIGHT_GRAY);           // fond clair
    
        // Texte en noir
        villageDefenseBar.setUI(new javax.swing.plaf.basic.BasicProgressBarUI() {
            protected Color getSelectionForeground() {
                return Color.BLACK;
            }
    
            protected Color getSelectionBackground() {
                return Color.BLACK;
            }
        });
    }
    

    public void masquerDefenseVillage() {
        villageDefenseBar.setVisible(false);
    }

    public void reset() {
        displayNoUnitSelected();
    }

    private JLabel createYellowLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(loadGameFont(22f)); // Police plus grande
        label.setForeground(new Color(255, 215, 0)); // Jaune doré
        label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); // Curseur main

        // Forcer à occuper toute la largeur pour bien centrer le HTML
        label.setMaximumSize(new Dimension(Integer.MAX_VALUE, label.getPreferredSize().height));
        label.setHorizontalAlignment(SwingConstants.CENTER);

        // Effet hover
        label.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                label.setForeground(Color.WHITE);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                label.setForeground(new Color(255, 215, 0));
            }
        });

        return label;
    }

    public JLabel getBuildUnitLabel() {
        return buildUnitLabel;
    }

    public JLabel getTalentTreeLabel() {
        return talentTreeLabel;
    }

    public void epuiserMouvementsUniteSelectionnee() {
        if (joueurCourant != null && uniteSelectionnee != null &&
            uniteSelectionnee.getProprietaire().equals(joueurCourant)) {
    
            uniteSelectionnee.epuiserMouvements();
            updateUnitInfo(uniteSelectionnee);
            gameView.refreshPlayerInfo();
            gameView.deselectionnerCarte();
        }
    }
    

}
