package view;

import java.awt.*;
import javax.swing.*;
import model.entities.Ecran;

public class MiniMapPanel extends JPanel {
    private Ecran ecran;
    private GameView gameView;
    
    public MiniMapPanel(GameView gameView) {
        this.gameView = gameView;
        setPreferredSize(new Dimension(200, 150));
        setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (ecran != null) {
            // Implémentation simplifiée de la minimap
            int cellSize = Math.min(getWidth()/ecran.getLargeur(), getHeight()/ecran.getHauteur());
            
            for (int y = 0; y < ecran.getHauteur(); y++) {
                for (int x = 0; x < ecran.getLargeur(); x++) {
                    // Dessiner les cases et unités en miniature
                    // (similaire à EcranView mais simplifié)
                }
            }
        }
    }
    
    public void updateEcran(Ecran ecran) {
        this.ecran = ecran;
        repaint();
    }
}