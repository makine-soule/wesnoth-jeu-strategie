package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;
import model.entities.Joueur;
import model.sound.AudioPlayer;

public class VictoryView extends AbstractMenuView {

    private boolean musicAlreadyPlayed = false;

    public VictoryView(Joueur winner, List<Joueur> allPlayers, Runnable menuCallback) {
        setLayout(new BorderLayout());
        setBackgroundImage("ressources/data/images/bg/Credit.png");

        // === Titre de victoire ===
        JLabel victoryLabel = new JLabel(" Victoire de " + winner.getName(), SwingConstants.CENTER);
        victoryLabel.setFont(loadGameFont(36f));
        victoryLabel.setForeground(new Color(255, 215, 0)); // Jaune doré
        victoryLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(victoryLabel, BorderLayout.NORTH);

        // === Statistiques ===
        JPanel statsPanel = new JPanel();
        statsPanel.setLayout(new BoxLayout(statsPanel, BoxLayout.Y_AXIS));
        statsPanel.setOpaque(false);

        JLabel classementLabel = new JLabel(" Classement des joueurs ", SwingConstants.CENTER);
        classementLabel.setFont(loadGameFont(22f));
        classementLabel.setForeground(Color.WHITE);
        classementLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statsPanel.add(classementLabel);
        statsPanel.add(Box.createVerticalStrut(15));

        allPlayers.sort((a, b) -> b.getVillagesConquis().size() - a.getVillagesConquis().size());
        for (int i = 0; i < allPlayers.size(); i++) {
            Joueur j = allPlayers.get(i);
            String stats = String.format(
                    "%d. %s  Villages  %d Kills  %d",
                    i + 1, j.getName(), j.getVillagesConquis().size(), j.getNbrEnnemiAbattu());
            JLabel statLabel = new JLabel(stats, SwingConstants.CENTER);
            statLabel.setFont(loadGameFont(18f));
            statLabel.setForeground(Color.WHITE);
            statLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            statsPanel.add(statLabel);
            statsPanel.add(Box.createVerticalStrut(10));
        }

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        centerPanel.add(statsPanel);

        add(centerPanel, BorderLayout.CENTER);

        // === Bouton Retour menu ===
        JButton retourMenu = new JButton("Revenir au Menu");
        styleWoodButton(retourMenu);
        retourMenu.setAlignmentX(Component.CENTER_ALIGNMENT);
        retourMenu.addActionListener((ActionEvent e) -> {
            if (menuCallback != null)
                menuCallback.run();
        });

        JPanel bottomPanel = new JPanel();
        bottomPanel.setOpaque(false);
        bottomPanel.add(retourMenu);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 40, 0));

        add(bottomPanel, BorderLayout.SOUTH);

        if (GameSettings.isMusicEnabled() && !musicAlreadyPlayed) {
            AudioPlayer.setMusicIfEnabled("ressources/sons/musics/CreditVictoire.wav"); // Ton fichier de musique
            musicAlreadyPlayed = true;
        }
        retourMenu.addActionListener((ActionEvent e) -> {
            AudioPlayer.stopMusic(); // stoppe la musique de victoire
            musicAlreadyPlayed = false;
            if (GameSettings.isMusicEnabled()) {
                AudioPlayer.setMusicIfEnabled("ressources/sons/musics/CreditVictoire.wav");
            }
            if (menuCallback != null)
                menuCallback.run();
        });

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "retourMenu");
        getActionMap().put("retourMenu", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                AudioPlayer.stopMusic();
                musicAlreadyPlayed = false;
                if (GameSettings.isMusicEnabled()) {
                    AudioPlayer.setMusicIfEnabled("ressources/sons/musics/CreditVictoire.wav");
                }
                if (menuCallback != null)
                    menuCallback.run();
            }
        });

    }
}
