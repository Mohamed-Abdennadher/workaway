package service;

import entities.Evenement;
import entities.Formation;
import entities.TypeEvenement;
import tools.DataSource;

import java.sql.*;
import java.util.List;
import tools.DataSource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FormationService implements IService<Formation>{

    private Connection cnx;

    public FormationService() throws SQLException {
        this.cnx = DataSource.getInstance().getConnection();    }

    @Override
    public void ajouter(Formation formation) {
        try {
            String req = "INSERT INTO formation (nomFormation, description, dateDebut, dateFin, maxParticipants, currentParticipants) VALUES (?, ?, ?, ?, ?, ?)";

            PreparedStatement pstmt = cnx.prepareStatement(req, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, formation.getNomFormation());
            pstmt.setString(2, formation.getDescription());
            pstmt.setTimestamp(3, Timestamp.valueOf(formation.getDateDebut()));
            pstmt.setTimestamp(4, Timestamp.valueOf(formation.getDateFin()));
            pstmt.setInt(5, formation.getMaxParticipants());
            pstmt.setInt(6, formation.getCurrentParticipants());

            pstmt.executeUpdate();

            ResultSet generatedKeys = pstmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                int generatedId = generatedKeys.getInt(1);
                System.out.println("Formation ajoutée avec ID : " + generatedId);
            } else {
                System.out.println("Échec de l'ajout de la formation.");
            }

        } catch (SQLException ex) {
            System.out.println("Erreur lors de l'ajout de la formation : " + ex.getMessage());
        }
    }


    @Override
    public void modifier(Formation formation) {
        String requete = "UPDATE formation SET nomFormation=?, description=?, dateDebut=?, dateFin=?, maxParticipants=?, currentParticipants=? WHERE idFormation=?";

        try {
            // Log the query for debugging purposes
            System.out.println("Executing update query: " + requete);

            // Prepare the statement
            PreparedStatement pst = cnx.prepareStatement(requete);

            // Set the parameters for the query
            pst.setString(1, formation.getNomFormation());
            pst.setString(2, formation.getDescription());
            pst.setTimestamp(3, Timestamp.valueOf(formation.getDateDebut()));  // Convert LocalDateTime to Timestamp
            pst.setTimestamp(4, Timestamp.valueOf(formation.getDateFin()));    // Convert LocalDateTime to Timestamp
            pst.setInt(5, formation.getMaxParticipants());
            pst.setInt(6, formation.getCurrentParticipants());
            pst.setInt(7, formation.getIdFormation()); // Assuming id_event is the unique identifier for the event

            // Execute the update query
            int rowsAffected = pst.executeUpdate();

            // Check if the update was successful
            if (rowsAffected > 0) {
                System.out.println("Événement mis à jour avec succès.");
            } else {
                System.out.println("Aucun événement trouvé ou l'événement n'a pas été mis à jour.");
            }

        } catch (SQLException e) {
            System.out.println("Erreur lors de la mise à jour de l'événement : " + e.getMessage());
        }

        }



    @Override
    public void supprimer(int id) {
        String requete = "DELETE FROM formation WHERE idFormation = ?";

        try {
            // Prepare the statement
            PreparedStatement pst = cnx.prepareStatement(requete);
            pst.setInt(1, id); // Set the ID parameter

            // Execute the query
            int rowsAffected = pst.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Event with ID " + id + " has been deleted.");
            } else {
                System.out.println("Event with ID " + id + " not found.");
            }

        } catch (SQLException e) {
            System.out.println("Error during delete: " + e.getMessage());
        }

    }

    @Override
    public Formation getOne(Formation formation) {
        return null;
    }

    @Override
    public List<Formation> getAll() {
        List<Formation> formations = new ArrayList<>();
        String requete = "SELECT * FROM formation"; // Requête pour récupérer tous les événements

        try (PreparedStatement pst = cnx.prepareStatement(requete);
             ResultSet rs = pst.executeQuery()) {

            // Parcourir les résultats et créer des objets Evenement
            while (rs.next()) {
                Formation formation = new Formation();
                formation.setIdFormation(rs.getInt("idFormation"));
                formation.setNomFormation(rs.getString("nomFormation"));
                formation.setDescription(rs.getString("description"));
                formation.setDateDebut(rs.getTimestamp("dateDebut").toLocalDateTime());
                formation.setDateFin(rs.getTimestamp("dateFin").toLocalDateTime());
                formation.setMaxParticipants(rs.getInt("maxParticipants"));
                formation.setCurrentParticipants(rs.getInt("currentParticipants"));

                // Ajouter l'événement à la liste
                formations.add(formation);
            }

        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération des événements : " + e.getMessage());
        }

        // Retourner la liste des événements
        return formations;    }
}
