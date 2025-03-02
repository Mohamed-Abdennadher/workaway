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
        String req = "INSERT INTO visa (type_doc, fichier, date_upload, lien_paiement, status, id_user) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pst = cnx.prepareStatement(req)) {
            pst.setString(1, visa.getTypeDoc());
            pst.setBytes(2, visa.getFichier());
            pst.setTimestamp(3, new Timestamp(visa.getDateUpload().getTime()));
            pst.setString(4, visa.getLienPaiement());
            pst.setString(5, visa.getStatus());
            pst.setString(6, visa.getIdUser()); // ✅ UUID stocké comme String
            pst.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Erreur lors de l'ajout du visa : " + e.getMessage());
        }
    }

    public boolean aDejaAjouteTousLesDocuments(String idUser) {
        String req = "SELECT COUNT(DISTINCT type_doc) AS total FROM visa WHERE id_user=?";
        try (PreparedStatement pst = cnx.prepareStatement(req)) {
            pst.setString(1, idUser);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                int count = rs.getInt("total");
                System.out.println("DEBUG: Nombre de documents ajoutés = " + count);
                return count >= 3; // ✅ Vérifie si l'utilisateur a déjà 3 types de documents
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la vérification des documents : " + e.getMessage());
        }
        return false;
    }
    public boolean aDejaAjouteType(String idUser, String typeDoc) {
        String req = "SELECT COUNT(*) FROM visa WHERE id_user=? AND type_doc=?";
        try (PreparedStatement pst = cnx.prepareStatement(req)) {
            pst.setString(1, idUser);
            pst.setString(2, typeDoc);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la vérification du type de document : " + e.getMessage());
        }
        return false;
    }






    public void modifier(Visa visa) {
        String req = "UPDATE visa SET type_doc=?, fichier=?, date_upload=?, lien_paiement=?, status=?, id_user=? WHERE id_doc=?";
        try (PreparedStatement pst = cnx.prepareStatement(req)) {
            pst.setString(1, visa.getTypeDoc());
            pst.setBytes(2, visa.getFichier());
            pst.setTimestamp(3, new Timestamp(visa.getDateUpload().getTime()));
            pst.setString(4, visa.getLienPaiement());
            pst.setString(5, visa.getStatus());
            pst.setString(6, visa.getIdUser()); // ✅ Correction : UUID géré sous String
            pst.setInt(7, visa.getIdDoc());
            pst.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Erreur lors de la modification du visa : " + e.getMessage());
        }
    }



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
                        rs.getString("status"),
                        rs.getString("id_user") // ✅ Correction : id_user est un String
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
                        rs.getString("status"),
                        rs.getString("id_user") // ✅ Correction : id_user est un String
                ));
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération des visas : " + e.getMessage());
        }
        return visas;
    }

    public List<Visa> getByUser(String idUser) {
        List<Visa> visas = new ArrayList<>();
        String req = "SELECT * FROM visa WHERE id_user=?";
        try (PreparedStatement pst = cnx.prepareStatement(req)) {
            pst.setString(1, idUser); // ✅ Correction : idUser est un String
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                visas.add(new Visa(
                        rs.getInt("id_doc"),
                        rs.getString("type_doc"),
                        rs.getBytes("fichier"),
                        rs.getTimestamp("date_upload"),
                        rs.getString("lien_paiement"),
                        rs.getString("status"),
                        rs.getString("id_user") // ✅ Correction : id_user est un String
                ));
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération des visas pour l'utilisateur : " + e.getMessage());
        }
        return visas;
    }
}
