package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MyDb {
    // Ajout d'un paramètre de configuration supplémentaire pour éviter certains avertissements
    private final String url = "jdbc:mysql://localhost:3306/esprit?useSSL=false&serverTimezone=UTC";
    private final String user = "root";
    private final String password = "";
    private Connection conn;
    private static MyDb instance;

    // Constructeur privé pour le pattern Singleton
    private MyDb() {
        try {
            // Charger explicitement le driver MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");
            // Établir la connexion
            this.conn = DriverManager.getConnection(url, user, password);
            if (this.conn != null) {
                System.out.println("Connection établie avec succès");
            } else {
                System.out.println("La connexion est nulle");
            }
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("Erreur lors de la connexion à la base de données : " + e.getMessage());
        }
    }

    // Méthode pour obtenir l'instance unique de MyDb
    public static MyDb getInstance() {
        if (instance == null) {
            instance = new MyDb();
        }
        return instance;
    }

    // Retourne l'objet Connection
    public Connection getConn() {
        return conn;
    }
}
