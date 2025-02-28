package service;


import entities.Entreprise;
import enums.Role;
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
            String req = "INSERT INTO entreprises (nom_entreprise, email_contact, tel_contact, secteur_activite, adresse, site_web, description, id_user) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement pstmt = cnx.prepareStatement(req, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, e.getNom_entreprise());
            pstmt.setString(2, e.getEmail_contact());
            pstmt.setString(3, e.getTel_contact());
            pstmt.setString(4, e.getSecteur_activite());
            pstmt.setString(5, e.getAdresse());
            pstmt.setString(6, e.getSite_web());
            pstmt.setString(7, e.getDescription());
            pstmt.setString(8, e.getId_user());

            int affectedRows = pstmt.executeUpdate();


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

            System.out.println("Executing update query: " + requete);


            PreparedStatement pst = cnx.prepareStatement(requete);


            pst.setString(1, entreprise.getNom_entreprise());
            pst.setString(2, entreprise.getEmail_contact());
            pst.setString(3, entreprise.getTel_contact().toString());
            pst.setString(4, entreprise.getSecteur_activite());
            pst.setString(5, entreprise.getAdresse());
            pst.setString(6, entreprise.getSite_web());
            pst.setString(7, entreprise.getDescription());
            pst.setInt(8, entreprise.getId_entreprise());


            int rowsAffected = pst.executeUpdate();


            if (rowsAffected > 0) {
                System.out.println("Entreprise mis à jour avec succès.");
            } else {
                System.out.println("Aucun Entreprise trouvé ou l'Entreprise n'a pas été mis à jour.");
            }

        } catch (SQLException e) {
            System.out.println("Erreur lors de la mise à jour de l'Entreprise : " + e.getMessage());
        }

    }

    public void supprimer(int id) {
        OfferService offerService = new OfferService();
        UserService userService = UserService.getInstance();
        String representantId = null;

        try {

            String getUserQuery = "SELECT id_user FROM entreprises WHERE id_entreprise = ?";
            try (PreparedStatement pst = cnx.prepareStatement(getUserQuery)) {
                pst.setInt(1, id);
                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        representantId = rs.getString("id_user");
                    }
                }
            }


            System.out.println("🔄 Deleting related offers for entreprise ID: " + id);
            offerService.supprimerByEntreprise(id);


            String query = "DELETE FROM entreprises WHERE id_entreprise = ?";
            try (PreparedStatement pst = cnx.prepareStatement(query)) {
                pst.setInt(1, id);
                int rowsAffected = pst.executeUpdate();
                if (rowsAffected > 0) {
                    System.out.println("✅ Entreprise with ID " + id + " has been deleted.");
                } else {
                    System.out.println("❌ No Entreprise found with ID " + id);
                }
            }


            if (representantId != null) {
                boolean roleUpdated = userService.updateUserRole(representantId, Role.USER);
                System.out.println("✅ Role change DB update result: " + roleUpdated);
            }

        } catch (SQLException e) {
            System.out.println("❌ Error during entreprise deletion: " + e.getMessage());
            e.printStackTrace();
        }
    }


    @Override
    public Entreprise getOne(Entreprise entreprise) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public List<Entreprise> getAll() {

        List<Entreprise> Entreprises = new ArrayList<>();
        String requete = "SELECT * FROM entreprises";

        try (PreparedStatement pst = cnx.prepareStatement(requete);
             ResultSet rs = pst.executeQuery()) {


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



                Entreprises.add(entreprise);
            }

        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération des entreprises : " + e.getMessage());
        }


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

    public boolean existsByEmail(String email) {
        String query = "SELECT COUNT(*) FROM entreprises WHERE email_contact = ?";
        try (PreparedStatement pst = cnx.prepareStatement(query)) {
            pst.setString(1, email);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la vérification de l'email : " + e.getMessage());
        }
        return false;
    }

    public boolean existsByPhone(String phone) {
        String query = "SELECT COUNT(*) FROM entreprises WHERE tel_contact = ?";
        try (PreparedStatement pst = cnx.prepareStatement(query)) {
            pst.setString(1, phone);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la vérification du téléphone : " + e.getMessage());
        }
        return false;
    }

    public boolean existsByWebsite(String website) {
        String query = "SELECT COUNT(*) FROM entreprises WHERE site_web = ?";
        try (PreparedStatement pst = cnx.prepareStatement(query)) {
            pst.setString(1, website);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la vérification du site Web : " + e.getMessage());
        }
        return false;
    }


    public boolean existsByUserId(String userId) {
        String query = "SELECT COUNT(*) FROM entreprises WHERE id_user = ?";
        try (PreparedStatement stm = cnx.prepareStatement(query)) {
            stm.setString(1, userId);
            try (ResultSet rs = stm.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public Entreprise getByUserId(String userId) {
        Entreprise entreprise = null;
        String query = "SELECT * FROM entreprises WHERE id_user = ?";

        try (PreparedStatement pst = cnx.prepareStatement(query)) {
            pst.setString(1, userId);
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
                    entreprise.setId_user(userId);
                }
            }
        } catch (SQLException e) {
            System.out.println("❌ Erreur lors de la récupération de l'entreprise par ID utilisateur : " + e.getMessage());
        }
        return entreprise;
    }


}
