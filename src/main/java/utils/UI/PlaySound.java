package utils.UI;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;

public class PlaySound {

    public static void throwSound(String soundFile) {
        try {
            URL sound =PlaySound.class.getResource(soundFile);
            if (sound== null) {
                throw new IOException("Sound file not found: " + soundFile);
            }
            AudioInputStream audioIn = AudioSystem.getAudioInputStream(sound);
            Clip clip = AudioSystem.getClip();
            clip.open(audioIn);
            clip.start();
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException ex) {
            ex.printStackTrace();
        }

    }
}