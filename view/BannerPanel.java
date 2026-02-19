package view;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.File;

public class BannerPanel extends JPanel {

    public enum BannerType { INFO, WARNING, DANGER }

    private final JLabel messageLabel;
    private float alpha = 0f;
    private Timer fadeInTimer;
    private Timer fadeOutTimer;
    private Timer autoHideTimer;

    public BannerPanel() {
        setLayout(new BorderLayout());
        setOpaque(false); // Laisse paintComponent gérer la transparence

        setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(255, 215, 0), 2, true),
            BorderFactory.createEmptyBorder(10, 25, 10, 25)
        ));

        setPreferredSize(new Dimension(600, 48));

        // === Label ===
        messageLabel = new JLabel("", SwingConstants.CENTER);
        messageLabel.setForeground(new Color(255, 215, 0));
        try {
            Font fantasyFont = Font.createFont(Font.TRUETYPE_FONT, new File("ressources/data/fonts/typo.TTF"))
                                   .deriveFont(22f);
            messageLabel.setFont(fantasyFont);
        } catch (Exception e) {
            messageLabel.setFont(new Font("Serif", Font.BOLD, 22));
        }

        add(messageLabel, BorderLayout.CENTER);
    }

    public void showBanner(String message, BannerType type, int durationMs) {
        // Fond + couleur selon type
        Color bg;
        Color fg;
        switch (type) {
            case INFO -> {
                bg = new Color(25, 25, 35);
                fg = new Color(200, 200, 255);
            }
            case WARNING -> {
                bg = new Color(40, 30, 10);
                fg = new Color(255, 215, 0);
            }
            case DANGER -> {
                bg = new Color(60, 20, 20);
                fg = new Color(255, 100, 100);
            }
            default -> {
                bg = Color.DARK_GRAY;
                fg = Color.WHITE;
            }
        }

        setBackground(bg);
        messageLabel.setForeground(fg);
        messageLabel.setText(message);

        // Stoppe d'anciennes animations
        if (fadeInTimer != null) fadeInTimer.stop();
        if (fadeOutTimer != null) fadeOutTimer.stop();
        if (autoHideTimer != null) autoHideTimer.stop();

        alpha = 0f;
        setVisible(true);

        // === FADE IN ===
        fadeInTimer = new Timer(15, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                alpha += 0.05f;
                if (alpha >= 1f) {
                    alpha = 1f;
                    fadeInTimer.stop();

                    // Auto hide après le délai
                    autoHideTimer = new Timer(durationMs, evt -> fadeOut());
                    autoHideTimer.setRepeats(false);
                    autoHideTimer.start();
                }
                repaint();
            }
        });
        fadeInTimer.start();
    }

    private void fadeOut() {
        fadeOutTimer = new Timer(15, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                alpha -= 0.05f;
                if (alpha <= 0f) {
                    alpha = 0f;
                    fadeOutTimer.stop();
                    setVisible(false);
                }
                repaint();
            }
        });
        fadeOutTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (alpha == 0f) return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Dessine fond + bordure arrondie
        Shape round = new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20);
        g2.setColor(getBackground());
        g2.fill(round);

        super.paintComponent(g2);
        g2.dispose();
    }
}
