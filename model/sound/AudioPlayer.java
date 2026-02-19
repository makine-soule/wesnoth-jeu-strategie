package model.sound;

import javax.sound.sampled.*;
import java.io.File;

//gere la lecture des sons et musiques 
//Grace au cache elle evite dde recharger les effets sonores
//Gere une musique a la fois
public class AudioPlayer {

    //Lit la musique de fond, une a la fois 
    private static Clip musicClip;
    //Stocke les effets sonores deja charges

    // Lire une musique en boucle
    public static void loopMusic(String filePath) {
        if (musicClip != null && musicClip.isRunning()) {
            return; // déjà en train de jouer
        }
        stopMusic(); // stop l'ancienne
        try {
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(new File(filePath));
            musicClip = AudioSystem.getClip();
            musicClip.open(audioStream);
            musicClip.loop(Clip.LOOP_CONTINUOUSLY);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Arrêter la musique
    public static void stopMusic() {
        if (musicClip != null) {
            try {
                if (musicClip.isRunning()) {
                    musicClip.stop();
                }
                //test supplémentaire avant fermeture
                if (musicClip.isOpen()) {
                    musicClip.close();
                }
                musicClip = null;
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
        }
    }

    public static void setMusicIfEnabled(String filePath) {
        stopMusic();
        if (view.GameSettings.isMusicEnabled()) {
            loopMusic(filePath);
        }
    }
    
    public static boolean isMusicPlaying() {
        return musicClip != null && musicClip.isRunning();
    }
    
}
