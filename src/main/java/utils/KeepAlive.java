package utils;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Timer;
import java.util.TimerTask;

public class KeepAlive {
    private static final long INTERVAL = 1 * 60 * 1000; // Every 1 minutes

    public static void startKeepAlive(Connection cnx) {
        Timer timer = new Timer(true);
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                try (Statement stmt = cnx.createStatement()) {
                    stmt.executeQuery("SELECT 1"); // Keeps connection alive
                    System.out.println("Keep alive");
                } catch (SQLException e) {
                    System.err.println("Keep-Alive failed: " + e.getMessage());
                }
            }
        }, INTERVAL, INTERVAL); // Correctly closed the scheduleAtFixedRate method
    }
}