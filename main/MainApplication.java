package main;

import controller.GameController;
import java.awt.*;
import javax.swing.*;
import view.*;

/*
 * Il assemble les vues et le contrôleur.
 * Aucune logique métier ici.
 */
public class MainApplication extends JFrame {

    private JPanel mainPanel; // Le panel principal qui contient toutes les vues
    private CardLayout cardLayout; // Le CardLayout pour changer entre les vues
    private boolean isFullScreen = false;

    private CampagneSettingsView campagneSettingsView;


    private BannerPanel bannerPanel;

    public MainApplication() {
        setupFrame();
        setupViews();
        setVisible(true);
    }

    /**
     * Configure la fenêtre principale.
     */
    private void setupFrame() {
        setUndecorated(false); // <-- Important : garder la bordure de fenêtre
        setTitle("Wesnoth Game");
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(screenSize);

        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

    }

    /**
     * Initialise les vues et le contrôleur.
     */
    public void setupViews() {
        /*Gestion absolue */
        this.cardLayout = new CardLayout();
        this.mainPanel = new JPanel(cardLayout);

        // Banniere éphèmere
        // Dans le constructeur ou setupViews
        bannerPanel = new BannerPanel();
        bannerPanel.setVisible(false);

        // On place la bannière dans le glassPane
        JComponent glass = (JComponent) getGlassPane();
        glass.setLayout(null); // Layout absolu
        glass.add(bannerPanel);


        add(mainPanel);

        // Création des vues de base
        HomeView homeView = new HomeView();
        this.campagneSettingsView = new CampagneSettingsView();

        GameView gameView = new GameView(this);

        // Création du contrôleur
        GameController controller = new GameController(cardLayout, mainPanel, homeView, campagneSettingsView, gameView, this);

        TutorialView tutorialView = new TutorialView(this, controller);
        mainPanel.add(tutorialView, "Tutorial");
        PierreInfoView pierreInfoView = new PierreInfoView(this, controller);
        mainPanel.add(pierreInfoView, "PierreInfo");
        MainPanelView multiplayerView = new MainPanelView(controller, this);
        mainPanel.add(multiplayerView, "MainMultiplayer");

        // Création de la vue Settings, APRES avoir le controller
        SettingsView settingsView = new SettingsView(this);

        
        multiplayerView.setCardLayout(cardLayout);
        multiplayerView.setMainPanel(mainPanel);
        

        // Ajout des vues au CardLayout
        mainPanel.add(homeView, "Home");
        mainPanel.add(campagneSettingsView, "CampagneSettings");
        mainPanel.add(gameView, "Game");
        mainPanel.add(settingsView, "Settings");

        // Réassigner les écouteurs
        homeView.setGameController(controller);

        // Affichage de l'écran d'accueil
        cardLayout.show(mainPanel, "Home");

        // Ajout du panel principal à la fenêtre
        add(mainPanel);
    }

    public void showFloatingBanner(String msg, BannerPanel.BannerType type, int durationMs) {
        JComponent glass = (JComponent) getGlassPane();
        glass.setVisible(true);
        glass.setLayout(null);

        int frameW = getWidth();
        int bannerW = (int)(frameW * 0.7);
        int bannerX = (frameW - bannerW) / 3;
        int bannerY = 70;

        bannerPanel.setBounds(bannerX, bannerY, bannerW, 48);
        if (bannerPanel.getParent() != glass) {
            glass.add(bannerPanel);
        }
        bannerPanel.showBanner(msg, type, durationMs);
        bannerPanel.setVisible(true);
    }



    public void activerPleinEcran() {
        dispose(); // ferme proprement la fenêtre
        setUndecorated(true); // enlève la bordurez
        setExtendedState(JFrame.MAXIMIZED_BOTH); // maximise
        setVisible(true);
        isFullScreen = true;
    }

    public void activerModeFenetre() {
        dispose();
        setUndecorated(false);
        setSize(1280, 720); // tu peux adapter
        setLocationRelativeTo(null);
        setVisible(true);
        isFullScreen = false;
    }

    public BannerPanel getBannerPanel() {
        return bannerPanel;
    }


    public boolean isFullScreen() {
        return isFullScreen;
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    public CardLayout getCardLayout() {
        return this.cardLayout;
    }

    public void afficherVue(String nomVue) {
        if (nomVue.equals("CampagneSettings") && campagneSettingsView != null) {
            campagneSettingsView.reset(); // 🔁 Remet à zéro les choix
        }
        cardLayout.show(mainPanel, nomVue);
    }
    

    public MainApplication getMainApplicationInstance() {
        return this;
    }

    public static void main(String[] args) {
        new MainApplication();
    }
}