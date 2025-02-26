package service;

import entities.User;
import entities.utilisateur;
import utils.DataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserService {

    private Connection conn;

    public UserService() {
        this.conn = DataSource.getInstance().getConnection();
    }



    // Méthode pour créer un utilisateur
    public void create(utilisateur obj) throws SQLException {
        // Vérification si l'utilisateur existe déjà par son email


        String sql = "INSERT INTO user (nom, email, mot_de_passe, role) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, obj.getNom());
            stmt.setString(2, obj.getEmail());
            stmt.setString(3, obj.getMot_de_passe());
            stmt.setString(4, obj.getRole());
            stmt.executeUpdate();
        }
    }

    // Méthode pour récupérer un utilisateur par son id
    public utilisateur getById(int id) throws SQLException {
        String sql = "SELECT * FROM user WHERE id_u = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new utilisateur(
                        rs.getInt("id_u"),
                        rs.getString("nom"),
                        rs.getString("email"),
                        rs.getString("mot_de_passe"),
                        rs.getString("role")
                );
            }
            return null;  // Si aucun utilisateur n'est trouvé
        }
    }
}
