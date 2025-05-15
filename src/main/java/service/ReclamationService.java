

package service;

import entities.Reclamation;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import entities.User;
import utils.DataSource;

public class ReclamationService {
    private final Connection conn = DataSource.getInstance().getConnection();

    public ReclamationService() {
    }

    public List<Reclamation> getAll() throws SQLException {
        String sql = "SELECT id_r, titre, description, statut, avis, id_u, date_creation FROM reclamations";
        List<Reclamation> reclamations = new ArrayList<>();
        Statement stmt = this.conn.createStatement();

        try (ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int id = rs.getInt("id_r");
                String titre = rs.getString("titre");
                String description = rs.getString("description");
                String statut = rs.getString("statut");
                int avis = rs.getInt("avis");
                Timestamp date_creation = rs.getTimestamp("date_creation");
                String userId = rs.getString("id_u");

                // Fetch user information
                User user = (new UserService()).findById(userId);

                // ✅ Debugging
                System.out.println("✅ Loaded Reclamation: " + titre + " | Desc: " + description + " | Statut: " + statut + " | Date: " + date_creation);

                reclamations.add(new Reclamation(id, titre, description, statut, avis, user, date_creation));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            stmt.close();
        }

        return reclamations;
    }




    public Reclamation getById(int id) throws SQLException {
        String sql = "SELECT * FROM reclamations WHERE id_r = ?";
        PreparedStatement stmt = this.conn.prepareStatement(sql);

        try {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int idReclamation = rs.getInt("id_r");
                String titre = rs.getString("titre");
                String description = rs.getString("description");
                String statut = rs.getString("statut");
                int avis = rs.getInt("avis");
                Timestamp date_creation = rs.getTimestamp("date_creation");
                String userId = rs.getString("id_u");
                User user = (new UserService()).findById(String.valueOf(userId));

                // ✅ Debugging output
                System.out.println("✅ Reclamation found: " + titre + " | Description: " + description + " | Statut: " + statut + " | Date: " + date_creation);

                return new Reclamation(idReclamation, titre, description, statut, avis, user, date_creation);
            } else {
                System.out.println("⚠️ No reclamation found for ID: " + id);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            stmt.close();
        }
        return null;
    }


    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM reclamations WHERE id_r = ?";
        PreparedStatement stmt = this.conn.prepareStatement(sql);

        try {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (Throwable var7) {
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (Throwable var6) {
                    var7.addSuppressed(var6);
                }
            }

            throw var7;
        }

        if (stmt != null) {
            stmt.close();
        }

    }

    public void updateStatut(int reclamationId) throws SQLException {
        String sql = "UPDATE reclamations SET statut = ? WHERE id_r = ?";
        PreparedStatement stmt = this.conn.prepareStatement(sql);

        try {
            stmt.setString(1, "Résolu");
            stmt.setInt(2, reclamationId);
            stmt.executeUpdate();
        } catch (Throwable var7) {
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (Throwable var6) {
                    var7.addSuppressed(var6);
                }
            }

            throw var7;
        }

        if (stmt != null) {
            stmt.close();
        }

    }

    public void update(Reclamation reclamation) throws SQLException {
        String sql = "UPDATE reclamations SET titre = ?, description = ?, statut = ?, avis = ?, date_creation = ? WHERE id_r = ?";
        PreparedStatement stmt = this.conn.prepareStatement(sql);

        try {
            stmt.setString(1, reclamation.getTitre());
            stmt.setString(2, reclamation.getDescription());
            stmt.setString(3, reclamation.getStatut());
            stmt.setInt(4, reclamation.getAvis());
            stmt.setTimestamp(5, reclamation.getDate_creation());
            stmt.setInt(6, reclamation.getId());
            stmt.executeUpdate();
        } catch (Throwable var7) {
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (Throwable var6) {
                    var7.addSuppressed(var6);
                }
            }

            throw var7;
        }

        if (stmt != null) {
            stmt.close();
        }

    }

    public void create(Reclamation reclamation) throws SQLException {
        // ✅ Retrieve the current user
        User currentUser = UserSessionManager.getInstance().getCurrentUser();

        if (currentUser == null) {
            System.out.println("❌ ERREUR : Aucun utilisateur connecté, impossible d'ajouter la réclamation !");
            return;
        }

        String sql = "INSERT INTO reclamations (titre, description, statut, avis, id_u, date_creation) VALUES (?, ?, ?, ?, ?, ?)";
        PreparedStatement stmt = this.conn.prepareStatement(sql);

        try {
            stmt.setString(1, reclamation.getTitre());
            stmt.setString(2, reclamation.getDescription());
            stmt.setString(3, reclamation.getStatut());
            stmt.setInt(4, reclamation.getAvis());
            stmt.setString(5, currentUser.getId()); // ✅ Ensure the correct user ID is stored
            stmt.setTimestamp(6, reclamation.getDate_creation());

            stmt.executeUpdate();
            System.out.println("✅ Réclamation ajoutée pour l'utilisateur : " + currentUser.getName());
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            stmt.close();
        }
    }

}
