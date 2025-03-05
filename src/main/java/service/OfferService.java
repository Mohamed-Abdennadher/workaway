package service;


import entities.Offre;
import entities.User;
import enums.Type_contrat;
import utils.DataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OfferService implements IService <Offre> {

    private Connection cnx ;
    public OfferService() {
        this.cnx = DataSource.getInstance().getConnection();
    }

    @Override
    public void ajouter(Offre o) {
        try {
            String req = "INSERT INTO offre (titre_offre, description, salaire, type_contrat, localisation, date_pub, date_exp, nbr_employes_requis, id_entreprise) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement pstmt = cnx.prepareStatement(req, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, o.getTitre_offre());
            pstmt.setString(2, o.getDescription());
            pstmt.setFloat(3, o.getSalaire());
            pstmt.setString(4, o.getType_contrat().name());
            pstmt.setString(5, o.getLocalisation());
            pstmt.setTimestamp(6, Timestamp.valueOf(o.getDate_pub()));
            pstmt.setTimestamp(7, Timestamp.valueOf(o.getDate_exp()));
            pstmt.setInt(8, o.getNbr_employes_requis());
            pstmt.setInt(9, o.getId_entreprise());

            int affectedRows = pstmt.executeUpdate();


            if (affectedRows > 0) {
                ResultSet generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    o.setId_offre(generatedKeys.getInt(1));
                }
                generatedKeys.close();
            }

            pstmt.close();
        } catch (SQLException ex) {
            System.out.println("Erreur lors de l'ajout de l'Offre : " + ex.getMessage());
        }
    }



    @Override
    public void modifier(Offre offre) {
        String requete = "UPDATE offre SET titre_offre = ?, description = ?, salaire = ?, type_contrat = ?, localisation = ?, " +
                "date_pub = ?, date_exp = ?, nbr_employes_requis = ? WHERE id_offre = ?";

        try (PreparedStatement pst = cnx.prepareStatement(requete)) {
            pst.setString(1, offre.getTitre_offre());
            pst.setString(2, offre.getDescription());
            pst.setFloat(3, offre.getSalaire());
            pst.setString(4, offre.getType_contrat().name());
            pst.setString(5, offre.getLocalisation());
            pst.setTimestamp(6, Timestamp.valueOf(offre.getDate_pub()));
            pst.setTimestamp(7, Timestamp.valueOf(offre.getDate_exp()));
            pst.setInt(8, offre.getNbr_employes_requis());
            pst.setInt(9, offre.getId_offre());

            int rowsAffected = pst.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Offre with ID " + offre.getId_offre() + " has been updated.");
            } else {
                System.out.println("No Offre found with ID " + offre.getId_offre());
            }
        } catch (SQLException e) {
            System.out.println("Error during offer update: " + e.getMessage());
        }
    }


    @Override
    public void supprimer(int idoffre) {
        String requete = "DELETE FROM offre WHERE id_offre = ?";

        try {

            PreparedStatement pst = cnx.prepareStatement(requete);
            pst.setInt(1, idoffre);


            int rowsAffected = pst.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Offre with ID " + idoffre + " has been deleted.");
            } else {
                System.out.println("Offre with ID " + idoffre + " not found.");
            }

        } catch (SQLException e) {
            System.out.println("Error during delete: " + e.getMessage());

         }

    }

    @Override
    public Offre getOne(Offre offre) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public List<Offre> getAll() {
        List<Offre> offres = new ArrayList<>();
        String requete = "SELECT * FROM offre";

        try (PreparedStatement pst = cnx.prepareStatement(requete);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                Offre offre = new Offre();
                offre.setId_offre(rs.getInt("id_offre"));
                offre.setTitre_offre(rs.getString("titre_offre"));
                offre.setDescription(rs.getString("description"));
                offre.setSalaire(rs.getFloat("salaire"));
                offre.setType_contrat(Type_contrat.valueOf(rs.getString("type_contrat")));
                offre.setLocalisation(rs.getString("localisation"));
                offre.setDate_pub(rs.getTimestamp("date_pub").toLocalDateTime());
                offre.setDate_exp(rs.getTimestamp("date_exp") != null ? rs.getTimestamp("date_exp").toLocalDateTime() : null);

                offre.setNbr_employes_requis(rs.getInt("nbr_employes_requis"));
                offre.setId_entreprise(rs.getInt("id_entreprise"));

                offres.add(offre);
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération des offres : " + e.getMessage());
        }
        return offres;
    }
    public List<Offre> getByEntrepriseId(int entrepriseId) {
        List<Offre> offres = new ArrayList<>();
        String requete = "SELECT * FROM offre WHERE id_entreprise = ?";

        try (PreparedStatement pst = cnx.prepareStatement(requete)) {
            pst.setInt(1, entrepriseId);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                Offre offre = new Offre();
                offre.setId_offre(rs.getInt("id_offre"));
                offre.setTitre_offre(rs.getString("titre_offre"));
                offre.setDescription(rs.getString("description"));
                offre.setSalaire(rs.getFloat("salaire"));
                offre.setType_contrat(Type_contrat.valueOf(rs.getString("type_contrat")));
                offre.setLocalisation(rs.getString("localisation"));
                offre.setDate_exp(rs.getTimestamp("date_exp").toLocalDateTime());
                offre.setNbr_employes_requis(rs.getInt("nbr_employes_requis"));
                offre.setId_entreprise(entrepriseId);

                offres.add(offre);
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération des offres de l'entreprise : " + e.getMessage());
        }
        return offres;
    }

    public Offre getById(int id) {
        String query = "SELECT * FROM offre WHERE id_offre = ?";
        Offre offre = null;

        try (PreparedStatement pst = cnx.prepareStatement(query)) {
            pst.setInt(1, id);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                offre = new Offre();
                offre.setId_offre(rs.getInt("id_offre"));
                offre.setTitre_offre(rs.getString("titre_offre"));
                offre.setDescription(rs.getString("description"));
                offre.setSalaire(rs.getFloat("salaire"));
                offre.setType_contrat(Type_contrat.valueOf(rs.getString("type_contrat")));
                offre.setLocalisation(rs.getString("localisation"));
                offre.setDate_pub(rs.getTimestamp("date_pub").toLocalDateTime());
                offre.setDate_exp(rs.getTimestamp("date_exp").toLocalDateTime());
                offre.setNbr_employes_requis(rs.getInt("nbr_employes_requis"));
                offre.setId_entreprise(rs.getInt("id_entreprise"));
            }

        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération de l'offre : " + e.getMessage());
        }

        return offre;
    }

    public void supprimerByEntreprise(int idEntreprise) {
        String query = "DELETE FROM offre WHERE id_entreprise = ?";

        try (PreparedStatement pst = cnx.prepareStatement(query)) {
            pst.setInt(1, idEntreprise);
            int rows = pst.executeUpdate();
            System.out.println("✅ " + rows + " offers deleted for entreprise ID: " + idEntreprise);
        } catch (SQLException e) {
            System.out.println("❌ Error deleting offers for entreprise ID: " + idEntreprise);
            e.printStackTrace();
        }
    }


    public boolean isUserJoined(String userId, int offerId) throws SQLException {
        String query = "SELECT COUNT(*) FROM user_offers WHERE user_id = ? AND offre_id = ?";
        try (PreparedStatement stmt = cnx.prepareStatement(query)) {
            stmt.setString(1, userId);
            stmt.setInt(2, offerId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
        return false;
    }


    public void joinOffer(String userId, int offerId) throws SQLException {
        if (isUserJoined(userId, offerId)) {
            System.out.println("⚠ User already joined this offer.");
            return;
        }

        String query = "INSERT INTO user_offers (user_id, offre_id) VALUES (?, ?)";
        try (PreparedStatement stmt = cnx.prepareStatement(query)) {
            stmt.setString(1, userId);
            stmt.setInt(2, offerId);
            stmt.executeUpdate();
            System.out.println("✅ User " + userId + " joined offer " + offerId);
        }
    }


    public void unjoinOffer(String userId, int offerId) throws SQLException {
        String query = "DELETE FROM user_offers WHERE user_id = ? AND offre_id = ?";
        try (PreparedStatement stmt = cnx.prepareStatement(query)) {
            stmt.setString(1, userId);
            stmt.setInt(2, offerId);
            stmt.executeUpdate();
            System.out.println("✅ User " + userId + " unjoined offer " + offerId);
        }
    }


    public List<Offre> getOffersByUser(String userId) throws SQLException {
        List<Offre> offres = new ArrayList<>();
        String query = "SELECT o.*, uo.status FROM offre o " +
                "JOIN user_offers uo ON o.id_offre = uo.offre_id " +
                "WHERE uo.user_id = ?";

        try (PreparedStatement stmt = cnx.prepareStatement(query)) {
            stmt.setString(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Offre offre = new Offre();
                offre.setId_offre(rs.getInt("id_offre"));
                offre.setTitre_offre(rs.getString("titre_offre"));
                offre.setDescription(rs.getString("description"));
                offre.setSalaire(rs.getFloat("salaire"));
                offre.setType_contrat(Type_contrat.valueOf(rs.getString("type_contrat")));
                offre.setLocalisation(rs.getString("localisation"));
                offre.setDate_pub(rs.getTimestamp("date_pub").toLocalDateTime());
                offre.setDate_exp(rs.getTimestamp("date_exp").toLocalDateTime());
                offre.setNbr_employes_requis(rs.getInt("nbr_employes_requis"));
                offre.setId_entreprise(rs.getInt("id_entreprise"));


                String status = rs.getString("status");
                System.out.println("📌 Offer ID: " + offre.getId_offre() + " | Status: " + status);

                offres.add(offre);
            }
        }
        return offres;
    }

    public List<User> getUsersWhoJoinedOffer(int offerId) throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT u.* FROM users u " +
                "INNER JOIN user_offre jo ON u.id = jo.id_user " +
                "WHERE jo.id_offre = ?";

        try (PreparedStatement stmt = cnx.prepareStatement(sql)) {
            stmt.setInt(1, offerId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                User user = new User();
                user.setId(rs.getString("id"));
                user.setName(rs.getString("name"));
                user.setSurname(rs.getString("surname"));
                user.setEmail(rs.getString("email"));
                user.setPhoneNumber(rs.getString("phone_number"));

                users.add(user);
            }
        }
        return users;
    }

    public int getTotalOffersByEntreprise(int entrepriseId) {
        String query = "SELECT COUNT(*) FROM offre WHERE id_entreprise = ?";
        try (PreparedStatement stmt = cnx.prepareStatement(query)) {
            stmt.setInt(1, entrepriseId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }


}
