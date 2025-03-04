package service;

import entities.Candidature;
import utils.DataSource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceCandidature implements IService<Candidature> {
    private Connection cnx;

    public ServiceCandidature() {
        this.cnx = DataSource.getInstance().getConnection();
    }

    @Override
    public void ajouter(Candidature candidature) {
        String req = "INSERT INTO candidature (user_id, id_cv, lien_cv) VALUES (?, ?, ?)";  // ✅ Added user_id
        try (PreparedStatement pst = cnx.prepareStatement(req)) {
            pst.setString(1, candidature.getUserId());  // ✅ Store user ID as String
            pst.setInt(2, candidature.getIdCv());
            pst.setBytes(3, candidature.getLienCv());
            pst.executeUpdate();
            System.out.println("✅ Candidature ajoutée avec succès !");
        } catch (SQLException e) {
            System.out.println("❌ Erreur lors de l'ajout de la candidature : " + e.getMessage());
        }
    }


    @Override
    public void modifier(Candidature candidature) {
        String req = "UPDATE candidature SET id_cv=?, lien_cv=? WHERE id_candidature=?";
        try (PreparedStatement pst = cnx.prepareStatement(req)) {
            pst.setInt(1, candidature.getIdCv());
            pst.setBytes(2, candidature.getLienCv());
            pst.setInt(3, candidature.getIdCandidature());
            pst.executeUpdate();
            System.out.println("Candidature modifiée avec succès !");
        } catch (SQLException e) {
            System.out.println("Erreur lors de la modification de la candidature : " + e.getMessage());
        }
    }

    @Override
    public void supprimer(int id) {
        String req = "DELETE FROM candidature WHERE id_candidature=?";
        try (PreparedStatement pst = cnx.prepareStatement(req)) {
            pst.setInt(1, id);
            pst.executeUpdate();
            System.out.println("Candidature supprimée avec succès !");
        } catch (SQLException e) {
            System.out.println("Erreur lors de la suppression de la candidature : " + e.getMessage());
        }
    }

    @Override
    public Candidature getOne(Candidature c) {
        String req = "SELECT * FROM candidature WHERE id_candidature=?";
        try (PreparedStatement pst = cnx.prepareStatement(req)) {
            pst.setInt(1, c.getIdCandidature());
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return new Candidature(
                        rs.getInt("id_candidature"),
                        rs.getString("user_id"),  // ✅ Get user_id as String
                        rs.getInt("id_cv"),
                        rs.getBytes("lien_cv")
                );
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération de la candidature : " + e.getMessage());
        }
        return null;
    }


    @Override
    public List<Candidature> getAll() {
        List<Candidature> candidatures = new ArrayList<>();
        String req = "SELECT * FROM candidature";
        try (Statement st = cnx.createStatement(); ResultSet rs = st.executeQuery(req)) {
            while (rs.next()) {
                candidatures.add(new Candidature(
                        rs.getInt("id_candidature"),
                        rs.getString("user_id"),  // ✅ Get user_id as String
                        rs.getInt("id_cv"),
                        rs.getBytes("lien_cv")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération des candidatures : " + e.getMessage());
        }
        return candidatures;
    }


    public void updateRepresentativeList(String userId, int offreId) {
        String query = "INSERT INTO representative_candidatures (representative_id, user_id, offre_id) " +
                "SELECT e.user_id, ?, ? FROM entreprise e " +
                "JOIN offre o ON e.id_entreprise = o.id_entreprise " +
                "WHERE o.id_offre = ?";

        try (PreparedStatement pst = cnx.prepareStatement(query)) {
            pst.setString(1, userId);
            pst.setInt(2, offreId);
            pst.setInt(3, offreId);
            pst.executeUpdate();
            System.out.println("✅ Candidature ajoutée à la liste du représentant !");
        } catch (SQLException e) {
            System.out.println("❌ Erreur lors de la mise à jour du représentant : " + e.getMessage());
        }
    }

    /**
     * ✅ Check if the user has already applied for the offer.
     */
    public boolean isUserApplied(String userId, int offreId) throws SQLException {
        String query = "SELECT COUNT(*) FROM candidature WHERE user_id = ? AND offre_id = ?";
        try (PreparedStatement pst = cnx.prepareStatement(query)) {
            pst.setString(1, userId);
            pst.setInt(2, offreId);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    /**
     * ✅ Remove a user from the representative's list if they unapply.
     */
    public void removeFromRepresentativeList(String userId, int offreId) {
        String query = "DELETE FROM representative_candidatures WHERE user_id = ? AND offre_id = ?";
        try (PreparedStatement pst = cnx.prepareStatement(query)) {
            pst.setString(1, userId);
            pst.setInt(2, offreId);
            pst.executeUpdate();
            System.out.println("✅ Candidature supprimée de la liste du représentant !");
        } catch (SQLException e) {
            System.out.println("❌ Erreur lors de la suppression de la candidature de la liste du représentant : " + e.getMessage());
        }
    }

    public void joinOffer(String userId, int offerId) throws SQLException {
        // ✅ Prevent duplicate applications
        if (hasUserApplied(userId, offerId)) {
            System.out.println("⚠ User has already applied for this offer.");
            return;
        }

        // ✅ Insert application into user_offers table
        String query = "INSERT INTO user_offers (user_id, offre_id) VALUES (?, ?)";
        try (PreparedStatement stmt = cnx.prepareStatement(query)) {
            stmt.setString(1, userId);
            stmt.setInt(2, offerId);
            stmt.executeUpdate();
            System.out.println("✅ User " + userId + " applied for offer " + offerId);
        }
    }

    public boolean hasUserApplied(String userId, int offerId) throws SQLException {
        String query = "SELECT COUNT(*) FROM user_offers WHERE user_id = ? AND offre_id = ?";
        try (PreparedStatement stmt = cnx.prepareStatement(query)) {
            stmt.setString(1, userId);
            stmt.setInt(2, offerId);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }


    public void removeUserApplication(String userId, int offerId) throws SQLException {
        String query = "DELETE FROM user_offers WHERE user_id = ? AND offre_id = ?";
        try (PreparedStatement stmt = cnx.prepareStatement(query)) {
            stmt.setString(1, userId);
            stmt.setInt(2, offerId);
            stmt.executeUpdate();
        }
    }



}