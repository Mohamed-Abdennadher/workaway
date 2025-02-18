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
        String req = "INSERT INTO candidature (id_cv, lien_cv) VALUES (?, ?)";
        try (PreparedStatement pst = cnx.prepareStatement(req)) {
            pst.setInt(1, candidature.getIdCv());
            pst.setBytes(2, candidature.getLienCv());  // Insertion du fichier sous forme de byte[]
            pst.executeUpdate();
            System.out.println("Candidature ajoutée avec succès !");
        } catch (SQLException e) {
            System.out.println("Erreur lors de l'ajout de la candidature : " + e.getMessage());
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
                        rs.getInt("id_cv"),
                        rs.getBytes("lien_cv")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Erreur lors de la récupération des candidatures : " + e.getMessage());
        }
        return candidatures;
    }
}
