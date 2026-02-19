package view;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.border.*;
import model.entities.Joueur;
import model.talent.Talent;
import model.talent.TalentTree;
import view.CustomMessageDialog;

/**
 * Fenêtre affichant l'arbre des talents et le système de déblocage des classes
 */
public class TalentTreeWindow extends JFrame {

    private final Joueur joueur;
    private final TalentTree talentTree;
    private JComboBox<String> raceCombo;
    private JTabbedPane tabbedPane;

    /**
     * Je construis la fenêtre de l'arbre des talents
     *
     * @param joueur Le joueur qui consulte l'arbre
     */
    public TalentTreeWindow(Joueur joueur) {
        this.joueur = joueur;
        this.talentTree = new TalentTree();

        // Je configure la fenêtre principale
        setTitle("Arbre des Talents et Classes - " + joueur.getName());
        setSize(700, 600);
        setLayout(new BorderLayout());
        setContentPane(new TalentBackgroundPanel());

        // J'initialise les composants
        initRaceSelection();
        initTabbedPane();
        add(tabbedPane, BorderLayout.CENTER);
        raceCombo.setSelectedIndex(0);
        updateTabs();

        // **Après avoir tout ajouté :**
        setLocationRelativeTo(null); // centre la fenêtre
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true); // affiche la fenêtre
    }


    /**
     * J'initialise le sélecteur de race en haut de la fenêtre
     */
    private void initRaceSelection() {
        JPanel raceSelectionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        raceSelectionPanel.setOpaque(false);
        raceSelectionPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel raceLabel = new JLabel("Race ");
        raceLabel.setFont(loadGameFont(20f));
        raceLabel.setForeground(new Color(255, 215, 0));
        raceSelectionPanel.add(raceLabel);

        raceCombo = new JComboBox<>();
        raceCombo.setFont(loadGameFont(18f));
        raceCombo.setPreferredSize(new Dimension(200, 35));

        for (String race : talentTree.getAvailableRaces()) {
            raceCombo.addItem(race);
        }

        raceCombo.addActionListener(e -> updateTabs());
        raceSelectionPanel.add(raceCombo);

        add(raceSelectionPanel, BorderLayout.NORTH);
    }

    /**
     * J'initialise le système d'onglets (Talents/Classes)
     */
    private void initTabbedPane() {
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(loadGameFont(18f));
        UIManager.put("TabbedPane.selected", new Color(80, 50, 20));
        tabbedPane.setForeground(new Color(255, 215, 0)); // jaune lisible

        tabbedPane.setForeground(new Color(255, 215, 0)); // texte jaune
        tabbedPane.setBackground(new Color(0, 0, 0, 0)); // fond 100% transparent
        tabbedPane.setOpaque(false);

        tabbedPane.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {
            @Override
            protected void installDefaults() {
                super.installDefaults();
                tabAreaInsets.left = 10;
            }

            @Override
            protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
                // Ne rien dessiner = pas de fond blanc derrière le contenu
            }

            @Override
            protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex,
                    int x, int y, int w, int h, boolean isSelected) {
                // Couleur de fond des onglets
                g.setColor(new Color(80, 50, 20, isSelected ? 180 : 100)); // bois sombre avec transparence
                g.fillRoundRect(x + 2, y + 4, w - 4, h - 8, 10, 10);
            }

            @Override
            protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex,
                    int x, int y, int w, int h, boolean isSelected) {
                // Pas de bordure
            }
        });

    }

    /**
     * Je mets à jour le contenu des onglets quand la race change
     */
    private void updateTabs() {
        tabbedPane.removeAll();
        String selectedRace = (String) raceCombo.getSelectedItem();

        if (selectedRace != null) {
            // Je crée l'onglet des talents
            tabbedPane.addTab("Talents", createTalentsPanel(selectedRace));

            // Je crée l'onglet des classes
            tabbedPane.addTab("Classes", createClassesPanel(selectedRace));
        }
    }

    /**
     * Je crée le panel qui affiche les talents disponibles
     *
     * @param race La race sélectionnée
     * @return Le panel contenant les talents
     */
    private JPanel createTalentsPanel(String race) {
        JPanel contentPanel = new JPanel();
        contentPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        contentPanel.setOpaque(false); // Permet au background de transparaître

        for (Talent talent : talentTree.getTalentsForRace(race)) {
            contentPanel.add(createTalentCard(talent));
            contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        JScrollBar bar = scrollPane.getVerticalScrollBar();
        bar.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            private final Color THUMB = new Color(101, 67, 33); // marron foncé
            private final Color TRACK = new Color(156, 102, 31); // marron clair

            @Override
            protected void configureScrollBarColors() {
                thumbColor = THUMB;
                trackColor = TRACK;
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
                g.setColor(trackColor);
                g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
                g.setColor(thumbColor);
                g.fillRoundRect(thumbBounds.x, thumbBounds.y,
                        thumbBounds.width, thumbBounds.height, 10, 10);
            }

            @Override
            protected Dimension getMinimumThumbSize() {
                return new Dimension(20, 40);
            }
        });

        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false); // important pour laisser voir le fond
        scrollPane.setBorder(null); // retire bordure grise par défaut

        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(101, 67, 33), 2)); // encadrement bois
        scrollPane.getVerticalScrollBar().setUnitIncrement(16); // fluidité

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setOpaque(false); // aussi pour la transparence
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        return mainPanel;
    }

    /**
     * Je crée le panel qui affiche les classes disponibles
     *
     * @param race La race sélectionnée
     * @return Le panel contenant les classes
     */
    private JPanel createClassesPanel(String race) {
        JPanel contentPanel = new JPanel();
        contentPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        contentPanel.setOpaque(false);

        // Initialisation de costs avant le switch
        int[] costs = new int[0];

        // Je récupère les classes spécifiques à cette race
        java.util.List<String> classes = getClassesForRace(race);
        switch (race) {
            case "Elfe":
                costs = new int[]{3, 8, 10, 13, 4, 8, 2, 7};
                break;
            case "Nain":
                costs = new int[]{4, 6, 8};
                break;
            case "Homme":
                costs = new int[]{3, 8, 4, 8, 2, 7, 10, 13};
                break;
            case "Orc":
                costs = new int[]{6, 10, 4, 8, 13};
                break;
            case "Shorguls":
                costs = new int[]{7, 10};
                break;
            case "Kragmors":
                costs = new int[]{9, 12};
                break;
            default:
                costs = new int[]{};
                System.out.println("default");
                break;
        }

        for (int i=0; i < classes.size(); i++) {
            int cost = costs[i];
            contentPanel.add(createClassCard(classes.get(i), cost, race));
            contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        // J'ajoute un scroll au cas où il y aurait beaucoup de classes
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        JScrollBar bar = scrollPane.getVerticalScrollBar();
        bar.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            private final Color THUMB = new Color(101, 67, 33); // marron foncé
            private final Color TRACK = new Color(156, 102, 31); // marron clair

            @Override
            protected void configureScrollBarColors() {
                thumbColor = THUMB;
                trackColor = TRACK;
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
                g.setColor(trackColor);
                g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
                g.setColor(thumbColor);
                g.fillRoundRect(thumbBounds.x, thumbBounds.y,
                        thumbBounds.width, thumbBounds.height, 10, 10);
            }

            @Override
            protected Dimension getMinimumThumbSize() {
                return new Dimension(20, 40);
            }
        });

        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null); // retire bordure grise par défaut

        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(101, 67, 33), 2)); // encadrement bois
        scrollPane.getVerticalScrollBar().setUnitIncrement(16); // fluidité

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.setOpaque(false);

        return mainPanel;
    }

    /**
     * Je récupère la liste des classes pour une race donnée
     *
     * @param race La race sélectionnée
     * @return La liste des classes disponibles
     */
    private java.util.List<String> getClassesForRace(String race) {
        switch(race) {
            case "Elfe": return Arrays.asList("Archer", "Super Archer","Tireur Delite", "Chasseur Fantome", "Cavalier", "Super Cavalier", "Chevalier", "Super Chevalier");
            case "Homme": return Arrays.asList("Archer","Super Archer", "Cavalier", "Super Cavalier", "Chevalier", "Super Chevalier", "Croisé", "Paladin");
            case "Nain": return Arrays.asList("Brise Fer", "Ingénieur guerre", "Maitre Pierre");
            case "Orcs": return Arrays.asList("Berserker", "Destructeur Sauvage", "Cavalier", "Super Cavalier", "Seigneur Guerre");
            case "Shorguls": return Arrays.asList( "Maitre Poison", "Tourmenteur Sanguinaire");
            case "Kragmors": return Arrays.asList("Briseur Rampart", "Titan Explosif");
            default: return new ArrayList<>();
        }
    }

    /**
     * Je crée une carte visuelle pour un talent
     *
     * @param talent Le talent à afficher
     * @return Le panel représentant le talent
     */
    private JPanel createTalentCard(Talent talent) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(80, 50, 20)), // bordure bois
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        panel.setBackground(new Color(30, 20, 10, 180)); // fond bois sombre semi-transparent
        panel.setOpaque(true); // ← très important

        // Je configure l'affichage du nom et de la description
        JPanel textPanel = new JPanel(new BorderLayout());
        textPanel.setOpaque(false);

        JLabel nameLabel = new JLabel(talent.getName());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        nameLabel.setForeground(new Color(255, 215, 0));
        nameLabel.setFont(loadGameFont(20f));

        JTextArea descLabel = new JTextArea(talent.getDescription());
        descLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        descLabel.setLineWrap(true);
        descLabel.setWrapStyleWord(true);
        descLabel.setEditable(false);
        descLabel.setOpaque(false);
        descLabel.setForeground(Color.WHITE);

        descLabel.setBorder(new EmptyBorder(5, 0, 0, 0));

        textPanel.add(nameLabel, BorderLayout.NORTH);
        textPanel.add(descLabel, BorderLayout.CENTER);
        panel.add(textPanel, BorderLayout.CENTER);

        // Je crée le bouton de déblocage avec texte en noir
        JButton unlockButton = new JButton("Débloquer (" + talent.getCost() + " gemmes)");

        // Applique le style ici
        unlockButton.setFont(new Font("Arial", Font.BOLD, 12));
        unlockButton.setForeground(Color.WHITE);
        unlockButton.setBackground(new Color(255, 153, 0));
        unlockButton.setFocusPainted(false);
        unlockButton.setBorder(new EmptyBorder(5, 10, 5, 10));

        // Je vérifie si le talent est déjà débloqué
        if (joueur.getUnlockedTalents().contains(talent.getName())) {
            unlockButton.setText("Débloqué");
            unlockButton.setBackground(new Color(200, 200, 200));
            unlockButton.setEnabled(false);
        } else if (joueur.getNbGemmes() < talent.getCost()) {
            unlockButton.setBackground(new Color(244, 67, 54));
        }

        unlockButton.addActionListener(e -> handleTalentUnlock(talent, unlockButton));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        buttonPanel.setMaximumSize(new Dimension(200, Integer.MAX_VALUE));
        buttonPanel.setAlignmentX(Component.RIGHT_ALIGNMENT);

        buttonPanel.add(unlockButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Je gère le déblocage d'un talent quand on clique sur le bouton
     *
     * @param talent       Le talent à débloquer
     * @param unlockButton Le bouton concerné
     */
    private void handleTalentUnlock(Talent talent, JButton unlockButton) {
        if (joueur.getNbGemmes() >= talent.getCost()) {
            if (joueur.unlockTalent(talent)) {
                unlockButton.setText("Débloqué");
                unlockButton.setBackground(new Color(200, 200, 200));
                unlockButton.setEnabled(false);
                CustomMessageDialog.afficher(this, "Talent débloqué " + talent.getName());
                updateTabs();
            }
        } else {
            CustomMessageDialog.afficher(this, "Pas assez de gemmes");
        }
    }

    /**
     * Je crée une carte visuelle pour une classe
     *
     * @param className Le nom de la classe
     * @param cost      Le coût en gemmes
     * @param race      La race concernée
     * @return Le panel représentant la classe
     */
    private JPanel createClassCard(String className, int cost, String race) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(80, 50, 20)), // bordure bois
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        panel.setBackground(new Color(30, 20, 10, 180)); // fond bois sombre semi-transparent
        panel.setOpaque(true); // ← très important
        panel.setOpaque(true); // on garde le fond semi-transparent

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        panel.setMaximumSize(new Dimension(650, Integer.MAX_VALUE));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Je configure l'affichage du nom et de la description
        JPanel textPanel = new JPanel(new BorderLayout());
        textPanel.setOpaque(false); // **rendez-le transparent**

        JLabel nameLabel = new JLabel(className);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        nameLabel.setForeground(new Color(255, 215, 0));
        nameLabel.setFont(loadGameFont(20f));

        JTextArea descLabel = new JTextArea(getClassDescription(className, race));
        descLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        descLabel.setLineWrap(true);
        descLabel.setWrapStyleWord(true);
        descLabel.setEditable(false);
        descLabel.setOpaque(false);
        descLabel.setForeground(Color.WHITE);

        descLabel.setBorder(new EmptyBorder(5, 0, 0, 0));

        textPanel.add(nameLabel, BorderLayout.NORTH);
        textPanel.add(descLabel, BorderLayout.CENTER);
        panel.add(textPanel, BorderLayout.CENTER);

        // Je crée le bouton de déblocage
        JButton unlockButton = new JButton("Débloquer (" + cost + " gemmes)");
        unlockButton.setFont(new Font("Arial", Font.BOLD, 12));
        unlockButton.setForeground(Color.WHITE); // blanc sur fond sombre
        unlockButton.setBackground(new Color(255, 153, 0));
        unlockButton.setFocusPainted(false);
        unlockButton.setBorder(new EmptyBorder(5, 10, 5, 10));

        // Je vérifie si la classe est déjà débloquée
        if (joueur.getUnlockedClasses().contains(className)) {
            unlockButton.setText("Débloquée");
            unlockButton.setBackground(new Color(200, 200, 200));
            unlockButton.setEnabled(false);
        } else if (joueur.getNbGemmes() < cost) {
            unlockButton.setBackground(new Color(244, 67, 54));
        }

        unlockButton.addActionListener(e -> handleClassUnlock(className, cost, unlockButton));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        buttonPanel.setMaximumSize(new Dimension(200, Integer.MAX_VALUE));
        buttonPanel.setAlignmentX(Component.RIGHT_ALIGNMENT);

        buttonPanel.add(unlockButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Je gère le déblocage d'une classe quand on clique sur le bouton
     *
     * @param className    Le nom de la classe
     * @param cost         Le coût en gemmes
     * @param unlockButton Le bouton concerné
     */
    private void handleClassUnlock(String className, int cost, JButton unlockButton) {
        if (joueur.getNbGemmes() >= cost) {
            if (joueur.unlockClass(className)) {
                joueur.setNbGemmes(joueur.getNbGemmes() - cost);
                unlockButton.setText("Débloquée");
                unlockButton.setBackground(new Color(200, 200, 200));
                unlockButton.setEnabled(false);
                JOptionPane.showMessageDialog(this,
                        "Classe débloquée: " + className,
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE);

                updateTabs();
            }
        } else {
            CustomMessageDialog.afficher(this, "Pas assez de gemmes");
        }
    }

    /**
     * Je fournis une description pour chaque classe
     *
     * @param className Le nom de la classe
     * @param race      La race concernée
     * @return La description de la classe
     */
    private String getClassDescription(String className, String race) {
        switch (className) {
            case "Archer":
                return "Unité de tir à distance précise";
            case "Cavalier":
                return "Unité montée rapide et mobile";
            case "Guerrier":
                return "Combattant robuste au corps à corps";
            case "Paladin":
                return "Guerrier sacré avec des capacités de soutien";
            case "Croisé":
                return "Guerrier d'élite humain";
            case "Brise Fer":
                return "Nain spécialisé contre les armures";
            case "Ingénieur guerre":
                return "Nain utilisant des machines de guerre";
            case "Maitre Pierre":
                return "Nain expert en constructions défensives";
            case "Berserker":
                return "Orc enragé aux attaques puissantes";
            case "Seigneur Guerre":
                return "Leader orc inspirant";
            case "Ecorcheur":
                return "Shorgul rapide et vicieux";
            case "Maitre Poison":
                return "Shorgul utilisant des toxines";
            case "Tourmenteur Sanguinaire":
                return "Shorgul terrifiant";
            case "Briseur Rampart":
                return "Kragmor destructeur de défenses";
            case "Titan Explosif":
                return "Kragmor massif et explosif";
            default:
                return "Unité spéciale de la race " + race;
        }
    }

    private Font loadGameFont(float size) {
        try {
            return Font.createFont(Font.TRUETYPE_FONT, new java.io.File("ressources/data/fonts/typo.TTF"))
                    .deriveFont(size);
        } catch (Exception e) {
            return new Font("Serif", Font.BOLD, (int) size);
        }
    }

    private static class TalentBackgroundPanel extends AbstractMenuView {
        public TalentBackgroundPanel() {
            setLayout(new BorderLayout());
            setBackgroundImage("ressources/data/images/bg/Tree.png");
        }
    }

}