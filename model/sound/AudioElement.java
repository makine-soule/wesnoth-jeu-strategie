package model.sound;

public interface AudioElement {
    void play();
    void stop();
    void setVolume(float volume); // volume entre 0.0 et 1.0
    boolean isPlaying();
}
