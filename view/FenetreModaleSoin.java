package view;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import model.entities.unites.Unite;
import model.entities.unites.races.Elfe;
import model.entities.Ecran;

public class FenetreModaleSoin extends JDialog {
    private final Unite soigneur;
    private final Unite cible;
    private final GameMapPanel gameMapPanel;
    private final Ecran ecran;

    public FenetreModaleSoin(Unite soigneur, Unite cible, GameMapPanel gameMapPanel, Ecran ecran) {
        super((JFrame) null, "Soin", true);
        this.soigneur = soigneur;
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
                duoPanel.add(createUniteDisplay(soigneur, true));
                duoPanel.add(createSeparatorPanel());
                duoPanel.add(createUniteDisplay(cible, false));

                JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
                buttonPanel.setOpaque(false);

                JButton healButton = new JButton("Soigner");
                JButton cancelButton = new JButton("Annuler");

                styleWoodButton(healButton);
                styleWoodButton(cancelButton);

                healButton.addActionListener(e -> executerSoin());
                cancelButton.addActionListener(e -> {
                    setVisible(false);
                    dispose();
                });

                buttonPanel.add(healButton);
                buttonPanel.add(cancelButton);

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

    private JPanel createUniteDisplay(Unite unite, boolean isSoigneur) {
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

        panel.add(nameLabel);
        panel.add(pvLabel);

        if (isSoigneur && unite.getRaceUnite() instanceof Elfe elfe) {
            JLabel soinLabel = new JLabel("Soins restants: " + elfe.getSoinsRestants(), JLabel.CENTER);
            soinLabel.setFont(new Font("Verdana", Font.PLAIN, 18));
            soinLabel.setForeground(textColor);
            soinLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            panel.add(soinLabel);
        }

        // Ajout propre du sprite
        JPanel spritePanel = createSpritePanel(unite);
        panel.add(Box.createVerticalStrut(20));
        panel.add(spritePanel);
        panel.add(Box.createVerticalStrut(10));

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

    private void executerSoin() {
        if (!(soigneur.getRaceUnite() instanceof Elfe elfe)) {
            setVisible(false);
            dispose();
            return;
        }

        if (cible.getHp() >= cible.getMaxHp()) {
            new FenetreAlertePVMax(this);
            setVisible(false);
            dispose();
            return;
        }
        

        if (!elfe.canHeal()) {
            JOptionPane.showMessageDialog(this, "Le soigneur elfe ne peut plus soigner ce tour.");
            setVisible(false);
            dispose();
            return;
        }

        int soin = (int) (cible.getMaxHp() * 0.1);
        cible.soigner(soin);
        elfe.consommerSoin();
        System.out.println(soigneur.getNom() + " a soigné " + cible.getNom() + " (+" + soin + " PV)");

        gameMapPanel.repaint();
        dispose();
    }

    private void styleWoodButton(JButton button) {
        button.setFocusPainted(false);
        button.setFont(new Font("Serif", Font.BOLD, 18));
        button.setBackground(new Color(156, 102, 31));
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(101, 67, 33), 2),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)));
    }

    private JPanel createSpritePanel(Unite unite) {
        BufferedImage sprite = unite.getSprite();

        JLabel imageLabel = (sprite != null)
                ? new JLabel(new ImageIcon(sprite), JLabel.CENTER)
                : new JLabel("Image manquante", JLabel.CENTER);
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setVerticalAlignment(SwingConstants.BOTTOM);

        JPanel spritePanel = new JPanel(new BorderLayout());
        spritePanel.setOpaque(false);
        spritePanel.setPreferredSize(new Dimension(180, 220)); // à adapter à la taille du sprite
        spritePanel.add(imageLabel, BorderLayout.CENTER);

        return spritePanel;
    }

}
