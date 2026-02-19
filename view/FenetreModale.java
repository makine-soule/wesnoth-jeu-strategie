package view;

import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;

import controller.GameController;
import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.Joueur;
import model.entities.Village;
import javax.swing.plaf.basic.BasicComboBoxUI;

public class FenetreModale extends JDialog {

    private Village village;
    private Joueur joueur;
    private JComboBox<String> raceComboBox;
    private JComboBox<String> classeComboBox;
    private JButton produireButton;
    private Map<String, List<String>> classesParRace;
    private GameMapPanel ecranView;
    private Ecran ecran;
    private GameController gameController;

    public FenetreModale(Village village, Joueur joueur, GameMapPanel ecran_v, Ecran ecran, GameController gameController) {
        super((JFrame) null, "Production d'unité", true);
        this.village = village;
        this.joueur = joueur;
        this.ecranView = ecran_v;
        this.ecran = ecran;
        this.gameController = gameController;

        AbstractMenuView contenu = new AbstractMenuView() {
            {
                setLayout(new BorderLayout(15, 15));
                setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                setBackgroundImage("ressources/data/images/bg/Armurerie.png");

                // === HAUT ===
                JLabel titleLabel = new JLabel("Recruter");
                titleLabel.setFont(loadGameFont(24f));
                titleLabel.setForeground(Color.YELLOW);
                add(titleLabel, BorderLayout.NORTH);

                // === CENTRE === 
                JPanel centerPanel = new JPanel(new GridLayout(1, 3, 10, 10));
                centerPanel.setOpaque(false);

                // Sprite preview
                JLabel previewSprite = new JLabel("", JLabel.CENTER);
                previewSprite.setOpaque(false);
                centerPanel.add(previewSprite);

                // ComboBox panel
                JPanel choixPanel = new JPanel(new GridLayout(4, 1, 5, 5));
                choixPanel.setOpaque(false);

                // Création et style du ComboBox de race
                raceComboBox = new JComboBox<>(
                        new String[] { "Homme", "Elfe", "Kragmors", "Nain", "Orcs", "Shorguls" });
                styliseCombo(raceComboBox);
                raceComboBox.addActionListener(e -> {
                    mettreAJourClasses();
                });
                

                classeComboBox = new JComboBox<>();
                styliseCombo(classeComboBox);

                // Création et style des labels
                JLabel raceLabel = new JLabel("Race ", JLabel.CENTER);
                raceLabel.setFont(loadGameFont(16f));
                raceLabel.setForeground(Color.YELLOW);

                JLabel classeLabel = new JLabel("Classe ", JLabel.CENTER);
                classeLabel.setFont(loadGameFont(16f));
                classeLabel.setForeground(Color.YELLOW);

                // Ajout au panel
                choixPanel.add(raceLabel);
                choixPanel.add(raceComboBox);
                choixPanel.add(classeLabel);
                choixPanel.add(classeComboBox);
                centerPanel.add(choixPanel);

                // Village panel
                JPanel villagePanel = new JPanel(new GridLayout(2, 1));
                villagePanel.setOpaque(false);
                villagePanel
                        .add(new JLabel(new ImageIcon("ressources/data/images/ui/villageDefense.png"), JLabel.CENTER));

                centerPanel.add(villagePanel);
                add(centerPanel, BorderLayout.CENTER);

                // === BAS ===
                JPanel boutonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
                boutonPanel.setOpaque(false);

                produireButton = new JButton("Appeler");
                styleWoodButton(produireButton);
                produireButton.setPreferredSize(new Dimension(160, 45));
                produireButton.addActionListener(e -> produireUnite());

                boutonPanel.add(produireButton);
                add(boutonPanel, BorderLayout.SOUTH);

                remplirClassesParRace();
                mettreAJourClasses();
            }
        };

        setContentPane(contenu);
        setPreferredSize(new Dimension(800, 500));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        setResizable(false);

        pack();
        setLocationRelativeTo(ecranView);

        setVisible(true);
    }

    private void updatePreview(JLabel previewLabel) {
        String race = (String) raceComboBox.getSelectedItem();
        String classe = (String) classeComboBox.getSelectedItem();
        if (race != null && classe != null) {
            String path = "ressources/data/images/" + race.toLowerCase() + "/" + classe + ".png";
            previewLabel.setIcon(new ImageIcon(path));
        }
    }

    private void mettreAJourTexteBouton(String race, String classe) {
        if (race != null && classe != null) {
            int coutUnite = calculerCout(race, classe, village.getRaceUniteConquerante().getNomRace());
            produireButton.setText(coutUnite + "G");
            produireButton.setEnabled(joueur.getNbGemmes() >= coutUnite);
        }
    }

