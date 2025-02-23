package utils.UI;

import javafx.scene.image.Image;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.util.Iterator;


public  class ImageConverter {
    
    public static Image convertToImage(byte[] imageInput){
        InputStream inputStream = new ByteArrayInputStream(imageInput);
        return new Image(inputStream); // Convert to JavaFX Image
    }

    public static byte[] convertToBytes(File imageFile) {
        try {
            String extention = imageFile.getName().substring(imageFile.getName().lastIndexOf("."));
            if(extention.equals(".jpg") || extention.equals(".jpeg")){
                File outputFile = new File(imageFile.getAbsolutePath()+"(compressed)" + extention );
                compressImageJPG(imageFile, outputFile ,0.5f);
                System.out.println("compression successfull");
                return Files.readAllBytes(outputFile.toPath());
            }
            else{
                return Files.readAllBytes(imageFile.toPath());
            }
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
    public static void compressImageJPG(File inputFile, File outputFile ,float quality) throws IOException {
        // Read the original image
        BufferedImage image = ImageIO.read(inputFile);

        // Get the writer for JPEG format
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
        if (!writers.hasNext()) throw new IllegalStateException("No writers found");
        ImageWriter writer = writers.next();


        // Set compression settings
        ImageOutputStream ios = ImageIO.createImageOutputStream(new FileOutputStream(outputFile));
        writer.setOutput(ios);

        ImageWriteParam param = writer.getDefaultWriteParam();
        param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
        param.setCompressionQuality(quality); // Compression level (0.0 = lowest, 1.0 = highest)

            writer.write(null, new IIOImage(image, null, null), param);
            // Clean up
            ios.close();
            writer.dispose();


    }


}
