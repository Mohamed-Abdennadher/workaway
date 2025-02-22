package utils.UI;

import javafx.scene.image.Image;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;

public  class ImageConverter {
    
    public static Image convertToImage(byte[] imageInput){
        InputStream inputStream = new ByteArrayInputStream(imageInput);
        return new Image(inputStream); // Convert to JavaFX Image
    }

    public static byte[] convertToBytes(File imageFile) {
        try {
            return Files.readAllBytes(imageFile.toPath());
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }


}
