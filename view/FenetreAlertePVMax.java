package view;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;

public class FenetreAlertePVMax extends JDialog {

    public FenetreAlertePVMax(Window parent) {
        super(parent, "PV max", ModalityType.APPLICATION_MODAL);

        AbstractMenuView contenu = new AbstractMenuView() {
            {
                setLayout(new BorderLayout());
                setBackgroundImage("ressources/data/images/bg/bois.png");
                setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

                // === MESSAGE CENTRÉ ===
                JLabel message = new JLabel("Cette unité a déjà tous ses PV");
                Font rinFont = FontLoader.loadFont("ressources/data/fonts/typo.TTF", 22f); // adapte le chemin si besoin
                message.setFont(rinFont);

                message.setForeground(new Color(255, 255, 100));
                message.setHorizontalAlignment(SwingConstants.CENTER);
                add(message, BorderLayout.CENTER);

                // === BOUTON EN BAS SUR PETIT PANNEAU CENTRÉ ===
                JPanel buttonWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
                buttonWrapper.setOpaque(false);

                JPanel southPanel = new JPanel() {
                    private final Image bg = new ImageIcon("ressources/data/images/ui/bois.png").getImage();

                    @Override
                    protected void paintComponent(Graphics g) {
                        g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
                        super.paintComponent(g);
                    }
                };
                southPanel.setOpaque(false);
                southPanel.setPreferredSize(new Dimension(120, 40));
                southPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 5));

                JButton okButton = new JButton("OK");
                styleWoodButton(okButton);
                okButton.setPreferredSize(new Dimension(90, 28));
                okButton.addActionListener(e -> dispose());

                southPanel.add(okButton);
                buttonWrapper.add(southPanel);

                add(buttonWrapper, BorderLayout.SOUTH);
            }
        };

        setUndecorated(true);
        setContentPane(contenu);
        setSize(400, 180);
        setLocationRelativeTo(parent);
        setVisible(true);
    }

    public class FontLoader {
        public static Font loadFont(String path, float size) {
            try {
                Font font = Font.createFont(Font.TRUETYPE_FONT, new File(path));
                return font.deriveFont(size);
            } catch (FontFormatException | IOException e) {
                System.err.println("Erreur chargement de la police : " + e.getMessage());
                return new Font("Serif", Font.PLAIN, (int) size); // fallback
            }
        }
    }
}