    /**
     * Initialise les différentes classes disponibles pour chaque race.
     */
    private void remplirClassesParRace() {
        classesParRace = new HashMap<>();
        classesParRace.put("Elfe", Arrays.asList("Archer", "Super Archer", "Tireur Delite", "Chasseur Fantome",
                "Cavalier", "Super Cavalier", "Chevalier", "Super Chevalier"));
        classesParRace.put("Homme", Arrays.asList("Archer", "Super Archer", "Cavalier", "Super Cavalier", "Chevalier",
                "Super Chevalier", "Croisé", "Paladin"));
        classesParRace.put("Nain", Arrays.asList("Brise Fer", "Ingénieur guerre", "Maitre Pierre"));
        classesParRace.put("Orcs",
                Arrays.asList("Berserker", "Destructeur Sauvage", "Cavalier", "Super Cavalier", "Seigneur Guerre"));
        classesParRace.put("Shorguls", Arrays.asList("Maitre Poison", "Tourmenteur Sanguinaire"));
        classesParRace.put("Kragmors", Arrays.asList("Briseur Rampart", "Titan Explosif"));
    }

    private void mettreAJourClasses() {
        classeComboBox.removeAllItems();
        String raceChoisie = (String) raceComboBox.getSelectedItem();
        if (raceChoisie != null) {
            for (String classe : classesParRace.get(raceChoisie)) {
                if (joueur.isClassUnlocked(classe)) {
                    classeComboBox.addItem(classe);
                }
            }
        }
    }

    private void produireUnite() {
        String race = (String) raceComboBox.getSelectedItem();
        String classe = (String) classeComboBox.getSelectedItem();
        int cout = calculerCout(village.getRaceUniteConquerante().getNomRace(), classe, race);

        List<Coordonnees> zoneInfluence = village.getZoneInfluence();

        // Filtrer les cases libres avant de tenter de les sélectionner
        List<Coordonnees> casesLibres = new ArrayList<>();
        for (Coordonnees c : zoneInfluence) {
            if (ecran.getCase(c.getCordX(), c.getCordY()).getObjet() == null) {
                casesLibres.add(c);
            }
        }

        if (casesLibres.isEmpty()) {
            CustomMessageDialog.afficher(FenetreModale.this, "Aucune place disponible");


            return;
        }

        if (!joueur.canBuildUnite(cout)) {
            CustomMessageDialog.afficher(FenetreModale.this, "Pas assez de gemmes");


            return;
        }

        if (classe == null) {
            CustomMessageDialog.afficher(FenetreModale.this, "Aucune classe sélectionnée");


            return;
        }

        Coordonnees coordLibre = casesLibres.get(new Random().nextInt(casesLibres.size()));
        joueur.recruitUnit(race, classe, coordLibre, cout);
        JOptionPane.showMessageDialog(this,
                "Unité produite en " + coordLibre.getCordX() + ", " + coordLibre.getCordY() + " !");
        dispose();
    }

    private int calculerCout(String raceJoueur, String classe, String raceUnite) {
        Map<String, Map<String, Integer>> tableAffinites = new HashMap<>();
        tableAffinites.put("Homme", Map.of("Homme", 8, "Elfe", 9, "Kragmors", 10, "Nain", 10, "Orcs", 11, "Shorguls", 10));
        tableAffinites.put("Elfe", Map.of("Homme", 9, "Elfe", 8, "Kragmors", 11, "Nain", 10, "Orcs", 12, "Shorguls", 11));
        tableAffinites.put("Kragmors",
                Map.of("Homme", 10, "Elfe", 11, "Kragmors", 8, "Nain", 10, "Orcs", 9, "Shorguls", 10));
        tableAffinites.put("Nain", Map.of("Homme", 10, "Elfe", 10, "Kragmors", 10, "Nain", 8, "Orcs", 11, "Shorguls", 10));
        tableAffinites.put("Orcs", Map.of("Homme", 11, "Elfe", 12, "Kragmors", 9, "Nain", 11, "Orcs", 8, "Shorguls", 9));
        tableAffinites.put("Shorguls",
                Map.of("Homme", 10, "Elfe", 11, "Kragmors", 10, "Nain", 10, "Orcs", 9, "Shorguls", 8));

        int coeff = tableAffinites.get(raceJoueur).get(raceUnite);
        int base = gameController.creerClasseParType(classe).getCout();
        return (base*coeff)/10;
    }

    private void styliseCombo(JComboBox<String> combo) {
        combo.setFont(loadGameFont(12f)); // Police plus petite
        combo.setForeground(new Color(255, 215, 0)); // jaune doux
        combo.setBackground(new Color(101, 67, 33)); // marron bois
        combo.setOpaque(true);
        combo.setBorder(BorderFactory.createLineBorder(new Color(156, 102, 31), 2));
        combo.setFocusable(false);

        combo.setPreferredSize(new Dimension(140, 26));


        combo.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton arrow = new JButton("▼");
                arrow.setFont(new Font("Arial", Font.BOLD, 10));
                arrow.setForeground(Color.YELLOW);
                arrow.setBackground(new Color(101, 67, 33));
                arrow.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4)); // ← marge réduite
                arrow.setMargin(new Insets(0, 2, 0, 2)); // ← padding réduit
                arrow.setFocusPainted(false);
                return arrow;
            }

        });
    }

    private Font loadGameFont(float size) {
        try {
            return Font.createFont(Font.TRUETYPE_FONT, new java.io.File("ressources/data/fonts/typo.TTF"))
                    .deriveFont(size);
        } catch (Exception e) {
            return new Font("Serif", Font.BOLD, (int) size); // fallback si typo.TTF introuvable
        }
    }

    
}
