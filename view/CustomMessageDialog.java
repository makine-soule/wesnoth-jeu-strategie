package view;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.Objects;

public class CustomMessageDialog extends JDialog {

    public CustomMessageDialog(Window parent, String message) {
        super(parent, "Message", ModalityType.APPLICATION_MODAL);
        setUndecorated(true);
        setSize(400, 180);
        setLocationRelativeTo(parent);

        AbstractMenuView panel = new AbstractMenuView() {
            {
                setLayout(new BorderLayout(10, 10));
                setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                setBackgroundImage("ressources/data/images/bg/bois.png");

                JLabel label = new JLabel(message, JLabel.CENTER);
                label.setFont(loadGameFont(16f));
                label.setForeground(Color.YELLOW);
                add(label, BorderLayout.CENTER);

                JButton okButton = new JButton("OK");
                styleWoodButton(okButton);
                okButton.setPreferredSize(new Dimension(100, 35));
                okButton.addActionListener(e -> dispose());

                JPanel buttonPanel = new JPanel();
                buttonPanel.setOpaque(false);
                buttonPanel.add(okButton);
                add(buttonPanel, BorderLayout.SOUTH);
            }
        };

        setContentPane(panel);
    }

    public static void afficher(Component parent, String message) {
        Window window = SwingUtilities.getWindowAncestor(parent);
        new CustomMessageDialog(window, message).setVisible(true);
    }

    private static Font loadGameFont(float size) {
        try {
            return Font.createFont(Font.TRUETYPE_FONT,
                    new java.io.File("ressources/data/fonts/typo.TTF")).deriveFont(size);
        } catch (Exception e) {
            return new Font("Serif", Font.BOLD, (int) size);
        }
    }

    private static void styleWoodButton(JButton button) {
        button.setFont(loadGameFont(14f));
        button.setBackground(new Color(156, 102, 31));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(new Color(101, 67, 33), 2));
    }
}
