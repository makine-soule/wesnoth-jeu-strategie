package view;

//Importation pour gerer l'interface graphique 
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

//Pour charger la police de Tolkien
import java.io.File;

//Cette classe abstraite sert de base pour les menus(principal et de parametres)
public abstract class AbstractMenuView extends JPanel {
    // Image de fond du menu (taverne, menu principal, etc.)
    protected Image backgroundImage;

    public AbstractMenuView() {
        setLayout(new BorderLayout());
    }

    public void setBackgroundImage(String path) {
        this.backgroundImage = new ImageIcon(path).getImage();
        repaint();
    }

    protected void styleWoodButton(JButton button) {
        // Charge l'image pour le bois des boutons
        ImageIcon boisTexture = new ImageIcon("ressources/data/images/ui/bois.png");
        Image scaled = boisTexture.getImage().getScaledInstance(200, 80, Image.SCALE_SMOOTH); // taille maximale
        boisTexture = new ImageIcon(scaled);

        // Applique l'image
        button.setIcon(boisTexture);
        button.setHorizontalTextPosition(SwingConstants.CENTER);
        button.setVerticalTextPosition(SwingConstants.CENTER);
        // Supprime le fond systeme et les bordures
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        // Charge la police style Tolkien et lui donne un style
        try {
            Font customFont = Font.createFont(Font.TRUETYPE_FONT, new File("ressources/data/fonts/typo.TTF"))
                    .deriveFont(26f);
            button.setFont(customFont);
        } catch (Exception e) {
            // Si echec, retour en Serif
            button.setFont(new Font("Serif", Font.BOLD, 26));
            System.err.println("Police fantasy non trouvée.");
        }

        // Dimension et couleur des boutons
        button.setForeground(new Color(255, 215, 0));
        button.setPreferredSize(new Dimension(300, 90)); // uniforme pour tous

        // Effet de survol(blanc si survole, or sinon)
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setForeground(Color.WHITE);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setForeground(new Color(255, 215, 0));
            }
        });
    }

    // redefinit le rendu du composant pour qu'il s'integre
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }

    // Charge la police
    protected Font loadGameFont(float size) {
        try {
            return Font.createFont(Font.TRUETYPE_FONT, new File("ressources/data/fonts/typo.TTF")).deriveFont(size);
        } catch (Exception e) {
            System.err.println("Police fantasy non trouvée.");
            return new Font("Serif", Font.BOLD, (int) size);
        }
    }

    protected ImageIcon resizeIcon(String path, int width, int height) {
        ImageIcon icon = new ImageIcon(path);
        Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }
}