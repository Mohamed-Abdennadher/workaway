package service;

import entities.Reclamation;
import entities.User;
import entities.utilisateur;
import utils.DataSource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReclamationService {

    private final Connection conn;

    public ReclamationService() {
        this.conn = DataSource.getInstance().getConnection();
    }

    public List<Reclamation> getAll() throws SQLException {
        String sql = "SELECT * FROM reclamations";
        List<Reclamation> reclamations = new ArrayList<>();
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int id = rs.getInt("id_r"); // Remplacez 'id' par 'id_r'

                String titre = rs.getString("titre");
                String description = rs.getString("description");
                String statut = rs.getString("statut");
                int avis = rs.getInt("avis");
                Timestamp date_creation = rs.getTimestamp("date_creation");
                int userId = rs.getInt("id_u");

                utilisateur user = new UserService().getById(userId); // récupère l'utilisateur
                Reclamation reclamation = new Reclamation(id, titre, description, statut, avis, user, date_creation);
                reclamations.add(reclamation);
            }
        }
        return reclamations;
    }

    // Méthode pour obtenir une réclamation par son ID
    public Reclamation getById(int id) throws SQLException {
        String sql = "SELECT * FROM reclamations WHERE id_r = ?"; // Remplacez 'id' par 'id_r'
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int idReclamation = rs.getInt("id_r"); // Remplacez 'id' par 'id_r'
                String titre = rs.getString("titre");
                String description = rs.getString("description");
                String statut = rs.getString("statut");
                int avis = rs.getInt("avis");
                Timestamp date_creation = rs.getTimestamp("date_creation");
                int userId = rs.getInt("id_u");

                // Créer un objet User pour lier l'utilisateur à la réclamation
                utilisateur user = new UserService().getById(userId);

                return new Reclamation(idReclamation, titre, description, statut, avis, user, date_creation);
            }
        }
        return null; // Si la réclamation n'est pas trouvée
    }

    // Méthode pour supprimer une réclamation
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM reclamations WHERE id_r = ?"; // Remplacez 'id' par 'id_r'
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
    // Method to update the status of a reclamation to 'resolved'
    public void updateStatut(int reclamationId) throws SQLException {
        String sql = "UPDATE reclamations SET statut = ? WHERE id_r = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "Résolu");  // Set statut to 'Resolved'
            stmt.setInt(2, reclamationId);  // Set the reclamation ID

            stmt.executeUpdate();
        }
    }
    public void update(Reclamation reclamation) throws SQLException {
        String sql = "UPDATE reclamations SET titre = ?, description = ?, statut = ?, avis = ?, date_creation = ? WHERE id_r = ?"; // Remplacez 'id' par 'id_r'
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, reclamation.getTitre());
            stmt.setString(2, reclamation.getDescription());
            stmt.setString(3, reclamation.getStatut());
            stmt.setInt(4, reclamation.getAvis());
            stmt.setTimestamp(5, reclamation.getDate_creation());
            stmt.setInt(6, reclamation.getId()); // Assurez-vous que la réclamation a bien un ID

            stmt.executeUpdate();
        }
    }

    public void create(Reclamation reclamation) throws SQLException {
        String sql = "INSERT INTO reclamations (titre, description, statut, avis, id_u, date_creation) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, reclamation.getTitre()); // titre
            stmt.setString(2, reclamation.getDescription()); // description
            stmt.setString(3, reclamation.getStatut()); // statut
            stmt.setInt(4, reclamation.getAvis()); // avis
            stmt.setInt(5, 1); // id_u (from the User object)
            stmt.setTimestamp(6, reclamation.getDate_creation()); // date_creation

            stmt.executeUpdate();
        }
    }

}
