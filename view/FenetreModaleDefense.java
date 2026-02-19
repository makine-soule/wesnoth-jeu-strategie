package view;

import javax.swing.*;
import java.awt.*;
import java.io.File;

import model.entities.unites.Unite;
import model.entities.Village;

public class FenetreModaleDefense extends JDialog {

    public FenetreModaleDefense(Unite unite, Village village, GameMapPanel gameMapPanel) {
        super((JFrame) null, "Renforcer la défense", true);

        AbstractMenuView contenu = new AbstractMenuView() {
            {
                setLayout(new BorderLayout(15, 15));
                setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                setBackgroundImage("ressources/data/images/bg/Vs.png");

                JPanel centerPanel = new JPanel(new GridLayout(1, 3, 10, 10));
                centerPanel.setOpaque(false);
                centerPanel.add(createUnitePanel(unite));

                JPanel buttonPanel = new JPanel(new BorderLayout());
                buttonPanel.setOpaque(false);

                JButton btnRenforcer = new JButton("Oui");
                JButton btnRetour = new JButton("Non");

                styleWoodButton(btnRenforcer);
                styleWoodButton(btnRetour);

                btnRenforcer.setPreferredSize(new Dimension(150, 40));
                btnRetour.setPreferredSize(new Dimension(150, 40));

                btnRenforcer.addActionListener(e -> {
                    village.augmenterDefense(10);
                    dispose();
                });

                btnRetour.addActionListener(e -> dispose());

                buttonPanel.add(btnRenforcer, BorderLayout.WEST);
                buttonPanel.add(btnRetour, BorderLayout.EAST);

                add(centerPanel, BorderLayout.CENTER);
                add(buttonPanel, BorderLayout.SOUTH);
            }
        };

        setContentPane(contenu);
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

    private JPanel createUnitePanel(Unite unite) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        // === Titre personnalisé ===
        JLabel titleLabel = new JLabel("Renforcer la défense du village", JLabel.CENTER);
        try {
            Font customFont = Font.createFont(Font.TRUETYPE_FONT, new File("ressources/data/fonts/typo.TTF"))
                    .deriveFont(28f);
            titleLabel.setFont(customFont);
        } catch (Exception e) {
            titleLabel.setFont(new Font("Serif", Font.BOLD, 28));
            System.err.println("Police non chargée : " + e.getMessage());
        }
        titleLabel.setForeground(new Color(255, 215, 0)); // Jaune doré
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // === Données du nain ===
        JLabel nameLabel = new JLabel(unite.getNom(), JLabel.CENTER);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 20));
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel imageLabel = new JLabel(new ImageIcon(unite.getSprite()), JLabel.CENTER);
        imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // === Ajout dans le bon ordre ===
        panel.add(Box.createVerticalGlue());
        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(20));
        panel.add(nameLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(imageLabel);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private void centreFenetre() {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        setLocation(
                (screenSize.width - getWidth()) / 2,
                (screenSize.height - getHeight()) / 2);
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
}