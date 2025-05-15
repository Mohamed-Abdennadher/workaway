package entities;

import java.sql.SQLException;
import java.time.LocalDateTime;
import service.ReclamationService;
import service.UserService;


public class TraitementReclamation {
    private int idT;
    private int idR;
    private String idU;  // Gardé en String si c'est un UUID
    private String commentaire;
    private LocalDateTime dateTraitement;

    public TraitementReclamation(int idT, int idR, String idU, String commentaire, LocalDateTime dateTraitement) {
        this.idT = idT;
        this.idR = idR;
        this.idU = idU;
        this.commentaire = commentaire;
        this.dateTraitement = dateTraitement;
    }

    public int getIdT() {
        return this.idT;
    }

    public void setIdT(int idT) {
        this.idT = idT;
    }

    public int getIdR() {
        return this.idR;
    }

    public void setIdR(int idR) {
        this.idR = idR;
    }

    public String getIdU() {
        return this.idU;
    }

    public void setIdU(String idU) {
        this.idU = idU;
    }

    public String getCommentaire() {
        return this.commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public LocalDateTime getDateTraitement() {
        return this.dateTraitement;
    }

    public void setDateTraitement(LocalDateTime dateTraitement) {
        this.dateTraitement = dateTraitement;
    }

    public Reclamation getReclamation() {
        ReclamationService reclamationService = new ReclamationService();
        try {
            return reclamationService.getById(this.idR);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public User getUser() {
        UserService userService = new UserService();  // Gardé tel quel
        return userService.findById(this.idU);
    }

    @Override
    public String toString() {
        return "TraitementReclamation{" +
                "idT=" + idT +
                ", idR=" + idR +
                ", idU='" + idU + '\'' +
                ", commentaire='" + commentaire + '\'' +
                ", dateTraitement=" + dateTraitement +
                '}';
    }
}
