package service;

import entities.Evenement;
import entities.Skill;
import entities.TypeEvenement;
import tools.DataSource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EventService implements IService<Evenement>{
    private Connection cnx;
    public EventService() {
        this.cnx = DataSource.getInstance().getConnection();
    }


    @Override
    public void ajouter(Evenement e) {
        try {
            String req = "INSERT INTO evenement (nomEvent, description, type, dateDebut, dateFin, maxParticipants, currentParticipants) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement pstmt = cnx.prepareStatement(req, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, e.getNomEvent());
            pstmt.setString(2, e.getDescription());
            pstmt.setString(3, e.getType().toString());
            pstmt.setTimestamp(4, Timestamp.valueOf(e.getDateDebut()));
            pstmt.setTimestamp(5, Timestamp.valueOf(e.getDateFin()));
            pstmt.setInt(6, e.getMaxParticipants());
            pstmt.setInt(7, e.getCurrentParticipants());

            pstmt.executeUpdate();

            // Récupérer l'ID généré
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                int eventId = rs.getInt(1);
                e.setIdEvent(eventId);
                ajouterSkills(e);
            }

        } catch (SQLException ex) {
            System.out.println("Erreur lors de l'ajout de l'événement : " + ex.getMessage());
        }

    }
    private void ajouterSkills(Evenement e) throws SQLException {
        String req = "INSERT INTO evenement_skills (evenement_id, skill_id) VALUES (?, ?)";
        PreparedStatement pstmt = cnx.prepareStatement(req);

        for (Skill skill : e.getSkillsRequired()) {
            // Vérifier que le skill_id existe dans la table skill avant de l'insérer
            if (skillExists(skill.getId())) {
                pstmt.setInt(1, e.getIdEvent());
                pstmt.setInt(2, skill.getId());
                pstmt.executeUpdate();
            } else {
                System.out.println("La compétence avec l'ID " + skill.getId() + " n'existe pas dans la table skill.");
            }
        }
    }

    private boolean skillExists(int skillId) throws SQLException {
        String query = "SELECT COUNT(*) FROM skill WHERE id = ?";
        PreparedStatement pstmt = cnx.prepareStatement(query);
        pstmt.setInt(1, skillId);
        ResultSet rs = pstmt.executeQuery();
        if (rs.next()) {
            return rs.getInt(1) > 0;
        }
        return false;
    }



    @Override
    public void modifier(Evenement evenement) {

        String requete = "UPDATE evenement SET nom_event=?, description=?, type=?, date_debut=?, date_fin=?, max_participants=?, current_participants=? WHERE id_event=?";

        try {
            // Log the query for debugging purposes
            System.out.println("Executing update query: " + requete);

            // Prepare the statement
            PreparedStatement pst = cnx.prepareStatement(requete);

            // Set the parameters for the query
            pst.setString(1, evenement.getNomEvent());
            pst.setString(2, evenement.getDescription());
            pst.setString(3, evenement.getType().toString());  // Assuming TypeEvenement is an enum, adjust if necessary
            pst.setTimestamp(4, Timestamp.valueOf(evenement.getDateDebut()));  // Convert LocalDateTime to Timestamp
            pst.setTimestamp(5, Timestamp.valueOf(evenement.getDateFin()));    // Convert LocalDateTime to Timestamp
            pst.setInt(6, evenement.getMaxParticipants());
            pst.setInt(7, evenement.getCurrentParticipants());
            pst.setInt(8, evenement.getIdEvent()); // Assuming id_event is the unique identifier for the event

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
    public void supprimer(int idEvenement) {
        String requete = "DELETE FROM evenement WHERE id_event = ?";

        try {
            // Prepare the statement
            PreparedStatement pst = cnx.prepareStatement(requete);
            pst.setInt(1, idEvenement); // Set the ID parameter

            // Execute the query
            int rowsAffected = pst.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Event with ID " + idEvenement + " has been deleted.");
            } else {
                System.out.println("Event with ID " + idEvenement + " not found.");
            }

        } catch (SQLException e) {
            System.out.println("Error during delete: " + e.getMessage());
        }
    }


    @Override
    public Evenement getOne(Evenement evenement) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public List<Evenement> getAll() {
        List<Evenement> evenements = new ArrayList<>();
        String requete = "SELECT * FROM evenement"; // Requête pour récupérer tous les événements

        try (PreparedStatement pst = cnx.prepareStatement(requete);
             ResultSet rs = pst.executeQuery()) {

            // Parcourir les résultats et créer des objets Evenement
            while (rs.next()) {
                Evenement evenement = new Evenement();
                evenement.setIdEvent(rs.getInt("idEvent"));
                evenement.setNomEvent(rs.getString("nomEvent"));
                evenement.setDescription(rs.getString("type"));
                evenement.setType(TypeEvenement.valueOf(rs.getString("type"))); // Conversion String -> Enum
                evenement.setDateDebut(rs.getTimestamp("dateDebut").toLocalDateTime());
                evenement.setDateFin(rs.getTimestamp("dateFin").toLocalDateTime());
                evenement.setMaxParticipants(rs.getInt("maxParticipants"));
                evenement.setCurrentParticipants(rs.getInt("currentParticipants"));

                // Ajouter l'événement à la liste
                evenements.add(evenement);
            }

        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération des événements : " + e.getMessage());
        }

        // Retourner la liste des événements
        return evenements;
    }


}
