package models;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import services.ReclamationService;
import services.UserService;
import java.sql.SQLException;



public class TraitementReclamation {

    private int idT;
    private int idR;
    private int idU;
    private String commentaire;
    private LocalDateTime dateTraitement;

    // Constructor
    public TraitementReclamation(int idT, int idR, int idU, String commentaire, LocalDateTime dateTraitement) {
        this.idT = idT;
        this.idR = idR;
        this.idU = idU;
        this.commentaire = commentaire;
        this.dateTraitement = dateTraitement;
    }

    // Getters and Setters
    public int getIdT() {
        return idT;
    }

    public void setIdT(int idT) {
        this.idT = idT;
    }

    public int getIdR() {
        return idR;
    }

    public void setIdR(int idR) {
        this.idR = idR;
    }

    public int getIdU() {
        return idU;
    }

    public void setIdU(int idU) {
        this.idU = idU;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public LocalDateTime getDateTraitement() {
        return dateTraitement;
    }

    public void setDateTraitement(LocalDateTime dateTraitement) {
        this.dateTraitement = dateTraitement;
    }

    public Reclamation getReclamation() {
        ReclamationService reclamationService = new ReclamationService();
        try {
            return reclamationService.getById(idR);  // Utilise le service pour récupérer la réclamation
        } catch (SQLException e) {
            e.printStackTrace();  // Handle the exception as needed
            return null;  // or handle this in a way that fits your requirements
        }
    }


    public User getUser() {
        try {
            UserService userService = new UserService();
            return userService.getById(idU);  // Utilise le service pour récupérer l'utilisateur
        } catch (SQLException e) {
            // Handle the exception (maybe log it or throw a runtime exception)
            e.printStackTrace();
            return null;  // or handle it as you prefer
        }
    }

}
