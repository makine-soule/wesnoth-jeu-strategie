package view;

import controller.GameController;
import controller.GameLogic;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.awt.image.BufferedImage;

import javax.imageio.ImageIO;
import javax.swing.*;
import model.entities.Case;
import model.entities.Coordonnees;
import model.entities.Ecran;
import model.entities.Joueur;
import model.entities.Objet;
import model.entities.Terrain;
import model.entities.Village;
import model.entities.unites.Unite;
import model.entities.unites.classes.Archer;
import model.entities.unites.races.Elfe;

import java.awt.event.ActionEvent;

/**
 * Panneau principal d'affichage de la carte de jeu avec gestion des
 * interactions
 * 
 * @responsibility Affiche la carte, gère zoom/sélection/mouvements/attaques
 * @components Intègre Ecran, GameLogic, GameController
 * @thread-safety Utilise Timer pour vérification état unités (30ms)
 */
public class GameMapPanel extends AbstractMenuView {
    private Ecran ecran;
    private GameLogic gameLogic;
    private GameView gameView;
    protected Unite selectedUnite;
    protected Unite temporaryUnite;
    private GameController gameController;
    private ArrayList<Joueur> joueurs;
    private List<Coordonnees> accessibleCells;
    private List<Coordonnees> attackRangeCells;
    private Timer unitStateChecking;
    private float zoomFactor = 1.0f;
    private final String[] imagesVillage = {
            "Village_Orc.png",
            "Village_Nain.png",
            "Village_Elfe.png"
    };
    private final Map<Village, BufferedImage> villageImages = new HashMap<>();
    private Village villageSelectionne = null;

