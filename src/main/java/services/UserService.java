package services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import models.User;
import utils.MyDb;

public class UserService {

    private Connection conn;

    public UserService() {
        this.conn = MyDb.getInstance().getConn();
    }

    // Vérifie si un utilisateur existe déjà avec un email
    public User getByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM user WHERE email = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getInt("id_u"),
                        rs.getString("nom"),
                        rs.getString("email"),
                        rs.getString("mot_de_passe"),
                        rs.getString("role")
                );
            }
            return null;  // Aucun utilisateur trouvé
        }
    }

    // Méthode pour créer un utilisateur
    public void create(User obj) throws SQLException {
        // Vérification si l'utilisateur existe déjà par son email
        if (getByEmail(obj.getEmail()) != null) {
            System.out.println("L'utilisateur avec l'email " + obj.getEmail() + " existe déjà.");
            return;  // Ne pas insérer si l'utilisateur existe déjà
        }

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
    public User getById(int id) throws SQLException {
        String sql = "SELECT * FROM user WHERE id_u = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new User(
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
