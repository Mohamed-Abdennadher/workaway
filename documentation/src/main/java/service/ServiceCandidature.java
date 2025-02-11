package service;

import entity.Candidature;
import service.IService;
import tools.DataSource;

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
        String req = "INSERT INTO Candidature (id_cv, lien_cv) VALUES (?, ?)";
        try (PreparedStatement pst = cnx.prepareStatement(req)) {
            pst.setInt(1, candidature.getIdCv());
            pst.setString(2, candidature.getLienCv());
            pst.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    @Override
    public void modifier(Candidature candidature) {
        String req = "UPDATE Candidature SET id_cv=?, lien_cv=? WHERE id_candidature=?";
        try (PreparedStatement pst = cnx.prepareStatement(req)) {
            pst.setInt(1, candidature.getIdCv());
            pst.setString(2, candidature.getLienCv());
            pst.setInt(3, candidature.getIdCandidature());
            pst.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    @Override
    public void supprimer(int id) {
        String req = "DELETE FROM Candidature WHERE id_candidature=?";
        try (PreparedStatement pst = cnx.prepareStatement(req)) {
            pst.setInt(1, id);
            pst.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    @Override
    public Candidature getOne(int id) {
        String req = "SELECT * FROM Candidature WHERE id_candidature=?";
        try (PreparedStatement pst = cnx.prepareStatement(req)) {
            pst.setInt(1, id);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return new Candidature(
                        rs.getInt("id_candidature"),
                        rs.getInt("id_cv"),
                        rs.getString("lien_cv")
                );
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return null;
    }

    @Override
    public List<Candidature> getAll() {
        List<Candidature> candidatures = new ArrayList<>();
        String req = "SELECT * FROM Candidature";
        try (Statement st = cnx.createStatement(); ResultSet rs = st.executeQuery(req)) {
            while (rs.next()) {
                candidatures.add(new Candidature(
                        rs.getInt("id_candidature"),
                        rs.getInt("id_cv"),
                        rs.getString("lien_cv")
                ));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return candidatures;
    }
}