package service;


import entities.Entreprise;
import utils.DataSource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EntrepriseService implements IService <Entreprise>{

    private Connection cnx ;
    public EntrepriseService() {
        this.cnx = DataSource.getInstance().getConnection();
    }
    @Override
    public void ajouter(Entreprise e) {
        try {
            String req = "INSERT INTO entreprises (nom_entreprise, email_contact, tel_contact, secteur_activite, adresse, site_web, description, id_utilisateur) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement pstmt = cnx.prepareStatement(req, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, e.getNom_entreprise());
            pstmt.setString(2, e.getEmail_contact());
            pstmt.setString(3, e.getTel_contact());
            pstmt.setString(4, e.getSecteur_activite());
            pstmt.setString(5, e.getAdresse());
            pstmt.setString(6, e.getSite_web());
            pstmt.setString(7, e.getDescription());
            pstmt.setInt(8, e.getId_utilisateur()); // ✅ Ensure id_utilisateur is included

            int affectedRows = pstmt.executeUpdate();

            // Retrieve generated ID
            if (affectedRows > 0) {
                ResultSet generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    e.setId_entreprise(generatedKeys.getInt(1));
                }
                generatedKeys.close();
            }

            pstmt.close();
        } catch (SQLException ex) {
            System.out.println("Erreur lors de l'ajout de l'Entreprise : " + ex.getMessage());
        }
    }



    @Override
    public void modifier(Entreprise entreprise) {
        String requete = "UPDATE entreprises SET nom_entreprise=?, email_contact=?, tel_contact=?, secteur_activite=?, adresse=?, site_web=?, description=? WHERE id_entreprise=?";

        try {
            // Log the query for debugging purposes
            System.out.println("Executing update query: " + requete);

            // Prepare the statement
            PreparedStatement pst = cnx.prepareStatement(requete);

            // Set the parameters for the query
            pst.setString(1, entreprise.getNom_entreprise());
            pst.setString(2, entreprise.getEmail_contact());
            pst.setString(3, entreprise.getTel_contact().toString());
            pst.setString(4, entreprise.getSecteur_activite());
            pst.setString(5, entreprise.getAdresse());
            pst.setString(6, entreprise.getSite_web());
            pst.setString(7, entreprise.getDescription());
            pst.setInt(8, entreprise.getId_entreprise()); // Assuming id_entreprise is the unique identifier for the entreprise

            // Execute the update query
            int rowsAffected = pst.executeUpdate();

            // Check if the update was successful
            if (rowsAffected > 0) {
                System.out.println("Entreprise mis à jour avec succès.");
            } else {
                System.out.println("Aucun Entreprise trouvé ou l'Entreprise n'a pas été mis à jour.");
            }

        } catch (SQLException e) {
            System.out.println("Erreur lors de la mise à jour de l'Entreprise : " + e.getMessage());
        }


    }

    @Override
    public void supprimer(int id) {
        String requete = "DELETE FROM entreprises WHERE id_entreprise = ?";

        try {
            // Prepare the statement
            PreparedStatement pst = cnx.prepareStatement(requete);
            pst.setInt(1, id); // Set the ID parameter

            // Execute the query
            int rowsAffected = pst.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Offer with ID " + id + " has been deleted.");
            } else {
                System.out.println("Offre with ID " + id + " not found.");
            }

        } catch (SQLException e) {
            System.out.println("Error during delete: " + e.getMessage());
        }

    }

    @Override
    public Entreprise getOne(Entreprise entreprise) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public List<Entreprise> getAll() {

        List<Entreprise> Entreprises = new ArrayList<>();
        String requete = "SELECT * FROM entreprises"; // Requête pour récupérer tous les entreprises

        try (PreparedStatement pst = cnx.prepareStatement(requete);
             ResultSet rs = pst.executeQuery()) {

            // Parcourir les résultats et créer des objets entreprise
            while (rs.next()) {
                Entreprise entreprise = new Entreprise();
                entreprise.setId_entreprise(rs.getInt("id_entreprise"));
                entreprise.setNom_entreprise(rs.getString("nom_entreprise"));
                entreprise.setEmail_contact(rs.getString("email_contact"));
                entreprise.setTel_contact(rs.getString("tel_contact"));
                entreprise.setSecteur_activite(rs.getString("secteur_activite"));
                entreprise.setAdresse(rs.getString("adresse"));
                entreprise.setSite_web(rs.getString("site_web"));
                entreprise.setDescription(rs.getString("description"));


                // Ajouter l'entreprise à la liste
                Entreprises.add(entreprise);
            }

        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération des entreprises : " + e.getMessage());
        }

        // Retourner la liste des entreprises
        return Entreprises;
    }
    public Entreprise getById(int id) {
        Entreprise entreprise = null;
        String requete = "SELECT * FROM entreprises WHERE id_entreprise = ?";

        try (PreparedStatement pst = cnx.prepareStatement(requete)) {
            pst.setInt(1, id);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    entreprise = new Entreprise();
                    entreprise.setId_entreprise(rs.getInt("id_entreprise"));
                    entreprise.setNom_entreprise(rs.getString("nom_entreprise"));
                    entreprise.setEmail_contact(rs.getString("email_contact"));
                    entreprise.setTel_contact(rs.getString("tel_contact"));
                    entreprise.setSecteur_activite(rs.getString("secteur_activite"));
                    entreprise.setAdresse(rs.getString("adresse"));
                    entreprise.setSite_web(rs.getString("site_web"));
                    entreprise.setDescription(rs.getString("description"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération de l'entreprise par ID : " + e.getMessage());
        }
        return entreprise;
    }


}