    /**
     * Initialise le panneau avec gestion des événements souris
     * 
     * @param gameView La vue parente
     * @setup Active zoom (CTRL+molette) et gestion clics
     */
    public GameMapPanel(GameView gameView) {
        this.gameView = gameView;
        this.accessibleCells = new ArrayList<>();
        this.attackRangeCells = new ArrayList<>();
        setOpaque(true);
        setBackground(Color.DARK_GRAY);

        setBackgroundImage("ressources/data/images/bg/tente2.png");

        // Gestion du zoom via la molette de la souris (CTRL + molette)
        addMouseWheelListener(new MouseWheelListener() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                if (e.isControlDown()) {
                    float zoomChange = e.getWheelRotation() * -0.1f;
                    zoomFactor = Math.max(0.5f, Math.min(zoomFactor + zoomChange, 2.0f));
                    revalidate();
                    repaint();
                }
            }
        });

        // Gestion des clics sur la carte
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleMapClick(e);
            }
        });

        setFocusable(true);
        requestFocusInWindow();

        InputMap im = this.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = this.getActionMap();

        im.put(KeyStroke.getKeyStroke('u'), "ouvrirFenetreConstruction");
        am.put("ouvrirFenetreConstruction", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (villageSelectionne != null && isJoueurOwnerVillageProduction(villageSelectionne)) {
                    gameView.afficherFenetreConstruire(villageSelectionne, ecran);
                }
            }
        });

        im.put(KeyStroke.getKeyStroke('t'), "ouvrirFenetreTalents");
        am.put("ouvrirFenetreTalents", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                gameView.openTalentTree();
            }
        });

        im.put(KeyStroke.getKeyStroke('m'), "epuiserMouvements");
        am.put("epuiserMouvements", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                gameView.getSidePanel().epuiserMouvementsUniteSelectionnee();
                repaint();
            }
        });

        im.put(KeyStroke.getKeyStroke('p'), "passerTour");
        am.put("passerTour", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (gameView != null && gameView.getGameController() != null) {
                    Joueur joueurCourant = gameView.getGameController().getPlayer();
                    if (joueurCourant != null) {
                        for (Unite unite : joueurCourant.getUnites()) {
                            unite.epuiserMouvements();
                        }
                        gameView.getGameController().turnControlling();
                        gameView.refreshPlayerInfo();
                        gameView.deselectionnerCarte();
                    }
                }
            }
        });

    }

    @Override
    public Dimension getPreferredSize() {
        Container parent = getParent();
        if (parent != null) {
            return new Dimension(
                    parent.getWidth() - 250, // - largeur sidepanel
                    parent.getHeight() - 60 // - hauteur header
            );
        }
        return new Dimension(800, 600);
    }

    /**
     * Gère les interactions utilisateur sur la carte
     * 
     * @param e Événement souris
     * @behavior Selon clic : sélection unité, mouvement, attaque ou capture village
     * @coordinated Avec GameLogic pour actions métier
     */
    private void handleMapClick(MouseEvent e) {
        if (ecran != null && gameLogic != null) {
            // Taille des cellules en fonction du zoom
            int largeur = getWidth();
            int hauteur = getHeight();

            // Calcul de la taille des cellules
            int cellWidth = (int) (largeur / (float) ecran.getLargeur() * zoomFactor);
            int cellHeight = (int) (hauteur / (float) ecran.getHauteur() * zoomFactor);
            int cellSize = Math.min(cellWidth, cellHeight);

            // Calcul des marges pour centrer la carte
            int totalMapWidth = ecran.getLargeur() * cellSize;
            int totalMapHeight = ecran.getHauteur() * cellSize;
            int marginX = Math.max(0, (largeur - totalMapWidth) / 2);
            int marginY = Math.max(0, (hauteur - totalMapHeight) / 2);

            // Calcul des coordonnées de la case en fonction du clic
            int x = (int) ((e.getX() - marginX) / (float) cellSize);
            int y = (int) ((e.getY() - marginY) / (float) cellSize);
            // System.out.printf("Clic: (%d,%d) -> Carte: (%d,%d) | Zoom: %.1f | Marges:
            // (%d,%d)%n",
            // e.getX(), e.getY(), x, y, zoomFactor, marginX, marginY);

            if (x >= 0 && x < ecran.getLargeur() && y >= 0 && y < ecran.getHauteur()) {
                Case clickedCase = ecran.getCase(x, y);

                // 1. Clic sur une unité
                if (clickedCase != null && clickedCase.getObjet() instanceof Unite) {
                    temporaryUnite = (Unite) clickedCase.getObjet();
                    gameView.afficherInfosUnite(temporaryUnite);

                    if (temporaryUnite.getProprietaire().equals(gameController.getPlayer())) {
                        // Cas spécial Elfe soigneur
                        if (selectedUnite != null
                                && selectedUnite.getRaceUnite() instanceof Elfe
                                && selectedUnite.getProprietaire().equals(gameController.getPlayer())
                                && !selectedUnite.equals(temporaryUnite)) {

                            gameView.setHealAllowed(true);
                        }
                        selectedUnite = temporaryUnite;
                        accessibleCells = selectedUnite.getAccessibleCells(ecran);
                        attackRangeCells = selectedUnite.getAttackRangeCells(ecran);
                        gameView.desafficherBoutonConstruire();
                        gameView.setAttackAllowed(false);
                    } else {
                        attackConditionCheck(selectedUnite, temporaryUnite);
                    }
                }
                // 2. Clic sur un village
                else if (clickedCase != null && clickedCase.getObjet() instanceof Village) {
                    Village village = (Village) clickedCase.getObjet();
                    villageSelectionne = village;
                    gameView.setAttackAllowed(false);

                    if (selectedUnite != null) {
                        List<Coordonnees> adjacentCells = gameLogic.getAdjacentCells(selectedUnite);
                        boolean isAdjacent = adjacentCells.contains(new Coordonnees(x, y));

                        if (selectedUnite.getProprietaire().equals(village.getConquerant())
                                && selectedUnite.getClasseUnite().canDefend()
                                && isAdjacent) {
                            System.out.println("defend");
                            gameView.afficherFenetreDefenseVillage(selectedUnite, village);
                        } else if (!selectedUnite.getProprietaire().equals(village.getConquerant())
                                && isAdjacent) {
                            gameLogic.capturerVillage(selectedUnite, village, x, y, ecran);
                        }
                    } else if (isJoueurOwnerVillageProduction(village)) {
                        gameView.afficherBoutonConstruire(village, ecran);
                    }
                    // afficher information village
                    gameView.afficherInfosVillage(village);
                }

                // 3. Clic sur une case de déplacement valide
                else if (selectedUnite != null && accessibleCells.contains(new Coordonnees(x, y))) {
                    gameLogic.moveUnite(selectedUnite, x, y);
                    gameView.afficherInfosUnite(selectedUnite);
                    selectedUnite = null;
                    accessibleCells.clear();
                    attackRangeCells.clear();
                }
                // 4. Clic ailleurs (annulation)
                else {
                    selectedUnite = null;
                    temporaryUnite = null;
                    accessibleCells.clear();
                    attackRangeCells.clear();
                    gameView.masquerInfoVillage();
                    villageSelectionne = null;
                }
                repaint();
            }
        }
    }

    /**
     * Rendu graphique principal avec système de zoom
     * 
     * @param g Contexte graphique
     * @layers 1. Terrains 2. Zones d'influence 3. Unités/Villages 4. Surbrillances
     * @feature Supporte fallback couleur si textures manquantes
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (ecran != null) {
            int largeur = getWidth();
            int hauteur = getHeight();

            // Calcul de la taille des cellules en fonction du zoom
            int cellWidth = (int) (largeur / (float) ecran.getLargeur() * zoomFactor);
            int cellHeight = (int) (hauteur / (float) ecran.getHauteur() * zoomFactor);
            int cellSize = Math.min(cellWidth, cellHeight);

            // Calcul des marges pour centrer la carte
            int totalMapWidth = ecran.getLargeur() * cellSize;
            int totalMapHeight = ecran.getHauteur() * cellSize;
            int marginX = Math.max(0, (largeur - totalMapWidth) / 2);
            int marginY = Math.max(0, (hauteur - totalMapHeight) / 2);

            // Map pour stocker les zones d'influence par joueur
            Map<Coordonnees, Color> zonesInfluence = new HashMap<>();

            // Dessin des cases de la carte
            for (int y = 0; y < ecran.getHauteur(); y++) {
                for (int x = 0; x < ecran.getLargeur(); x++) {
                    Case currentCase = ecran.getCase(x, y);
                    int xPos = marginX + x * cellSize;
                    int yPos = marginY + y * cellSize;

                    // Dessin du terrain

                    // Dessin du terrain (image ou couleur par défaut)
                    if (currentCase != null && currentCase.getTerrain() != null) {
                        Terrain terrain = currentCase.getTerrain();
                        if (terrain.getImage() != null) {
                            g.drawImage(terrain.getImage(), xPos, yPos, cellSize, cellSize, this);
                        } else {
                            g.setColor(terrain.getCouleur());
                            g.fillRect(xPos, yPos, cellSize, cellSize);
                        }
                    }

                    // Dessiner les cases accessibles en bleu
                    if (accessibleCells.contains(new Coordonnees(x, y))) {
                        g.setColor(new Color(0, 0, 255, 100));
                        g.fillRect(xPos, yPos, cellSize, cellSize);
                    }

                    // Dessiner les cases dans la portée d'attaque en rouge
                    if (attackRangeCells.contains(new Coordonnees(x, y))) {
                        g.setColor(new Color(218, 247, 166, 100));
                        int centerX = xPos + (cellSize / 4);
                        int centerY = yPos + (cellSize / 4);
                        g.fillOval(centerX, centerY, cellSize / 2, cellSize / 2);
                    }

                    // Dessiner un objet (unité ou village) si présent
                    if (currentCase != null && currentCase.getObjet() != null) {
                        Objet objet = currentCase.getObjet();

                        if (objet instanceof Unite) {
                            Unite unite = (Unite) objet;
                            BufferedImage sprite = unite.getSprite();

                            // Trouver la couleur du joueur
                            Color playerColor = unite.getProprietaire().getCouleur();
                            // 1. D'abord dessiner le fond coloré très léger (10% d'opacité)
                            g.setColor(new Color(
                                    playerColor.getRed(),
                                    playerColor.getGreen(),
                                    playerColor.getBlue(),
                                    45 // Très faible alpha pour un effet subtil
                            ));
                            g.fillRect(xPos, yPos, cellSize, cellSize);

                            // Dessiner le sprite
                            if (sprite != null) {
                                int imgWidth = cellSize - 4;
                                int imgHeight = cellSize - 4;
                                int imgX = xPos + (cellSize - imgWidth) / 2;
                                int imgY = yPos + (cellSize - imgHeight) / 2;

                                g.drawImage(sprite, imgX, imgY, imgWidth, imgHeight, this);
                            } else {
                                // Fallback si pas de sprite
                                g.setColor(playerColor);
                                int centerX = xPos + (cellSize / 4);
                                int centerY = yPos + (cellSize / 4);
                                g.fillOval(centerX, centerY, cellSize / 2, cellSize / 2);
                            }
                        }

                        // Dessiner les villages
                        if (objet instanceof Village) {
                            Village village = (Village) objet;

                            // Charger l'image si elle n'a pas encore été assignée
                            if (!villageImages.containsKey(village)) {
                                villageImages.put(village, getRandomVillageImage());
                            }

                            BufferedImage imageVillage = villageImages.get(village);

                            // Afficher l'image si elle est disponible
                            if (imageVillage != null) {
                                int imgMargin = 0; // plus de marge
                                int imgWidth = (int) (cellSize * 1.7); // 10% plus grand que la case
                                int imgHeight = (int) (cellSize * 1.7);
                                int imgX = xPos + (cellSize - imgWidth) / 2;
                                int imgY = yPos + (cellSize - imgHeight) / 2;

                                g.drawImage(imageVillage, imgX, imgY, imgWidth, imgHeight, this);
                            } else {
                                // Fallback : losange noir
                                g.setColor(Color.BLACK);
                                int[] xPoints = { xPos + cellSize / 2, xPos + cellSize, xPos + cellSize / 2, xPos };
                                int[] yPoints = { yPos, yPos + cellSize / 2, yPos + cellSize, yPos + cellSize / 2 };
                                g.fillPolygon(xPoints, yPoints, 4);
                            }

                            // Zone d'influence et contour
                            if (village.getConquerant() != null) {
                                Joueur conquerant = village.getConquerant();
                                for (Coordonnees coords : village.getZoneInfluence()) {
                                    zonesInfluence.put(coords, conquerant.getCouleur());
                                }

                                g.setColor(conquerant.getCouleur());
                                g.drawRect(xPos, yPos, cellSize, cellSize);
                            }
                        }

                    }
                }
            }

            // Dessiner les contours des cases de la zone d'influence après la boucle
            // principale
            for (Map.Entry<Coordonnees, Color> entry : zonesInfluence.entrySet()) {
                Coordonnees coords = entry.getKey();
                Color couleurJoueur = entry.getValue();

                // Calcul des positions X et Y en fonction des marges et du zoom
                int influenceX = marginX + coords.getCordX() * cellSize;
                int influenceY = marginY + coords.getCordY() * cellSize;

                // Garder la même taille pour la zone d'influence (pas de zoom ici)
                int influenceSize = cellSize; // La zone d'influence doit avoir la même taille que les cases

                // Dessiner la zone d'influence
                g.setColor(couleurJoueur);
                g.drawRect(influenceX, influenceY, influenceSize, influenceSize);
            }

        }
    }

    private BufferedImage getRandomVillageImage() {
        String[] options = { "Village_Orc.png", "Village_Nain.png", "Village_Elfe.png" };
        String name = options[(int) (Math.random() * options.length)];
        try {
            File file = new File("ressources/data/images/sprites/Villages/" + name);
            // System.out.println("Tentative de chargement : " + file.getAbsolutePath());
            if (!file.exists()) {
                System.err.println(" Image introuvable : " + file.getAbsolutePath());
            }
            return ImageIO.read(file);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Vérifie la possession d'un village
     * 
     * @param v Village à vérifier
     * @return boolean true si joueur courant est propriétaire
     */
    private boolean isJoueurOwnerVillageProduction(Village v) {
        return gameController.getPlayer().getVillagesConquis().contains(v);
    }

    /**
     * Évalue les conditions d'attaque entre unités
     * 
     * @param currentUnit Unité attaquante
     * @param targetUnit  Unité cible
     * @side-effect Met à jour l'état du bouton d'attaque
     */
    private void attackConditionCheck(Unite currentUnit, Unite targetUnit) {
        /* Vérification que l'unit targetUnit est adverse */
        if (currentUnit == null) {
            return;
        }
        if (currentUnit.getProprietaire() == targetUnit.getProprietaire()) {
            return;
        } else if (attackRangeCells.contains(targetUnit.getCoordonnees())
                || accessibleCells.contains(targetUnit.getCoordonnees())) {
            if (!currentUnit.getalreadyAttack()) {
                /* A consommer une attaque */
                currentUnit.setalreadyAttack(true);
                gameView.setAttackAllowed(true);
            }
        } else {
            gameView.setAttackAllowed(false);
        }
    }

    public void deselectionnerTout() {
        this.selectedUnite = null;
        this.temporaryUnite = null;
        repaint();
    }

    /**
     * Initialise l'affichage pour un nouvel écran de jeu
     * 
     * @param ecran Données de l'écran à afficher
     * @start Démarre le Timer de vérification d'état
     */
    public void afficherEcranDeJeu(Ecran ecran) {
        this.ecran = ecran;
        this.joueurs = ecran.getJoueurs();

        // Vérification de l'état des unités toutes les 30 ms
        this.unitStateChecking = new Timer(30, e -> {
            if (gameController != null) {
                gameController.checkingUnitState();
            }
        });
        unitStateChecking.start();

        repaint();
    }

    /**
     * Arrête proprement le monitoring des unités
     * 
     * @critical Doit être appelé avant destruction
     */
    public void stopUnitStateCheckingTimer() {
        if (unitStateChecking != null) {
            unitStateChecking.stop();
            unitStateChecking = null;
        }
    }

    /* Définit la logique du jeu */
    public void setGameLogic(GameLogic gameLogic) {
        this.gameLogic = gameLogic;
    }

    /* Associe le contrôleur du jeu au panneau */
    public void setGameController(GameController gameController) {
        this.gameController = gameController;
    }

    /* Retourne les cases où l'unité sélectionnée peut attaquer */
    public List<Coordonnees> getAttackRangeCells() {
        return this.attackRangeCells;
    }

    /* Retourne les cases où l'unité sélectionnée peut se déplacer */
    public List<Coordonnees> getAccessibleCells() {
        return this.accessibleCells;
    }

    /* Retourne l'unité actuellement sélectionnée */
    public Unite getSelectedUnite() {
        return selectedUnite;
    }

    /* Retourne une unité temporaire pour l'affichage ou les interactions */
    public Unite getTemporaryUnite() {
        return temporaryUnite;
    }

    /**
     * Réinitialisation complète du composant
     * 
     * @action 1. Stop timers 2. Nettoie sélections 3. Réinitialise état
     * @guarantee Ramène à l'état initial prêt pour nouvelle partie
     */
    public void reset() {
        // Réinitialisation des unités sélectionnées et temporaires
        selectedUnite = null;
        temporaryUnite = null;

        gameView.setAttackAllowed(false);

        // Réinitialisation des listes de cases accessibles et en portée d'attaque
        accessibleCells.clear();
        attackRangeCells.clear();

        // Réinitialiser le facteur de zoom si nécessaire
        zoomFactor = 1.0f;

        // Réinitialiser l'écran et les joueurs (si cela est nécessaire)
        this.joueurs = null;
        if (ecran != null && ecran.getMap() != null) {
            for (int i = 0; i < ecran.getMap().length; i++) {
                for (int j = 0; j < ecran.getMap()[i].length; j++) {
                    Case currentCase = ecran.getCase(i, j);
                    if (currentCase != null) {
                        currentCase.setObjet(null); // Supprime l’objet, mais garde la case
                    }
                }
            }
        }

        this.ecran = null;

        // Réinitialiser le timer de vérification des états des unités
        if (unitStateChecking != null) {
            unitStateChecking.stop();
            unitStateChecking = null;
        }

        // Redessiner la carte
        repaint();
    }

}
