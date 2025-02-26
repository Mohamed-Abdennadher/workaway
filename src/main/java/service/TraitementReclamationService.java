package service;

import entities.TraitementReclamation;
import utils.DataSource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TraitementReclamationService {

    private final Connection conn;

    public TraitementReclamationService() {
        this.conn = DataSource.getInstance().getConnection();
    }

    // Créer un nouveau traitement de réclamation
    public void create(TraitementReclamation traitement) throws SQLException {
        String sql = "INSERT INTO traitements_reclamations (id_r, id_u, commentaire, date_traitement) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            // Utilisez une valeur arbitraire pour id_u, par exemple 0, puisque l'utilisateur n'est pas encore lié
            stmt.setInt(1, traitement.getIdR()); // id_r
            stmt.setInt(2, traitement.getIdU()); // Valeur temporaire pour id_u
            stmt.setString(3, traitement.getCommentaire()); // commentaire
            stmt.setTimestamp(4, new Timestamp(System.currentTimeMillis())); // date_traitement (valeur actuelle)

            stmt.executeUpdate();
        }
    }

    // Lire tous les traitements
    public List<TraitementReclamation> getAll() throws SQLException {
        String sql = "SELECT * FROM traitements_reclamations";
        List<TraitementReclamation> traitements = new ArrayList<>();
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int id_t = rs.getInt("id_t");
                int id_r = rs.getInt("id_r");
                int id_u = rs.getInt("id_u"); // Ignorer pour l'instant
                String commentaire = rs.getString("commentaire");
                Timestamp dateTraitement = rs.getTimestamp("date_traitement");

                // Créez un objet TraitementReclamation avec les valeurs récupérées
                TraitementReclamation traitement = new TraitementReclamation(id_t, id_r, id_u, commentaire, dateTraitement.toLocalDateTime());
                traitements.add(traitement);
            }
        }
        return traitements;
    }

    // Mettre à jour un traitement
    public void update(TraitementReclamation traitement) throws SQLException {
        String sql = "UPDATE traitements_reclamations SET id_r = ?, id_u = ?, commentaire = ?, date_traitement = ? WHERE id_t = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            // Utilisez une valeur arbitraire pour id_u, par exemple 0, puisque l'utilisateur n'est pas encore lié
            stmt.setInt(1, traitement.getIdR()); // id_r
            stmt.setInt(2, 0); // Valeur temporaire pour id_u
            stmt.setString(3, traitement.getCommentaire()); // commentaire
            stmt.setTimestamp(4, new Timestamp(System.currentTimeMillis())); // date_traitement
            stmt.setInt(5, traitement.getIdT()); // id_t

            stmt.executeUpdate();
        }
    }

    // Supprimer un traitement
    public void delete(int id_t) throws SQLException {
        String sql = "DELETE FROM traitements_reclamations WHERE id_t = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id_t);
            stmt.executeUpdate();
        }
    }

    // Obtenir un traitement par ID
    public TraitementReclamation getById(int id_t) throws SQLException {
        String sql = "SELECT * FROM traitements_reclamations WHERE id_t = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id_t);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int id_r = rs.getInt("id_r");
                int id_u = rs.getInt("id_u");
                String commentaire = rs.getString("commentaire");
                Timestamp dateTraitement = rs.getTimestamp("date_traitement");

                return new TraitementReclamation(id_t, id_r, id_u, commentaire, dateTraitement.toLocalDateTime());
            }
        }
        return null; // Si le traitement n'est pas trouvé
    }
    public boolean reclamationExiste(int idReclamation) throws SQLException {
        String sql = "SELECT 1 FROM reclamations WHERE id_r = ?"; // Requête pour vérifier si l'ID existe
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idReclamation);
            ResultSet rs = stmt.executeQuery();
            return rs.next();  // Si une ligne est retournée, cela signifie que l'ID existe
        }
    }

}
