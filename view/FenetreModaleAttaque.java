package view;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import model.entities.unites.Unite;
import model.entities.Ecran;
import model.entities.unites.classes.Titan_Explosif;

public class FenetreModaleAttaque extends JDialog {
    private final Unite attaquant;
    private final Unite cible;
    private final GameMapPanel gameMapPanel;
    private final Ecran ecran;

    public FenetreModaleAttaque(Unite attaquant, Unite cible, GameMapPanel gameMapPanel, Ecran ecran) {
        super((JFrame) null, "Combat", true);
        this.attaquant = attaquant;
        this.cible = cible;
        this.gameMapPanel = gameMapPanel;
        this.ecran = ecran;

        AbstractMenuView contenu = new AbstractMenuView() {
            {
                setLayout(new BorderLayout(15, 15));
                setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                setBackgroundImage("ressources/data/images/bg/Vs.png");

                JPanel duoPanel = new JPanel(new GridLayout(1, 3, 10, 10));
                duoPanel.setOpaque(false);
                duoPanel.add(createUniteDisplay(attaquant, true));
                duoPanel.add(createSeparatorPanel());
                duoPanel.add(createUniteDisplay(cible, false));

                JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
                buttonPanel.setOpaque(false);

                JButton attackButton = new JButton("Attaquer");
                JButton cancelButton = new JButton("Annuler");

                styleWoodButton(attackButton);
                styleWoodButton(cancelButton);

                attackButton.addActionListener(e -> executerAttaque(false));
                cancelButton.addActionListener(e -> {
                    setVisible(false);
                    dispose();
                });

                buttonPanel.add(attackButton);
                buttonPanel.add(cancelButton);

                if (attaquant.getClasseUnite() instanceof Titan_Explosif titan && titan.peutSeFaireExploser(attaquant)) {
                    JButton explodeButton = new JButton("EXPLOSER!");
                    styleWoodButton(explodeButton);
                    explodeButton.setForeground(Color.RED);
                    explodeButton.addActionListener(e -> executerAttaque(true));
                    buttonPanel.add(explodeButton);
                }

                add(duoPanel, BorderLayout.CENTER);
                add(buttonPanel, BorderLayout.SOUTH);
            }
        };

        setPreferredSize(new Dimension(800, 500));
        setUndecorated(true);
        getRootPane().setWindowDecorationStyle(JRootPane.NONE);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setResizable(false);
        setContentPane(contenu);

        pack();
        setLocationRelativeTo(gameMapPanel);
        setVisible(true);
    }

    private JPanel createUniteDisplay(Unite unite, boolean isAttaquant) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        Color textColor = new Color(30, 30, 30);

        JLabel nameLabel = new JLabel("<html>" + unite.getClasseUnite().getNomclasse() + "<br>" + unite.getRaceUnite().getNomRace() + "</html>", JLabel.CENTER);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 20));
        nameLabel.setForeground(textColor);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel pvLabel = new JLabel("PV: " + unite.getHp() + "/" + unite.getMaxHp(), JLabel.CENTER);
        pvLabel.setFont(new Font("Verdana", Font.PLAIN, 18));
        pvLabel.setForeground(textColor);
        pvLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel atkLabel = new JLabel("ATK: " + unite.getAtk(), JLabel.CENTER);
        atkLabel.setFont(new Font("Verdana", Font.PLAIN, 18));
        atkLabel.setForeground(textColor);
        atkLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(nameLabel);
        panel.add(pvLabel);
        panel.add(atkLabel);

        BufferedImage sprite = unite.getSprite();
        JLabel imageLabel = (sprite != null)
                ? new JLabel(new ImageIcon(sprite), JLabel.CENTER)
                : new JLabel("Image manquante", JLabel.CENTER);
        imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel imageWrapper = new JPanel(new BorderLayout());
        imageWrapper.setOpaque(false);
        imageWrapper.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));
        imageWrapper.add(imageLabel, BorderLayout.CENTER);

        panel.add(imageWrapper);
        return panel;
    }

    private JPanel createSeparatorPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        JSeparator separator = new JSeparator(SwingConstants.VERTICAL);
        separator.setPreferredSize(new Dimension(2, 250));
        separator.setForeground(Color.GRAY);
        panel.add(separator);
        return panel;
    }

    private void executerAttaque(boolean autoDestruction) {
        if (autoDestruction && attaquant.getClasseUnite() instanceof Titan_Explosif titan) {
            titan.declencherAutoDestruction(ecran, attaquant);
            attaquant.detruire();
        } else {
            attaquant.getClasseUnite().attaqueClasse(ecran, attaquant, cible, false);
            if (cible.getHp() > 0 && cible.getAttackRangeCells(ecran).contains(attaquant.getCoordonnees())) {
                cible.getClasseUnite().attaqueClasse(ecran, cible, attaquant, true);
            }
        }
        gameMapPanel.repaint();
        dispose();
    }
}
