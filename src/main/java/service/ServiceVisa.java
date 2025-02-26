package service;

import entities.Visa;
import utils.DataSource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceVisa {

    private Connection cnx;

    public ServiceVisa() {
        this.cnx = DataSource.getInstance().getConnection();
    }

    public void ajouter(Visa visa) {
        String req = "INSERT INTO visa (type_doc, fichier, date_upload, lien_paiement, status) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pst = cnx.prepareStatement(req)) {
            pst.setString(1, visa.getTypeDoc());
            pst.setBytes(2, visa.getFichier());
            pst.setTimestamp(3, new Timestamp(visa.getDateUpload().getTime()));
            pst.setString(4, visa.getLienPaiement());
            pst.setString(5, visa.getStatus());
            pst.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Erreur lors de l'ajout du visa : " + e.getMessage());
        }
    }

    public void modifier(Visa visa) {
        String req = "UPDATE visa SET type_doc=?, fichier=?, date_upload=?, lien_paiement=?, status=? WHERE id_doc=?";
        try (PreparedStatement pst = cnx.prepareStatement(req)) {
            pst.setString(1, visa.getTypeDoc());
            pst.setBytes(2, visa.getFichier());
            pst.setTimestamp(3, new Timestamp(visa.getDateUpload().getTime()));
            pst.setString(4, visa.getLienPaiement());
            pst.setString(5, visa.getStatus());
            pst.setInt(6, visa.getIdDoc());
            pst.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Erreur lors de la modification du visa : " + e.getMessage());
        }
    }

    // **AJOUT DE LA MÉTHODE SUPPRIMER**
    public void supprimer(int id) {
        String req = "DELETE FROM visa WHERE id_doc=?";
        try (PreparedStatement pst = cnx.prepareStatement(req)) {
            pst.setInt(1, id);
            pst.executeUpdate();
            System.out.println("Visa supprimé avec succès !");
        } catch (SQLException e) {
            System.out.println("Erreur lors de la suppression du visa : " + e.getMessage());
        }
    }

    public Visa getOne(int id) {
        String req = "SELECT * FROM visa WHERE id_doc=?";
        try (PreparedStatement pst = cnx.prepareStatement(req)) {
            pst.setInt(1, id);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return new Visa(
                        rs.getInt("id_doc"),
                        rs.getString("type_doc"),
                        rs.getBytes("fichier"),
                        rs.getTimestamp("date_upload"),
                        rs.getString("lien_paiement"),
                        rs.getString("status")
                );
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération du visa : " + e.getMessage());
        }
        return null;
    }

    public List<Visa> getAll() {
        List<Visa> visas = new ArrayList<>();
        String req = "SELECT * FROM visa";
        try (Statement st = cnx.createStatement(); ResultSet rs = st.executeQuery(req)) {
            while (rs.next()) {
                visas.add(new Visa(
                        rs.getInt("id_doc"),
                        rs.getString("type_doc"),
                        rs.getBytes("fichier"),
                        rs.getTimestamp("date_upload"),
                        rs.getString("lien_paiement"),
                        rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération des visas : " + e.getMessage());
        }
        return visas;
    }
}
