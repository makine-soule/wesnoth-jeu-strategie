package model.sound;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

public class SoundClip implements AudioElement {

    private Clip clip;
    private FloatControl volumeControl;

    public SoundClip(String filePath) {
        try {
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(new File(filePath));
            clip = AudioSystem.getClip();
            clip.open(audioStream);

            if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                volumeControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            }

        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("Erreur lors de l'ouverture du fichier audio : " + filePath);
            e.printStackTrace();
        }
    }

    @Override
    public void play() {
        if (clip != null) {
            clip.setFramePosition(0); // recommence au début
            clip.start();
        }
    }

    @Override
    public void stop() {
        if (clip != null && clip.isRunning()) {
            clip.stop();
        }
    }

    @Override
    public void setVolume(float volume) {
        if (volumeControl != null && volume > 0.0f) {
            float dB = (float)(20f * Math.log10(volume));
            volumeControl.setValue(dB);
        }
    }

    @Override
    public boolean isPlaying() {
        return clip != null && clip.isRunning();
    }
}
