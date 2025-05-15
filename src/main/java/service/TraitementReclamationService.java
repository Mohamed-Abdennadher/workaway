//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package service;

import entities.TraitementReclamation;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import utils.DataSource;

public class TraitementReclamationService {
    private final Connection conn = DataSource.getInstance().getConnection();

    public TraitementReclamationService() {
    }

    public void create(TraitementReclamation traitement) throws SQLException {
        String sql = "INSERT INTO traitements_reclamations (id_r, id_u, commentaire, date_traitement) VALUES (?, ?, ?, ?)";
        PreparedStatement stmt = this.conn.prepareStatement(sql);

        try {
            stmt.setInt(1, traitement.getIdR());
            stmt.setInt(2, Integer.parseInt(traitement.getIdU()));
            stmt.setString(3, traitement.getCommentaire());
            stmt.setTimestamp(4, new Timestamp(System.currentTimeMillis()));
            stmt.executeUpdate();
        } catch (Throwable var7) {
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (Throwable var6) {
                    var7.addSuppressed(var6);
                }
            }

            throw var7;
        }

        if (stmt != null) {
            stmt.close();
        }

    }

    public List<TraitementReclamation> getAll() throws SQLException {
        String sql = "SELECT * FROM traitements_reclamations";
        List<TraitementReclamation> traitements = new ArrayList();
        Statement stmt = this.conn.createStatement();

        try {
            ResultSet rs = stmt.executeQuery(sql);

            try {
                while(rs.next()) {
                    int id_t = rs.getInt("id_t");
                    int id_r = rs.getInt("id_r");
                    String id_u = rs.getString("id_u");
                    String commentaire = rs.getString("commentaire");
                    Timestamp dateTraitement = rs.getTimestamp("date_traitement");
                    TraitementReclamation traitement = new TraitementReclamation(id_t, id_r, id_u, commentaire, dateTraitement.toLocalDateTime());
                    traitements.add(traitement);
                }
            } catch (Throwable var13) {
                if (rs != null) {
                    try {
                        rs.close();
                    } catch (Throwable var12) {
                        var13.addSuppressed(var12);
                    }
                }

                throw var13;
            }

            if (rs != null) {
                rs.close();
            }
        } catch (Throwable var14) {
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (Throwable var11) {
                    var14.addSuppressed(var11);
                }
            }

            throw var14;
        }

        if (stmt != null) {
            stmt.close();
        }

        return traitements;
    }

    public void update(TraitementReclamation traitement) throws SQLException {
        String sql = "UPDATE traitements_reclamations SET id_r = ?, id_u = ?, commentaire = ?, date_traitement = ? WHERE id_t = ?";
        PreparedStatement stmt = this.conn.prepareStatement(sql);

        try {
            stmt.setInt(1, traitement.getIdR());
            stmt.setInt(2, 0);
            stmt.setString(3, traitement.getCommentaire());
            stmt.setTimestamp(4, new Timestamp(System.currentTimeMillis()));
            stmt.setInt(5, traitement.getIdT());
            stmt.executeUpdate();
        } catch (Throwable var7) {
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (Throwable var6) {
                    var7.addSuppressed(var6);
                }
            }

            throw var7;
        }

        if (stmt != null) {
            stmt.close();
        }

    }

    public void delete(int id_t) throws SQLException {
        String sql = "DELETE FROM traitements_reclamations WHERE id_t = ?";
        PreparedStatement stmt = this.conn.prepareStatement(sql);

        try {
            stmt.setInt(1, id_t);
            stmt.executeUpdate();
        } catch (Throwable var7) {
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (Throwable var6) {
                    var7.addSuppressed(var6);
                }
            }

            throw var7;
        }

        if (stmt != null) {
            stmt.close();
        }

    }

    public TraitementReclamation getById(int id_t) throws SQLException {
        String sql = "SELECT * FROM traitements_reclamations WHERE id_t = ?";
        PreparedStatement stmt = this.conn.prepareStatement(sql);

        TraitementReclamation var9;
        label40: {
            try {
                stmt.setInt(1, id_t);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    int id_r = rs.getInt("id_r");
                    String  id_u = rs.getString ("id_u");
                    String commentaire = rs.getString("commentaire");
                    Timestamp dateTraitement = rs.getTimestamp("date_traitement");
                    var9 = new TraitementReclamation(id_t, id_r, id_u, commentaire, dateTraitement.toLocalDateTime());
                    break label40;
                }
            } catch (Throwable var11) {
                if (stmt != null) {
                    try {
                        stmt.close();
                    } catch (Throwable var10) {
                        var11.addSuppressed(var10);
                    }
                }

                throw var11;
            }

            if (stmt != null) {
                stmt.close();
            }

            return null;
        }

        if (stmt != null) {
            stmt.close();
        }

        return var9;
    }

    public boolean reclamationExiste(int idReclamation) throws SQLException {
        String sql = "SELECT 1 FROM reclamations WHERE id_r = ?";
        PreparedStatement stmt = this.conn.prepareStatement(sql);

        boolean var5;
        try {
            stmt.setInt(1, idReclamation);
            ResultSet rs = stmt.executeQuery();
            var5 = rs.next();
        } catch (Throwable var7) {
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (Throwable var6) {
                    var7.addSuppressed(var6);
                }
            }

            throw var7;
        }

        if (stmt != null) {
            stmt.close();
        }

        return var5;
    }
}
