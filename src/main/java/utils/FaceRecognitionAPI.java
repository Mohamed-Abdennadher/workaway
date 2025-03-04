package utils;




import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.entity.mime.MultipartEntityBuilder;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
public class FaceRecognitionAPI {

    private static final String API_URL = "https://api-us.faceplusplus.com/facepp/v3/detect";
    private static final String API_KEY = "MhmjVjqtkR1IulXH-o423MVqpppS8LvC";
    private static final String API_SECRET = "shcQ9bXcrHJ8MaetUN4eamtlduNIv7Ar";

    public static String faceRecognitionTest(File imageFile) throws IOException {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost postRequest = new HttpPost(API_URL);

            // Build the multipart entity
            MultipartEntityBuilder builder = MultipartEntityBuilder.create();
            builder.addTextBody("api_key", API_KEY, ContentType.TEXT_PLAIN.withCharset(StandardCharsets.UTF_8));
            builder.addTextBody("api_secret", API_SECRET, ContentType.TEXT_PLAIN.withCharset(StandardCharsets.UTF_8));
            builder.addBinaryBody("image_file", imageFile, ContentType.IMAGE_JPEG, imageFile.getName());

            postRequest.setEntity( builder.build());

            // Execute the request
            try (CloseableHttpResponse response = httpClient.execute(postRequest)) {
                String ApiResponse = new String(response.getEntity().getContent().readAllBytes(), StandardCharsets.UTF_8);
                return ApiResponse;
            }
        }
    }
}
