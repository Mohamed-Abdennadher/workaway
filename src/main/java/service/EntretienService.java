package service;

import entities.Entretien;
import utils.DataSource;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EntretienService {
    private final Connection cnx;

    public EntretienService() {
        this.cnx = DataSource.getInstance().getConnection();
    }

    public boolean ajouterEntretien(Entretien entretien) {
        String getUserQuery = "SELECT id FROM users WHERE name = ?";
        String checkExistingQuery = "SELECT id_entretien FROM entretien WHERE id_user = ? AND id_offre = ?";
        String updateExistingQuery = "UPDATE entretien SET date_entretien = ?, type = ?, status = 'Scheduled' WHERE id_user = ? AND id_offre = ?";
        String insertQuery = "INSERT INTO entretien (id_user, id_offre, date_entretien, status, type) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement getUserStmt = cnx.prepareStatement(getUserQuery);
             PreparedStatement checkStmt = cnx.prepareStatement(checkExistingQuery);
             PreparedStatement updateStmt = cnx.prepareStatement(updateExistingQuery);
             PreparedStatement insertStmt = cnx.prepareStatement(insertQuery)) {

            getUserStmt.setString(1, entretien.getUserName());
            ResultSet userRs = getUserStmt.executeQuery();

            if (!userRs.next()) {
                System.out.println("❌ Erreur: L'utilisateur '" + entretien.getUserName() + "' n'existe pas !");
                return false;
            }

            String userId = userRs.getString("id");
            entretien.setUserId(userId);

            checkStmt.setString(1, userId);
            checkStmt.setInt(2, entretien.getOfferId());
            ResultSet existingRs = checkStmt.executeQuery();

            if (existingRs.next()) {
                // ✅ If entretien exists, update it instead of adding
                updateStmt.setTimestamp(1, Timestamp.valueOf(entretien.getDateEntretien()));
                updateStmt.setString(2, entretien.getType());
                updateStmt.setString(3, userId);
                updateStmt.setInt(4, entretien.getOfferId());

                updateStmt.executeUpdate();
                System.out.println("✅ Entretien mis à jour avec succès !");
                return true; // ✅ Indicate modification
            }

            // ✅ If entretien doesn't exist, insert a new one
            insertStmt.setString(1, userId);
            insertStmt.setInt(2, entretien.getOfferId());
            insertStmt.setTimestamp(3, Timestamp.valueOf(entretien.getDateEntretien()));
            insertStmt.setString(4, "Scheduled");
            insertStmt.setString(5, entretien.getType());

            insertStmt.executeUpdate();
            System.out.println("✅ Entretien ajouté avec succès !");
            return true;

        } catch (SQLException e) {
            System.out.println("❌ Erreur lors de l'ajout/modification de l'entretien : " + e.getMessage());
            return false;
        }
    }





    public List<Entretien> getUsersForEntretien(int entrepriseId) {
        List<Entretien> entretiens = new ArrayList<>();

        String query = "SELECT u.id AS user_id, u.name AS user_name, o.id_offre AS offer_id, " +
                "e.date_entretien, e.status " +
                "FROM user_offers uo " +
                "JOIN users u ON uo.user_id = u.id " +
                "JOIN offre o ON uo.offre_id = o.id_offre " +
                "LEFT JOIN entretien e ON u.id = e.id_user AND o.id_offre = e.id_offre " +
                "WHERE uo.status = 'Passer au Entretien' AND o.id_entreprise = ?";

        try (PreparedStatement pst = cnx.prepareStatement(query)) {
            pst.setInt(1, entrepriseId);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                String userName = rs.getString("user_name");
                String userId = rs.getString("user_id");

                if (userName == null || userName.trim().isEmpty()) {
                    System.out.println("⚠ Erreur: L'utilisateur a un nom NULL ! Vérifiez la base de données.");
                    continue;  // Skip invalid entries
                }

                LocalDateTime entretienDateTime = (rs.getTimestamp("date_entretien") != null) ?
                        rs.getTimestamp("date_entretien").toLocalDateTime() : null;
                String status = (rs.getString("status") != null) ? rs.getString("status") : "Not Scheduled";

                // ✅ Fix: Use the correct constructor to set userName
                Entretien entretien = new Entretien(userId, userName, rs.getInt("offer_id"), entretienDateTime, "Scheduled");
                entretien.setStatus(status);
                entretiens.add(entretien);
            }

            System.out.println("✅ Utilisateurs récupérés pour entretien: " + entretiens.size());

        } catch (SQLException e) {
            System.out.println("❌ Erreur lors de la récupération des utilisateurs pour entretien : " + e.getMessage());
        }
        return entretiens;
    }


    public void modifierEntretien(Entretien entretien) {
        String updateQuery = "UPDATE entretien SET date_entretien = ?, type = ?, status = ? WHERE id_entretien = ?";

        try (PreparedStatement updateStmt = cnx.prepareStatement(updateQuery)) {
            updateStmt.setTimestamp(1, Timestamp.valueOf(entretien.getDateEntretien()));
            updateStmt.setString(2, entretien.getType());
            updateStmt.setString(3, "Scheduled");  // Keep it scheduled after modification
            updateStmt.setInt(4, entretien.getIdEntretien());

            int rowsUpdated = updateStmt.executeUpdate();
            if (rowsUpdated > 0) {
                System.out.println("✅ Entretien modifié avec succès !");
            } else {
                System.out.println("⚠ Aucun entretien trouvé pour modification.");
            }
        } catch (SQLException e) {
            System.out.println("❌ Erreur lors de la modification de l'entretien : " + e.getMessage());
        }
    }



    public void supprimerEntretien(String userName, int offerId) {
        String getUserQuery = "SELECT id FROM users WHERE name = ?";
        String checkEntretienQuery = "SELECT id_entretien FROM entretien WHERE id_user = ? AND id_offre = ?";
        String deleteQuery = "DELETE FROM entretien WHERE id_entretien = ?"; // 🔥 Use DELETE instead of UPDATE

        try (PreparedStatement getUserStmt = cnx.prepareStatement(getUserQuery);
             PreparedStatement checkStmt = cnx.prepareStatement(checkEntretienQuery);
             PreparedStatement deleteStmt = cnx.prepareStatement(deleteQuery)) {

            // ✅ 1. Get the user ID based on the username
            getUserStmt.setString(1, userName);
            ResultSet userRs = getUserStmt.executeQuery();

            if (!userRs.next()) {
                System.out.println("❌ Erreur: L'utilisateur '" + userName + "' n'existe pas !");
                return;
            }

            String userId = userRs.getString("id");

            // ✅ 2. Check if an entretien exists for this user-offer pair
            checkStmt.setString(1, userId);
            checkStmt.setInt(2, offerId);
            ResultSet existingRs = checkStmt.executeQuery();

            if (!existingRs.next()) {
                System.out.println("⚠ Aucun entretien trouvé pour cet utilisateur et cette offre !");
                return;
            }

            int entretienId = existingRs.getInt("id_entretien");

            // ✅ 3. Perform DELETE operation
            deleteStmt.setInt(1, entretienId);
            int rowsDeleted = deleteStmt.executeUpdate();

            if (rowsDeleted > 0) {
                System.out.println("✅ Entretien supprimé avec succès !");
            } else {
                System.out.println("⚠ Impossible de supprimer l'entretien !");
            }

        } catch (SQLException e) {
            System.out.println("❌ Erreur lors de la suppression de l'entretien : " + e.getMessage());
        }
    }





    public Entretien getEntretienByUserAndOffer(String userName, int offerId) {
        String query = "SELECT * FROM entretien e JOIN users u ON e.id_user = u.id WHERE u.name = ? AND e.id_offre = ?";

        try (PreparedStatement stmt = cnx.prepareStatement(query)) {
            stmt.setString(1, userName);
            stmt.setInt(2, offerId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Entretien(
                        rs.getString("id_user"),
                        userName,
                        offerId,
                        rs.getTimestamp("date_entretien") != null ? rs.getTimestamp("date_entretien").toLocalDateTime() : null,
                        rs.getString("type")
                );
            }
        } catch (SQLException e) {
            System.out.println("❌ Erreur lors de la récupération de l'entretien : " + e.getMessage());
        }
        return null;
    }

    public List<String> getAllEntretiensForAdmin() {
        List<String> entretiens = new ArrayList<>();

        String query = "SELECT u.name AS user_name, " +
                "o.id_offre AS offer_id, " +
                "o.titre_offre AS offer_title, " +  // ✅ Correction ici
                "e.date_entretien, e.status, e.type, " +
                "COALESCE(en.nom_entreprise, 'Non défini') AS nom_entreprise " +
                "FROM entretien e " +
                "JOIN users u ON e.id_user = u.id " +
                "JOIN offre o ON e.id_offre = o.id_offre " +  // ✅ Correction ici
                "LEFT JOIN entreprises en ON o.id_entreprise = en.id_entreprise " +
                "ORDER BY e.date_entretien DESC";

        try (PreparedStatement pst = cnx.prepareStatement(query);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                String userName = rs.getString("user_name");
                int offerId = rs.getInt("offer_id");
                String offerTitle = rs.getString("offer_title"); // ✅ Correctement récupéré
                String entrepriseName = rs.getString("nom_entreprise");

                String date = (rs.getTimestamp("date_entretien") != null) ?
                        rs.getTimestamp("date_entretien").toLocalDateTime().toLocalDate().toString() : "Non défini";

                String time = (rs.getTimestamp("date_entretien") != null) ?
                        rs.getTimestamp("date_entretien").toLocalDateTime().toLocalTime().toString() : "Non défini";

                String type = (rs.getString("type") != null) ? rs.getString("type") : "Non défini";
                String status = rs.getString("status");

                String entretienInfo = "Utilisateur: " + userName +
                        " | Entreprise: " + entrepriseName +
                        " | Offre: " + offerTitle +
                        " | ID Offre: " + offerId +
                        " | Statut: " + status +
                        " | Type: " + type +
                        " | Date: " + date +
                        " | Heure: " + time;

                entretiens.add(entretienInfo);
            }

            System.out.println("✅ Tous les entretiens récupérés pour l'admin: " + entretiens.size());

        } catch (SQLException e) {
            System.out.println("❌ Erreur lors de la récupération des entretiens pour l'admin : " + e.getMessage());
        }

        return entretiens;
    }


    public List<String> getEntretiensForUser(String userId) {
        List<String> entretiens = new ArrayList<>();

        String query = "SELECT e.id_entretien, o.titre_offre AS offer_title, " +
                "COALESCE(en.nom_entreprise, 'Non défini') AS company_name, " +
                "e.date_entretien, e.status " +
                "FROM entretien e " +
                "JOIN offre o ON e.id_offre = o.id_offre " +
                "LEFT JOIN entreprises en ON o.id_entreprise = en.id_entreprise " +
                "WHERE e.id_user = ? " +
                "ORDER BY e.date_entretien DESC";

        try (PreparedStatement pst = cnx.prepareStatement(query)) {
            pst.setString(1, userId);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                String offerTitle = rs.getString("offer_title");
                String companyName = rs.getString("company_name");

                String date = (rs.getTimestamp("date_entretien") != null) ?
                        rs.getTimestamp("date_entretien").toLocalDateTime().toString() : "Non défini";

                String status = rs.getString("status");

                String entretienInfo = "Offre: " + offerTitle +
                        " | Entreprise: " + companyName +
                        " | Date: " + date +
                        " | Statut: " + status;

                entretiens.add(entretienInfo);
            }

            System.out.println("✅ Entretiens récupérés pour l'utilisateur: " + entretiens.size());

        } catch (SQLException e) {
            System.out.println("❌ Erreur lors de la récupération des entretiens de l'utilisateur : " + e.getMessage());
        }

        return entretiens;
    }


}
