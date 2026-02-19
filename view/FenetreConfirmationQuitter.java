package view;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;

public class FenetreConfirmationQuitter extends JDialog {

    public FenetreConfirmationQuitter(Window parent, Runnable onConfirm) {
        super(parent, "Quitter la partie", ModalityType.APPLICATION_MODAL);

        AbstractMenuView contenu = new AbstractMenuView() {
            {
                setLayout(new BorderLayout());
                setBackgroundImage("ressources/data/images/bg/bois.png");
                setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

                // === MESSAGE CENTRÉ ===
                JLabel message = new JLabel("Retourner au Menu");
                Font rinFont = loadFont("ressources/data/fonts/typo.TTF", 26f);
                message.setFont(rinFont);
                message.setForeground(new Color(255, 255, 100));
                message.setHorizontalAlignment(SwingConstants.CENTER);
                add(message, BorderLayout.CENTER);

                // === PANEL DES BOUTONS EN BAS ===
                JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 20));
                buttonPanel.setOpaque(false);

                JButton okButton = new JButton("Oui");
                JButton cancelButton = new JButton("Non");

                styleWoodButton(okButton);
                styleWoodButton(cancelButton);

                okButton.setPreferredSize(new Dimension(180, 70));
                cancelButton.setPreferredSize(new Dimension(180, 70));

                okButton.addActionListener(e -> {
                    dispose();
                    onConfirm.run();
                });

                cancelButton.addActionListener(e -> dispose());

                buttonPanel.add(okButton);
                buttonPanel.add(cancelButton);

                add(buttonPanel, BorderLayout.SOUTH);
            }
        };

        setUndecorated(true);
        setContentPane(contenu);
        setSize(720, 360);

        setLocationRelativeTo(parent);
        setVisible(true);
    }

    private void styleWoodButton(JButton button) {
        Font font = loadFont("ressources/data/fonts/typo.TTF", 20f);
        button.setFont(font);
        button.setFocusPainted(false);
        button.setBackground(new Color(156, 102, 31));
        button.setForeground(new Color(255, 255, 100));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(101, 67, 33), 2),
                BorderFactory.createEmptyBorder(4, 12, 4, 12)));
    }

    private Font loadFont(String path, float size) {
        try {
            return Font.createFont(Font.TRUETYPE_FONT, new File(path)).deriveFont(size);
        } catch (FontFormatException | IOException e) {
            System.err.println("Erreur chargement de la police : " + e.getMessage());
            return new Font("Serif", Font.PLAIN, (int) size);
        }
    }
}
