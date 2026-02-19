package view;

import controller.GameController;
import main.MainApplication;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class TutorialView extends AbstractMenuView {
    private JButton menuButton;

    public TutorialView(MainApplication mainApp, GameController controller) {
        super();
        setBackgroundImage("ressources/data/images/bg/table1.png");
        setLayout(new BorderLayout());

        // Création du bouton "Menu"
        menuButton = new JButton("Menu");
        styleWoodButton(menuButton);
        menuButton.addActionListener(e -> {
            mainApp.afficherVue("Home"); // Revient au menu principal
        });

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 40));
        bottom.setOpaque(false);
        bottom.add(menuButton);

        add(bottom, BorderLayout.SOUTH);

        // Raccourci ÉCHAP pour revenir au menu principal
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "backToPrevious");
        getActionMap().put("backToPrevious", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mainApp.afficherVue("Home");
            }
        });
    }
}


