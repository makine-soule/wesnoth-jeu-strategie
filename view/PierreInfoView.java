package view;

import controller.GameController;
import main.MainApplication;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class PierreInfoView extends AbstractMenuView {

    public PierreInfoView(MainApplication mainApp, GameController controller) {
        super();
        setBackgroundImage("ressources/data/images/bg/PierreDiscute.png");
        setLayout(new BorderLayout());

        // Bouton Menu
        JButton retour = new JButton("Menu");
        styleWoodButton(retour);
        retour.addActionListener(e -> mainApp.afficherVue("Home"));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 40));
        bottom.setOpaque(false);
        bottom.add(retour);
        add(bottom, BorderLayout.SOUTH);

        // Ajout du raccourci clavier ECHAP pour revenir au menu
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "retourMenu");
        getActionMap().put("retourMenu", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mainApp.afficherVue("Home");
            }
        });
    }
}
