package utils;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;
import java.net.URISyntaxException;

public class WebSocketConnection {
    private static WebSocketConnection instance;

    private WebSocketClient client;

    public WebSocketConnection() throws URISyntaxException {
        client = new WebSocketClient(new URI("ws://localhost:80")) {
            @Override
            public void onOpen(ServerHandshake handshakedata) {
                System.out.println("Connection opened");
            }

            @Override
            public void onMessage(String message) {
                System.out.println("Message received: " + message);
            }

            @Override
            public void onClose(int code, String reason, boolean remote) {
                System.out.println("Connection closed: " + reason);
            }

            @Override
            public void onError(Exception ex) {
                ex.printStackTrace();
            }
        };
    }
    public static WebSocketConnection getInstance() throws URISyntaxException {
        if (instance == null) {
            instance = new WebSocketConnection();
        }
        return instance;
    }

    public void connect() {
            if (client != null && !client.isOpen()) {
                client.connect();
            }
    }
}