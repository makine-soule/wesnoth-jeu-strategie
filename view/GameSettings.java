package view;

//Classe qui gerre les parametres globaux du jeu
//Stock les preferences utilisateurs
//Champs et methodes statiques pour un accés simple
public class GameSettings {

    private static boolean musicEnabled = true;
    private static boolean soundEnabled = true;
    private static boolean fullscreenEnabled = false;

    private GameSettings() {
        // Empêche l'instanciation
    }

    //Indique si la musique est activee ou non(true deffaut)
    public static boolean isMusicEnabled() {
        return musicEnabled;
    }

    //active ou desactive la musique
    public static void setMusicEnabled(boolean enabled) {
        musicEnabled = enabled;
    }

    //verifies si les effets sont actives ou non 
    public static boolean isSoundEnabled() {
        return soundEnabled;
    }

    //active ou desactive le son 
    public static void setSoundEnabled(boolean enabled) {
        soundEnabled = enabled;
    }

    //Verifie si le plein ecran est active ou non
    public static boolean isFullscreenEnabled() {
        return fullscreenEnabled;
    }

    //Active ou desactive le plein ecran
    public static void setFullscreenEnabled(boolean enabled) {
        fullscreenEnabled = enabled;
    }

    // Optionnel : méthode de reset
    public static void resetDefaults() {
        musicEnabled = true;
        soundEnabled = true;
        fullscreenEnabled = false;
    }
}
