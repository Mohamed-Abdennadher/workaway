package entities;

import java.sql.Timestamp;

public class Reclamation {
    private int id;
    private String titre;
    private String description;
    private String statut;
    private int avis;
    private utilisateur user;
    private Timestamp date_creation;

    public Reclamation() {}

    // Constructeur pour insertion (sans id et date_creation, qui sont gérés par la BD)
    public Reclamation(utilisateur user, String titre, String description, String statut, int avis) {
        this.user = user;
        this.titre = titre;
        this.description = description;
        this.statut = statut;
        this.avis = avis;
    }

    // Constructeur complet
    public Reclamation(int id, String titre, String description, String statut, int avis, utilisateur user, Timestamp date_creation) {
        this.id = id;
        this.titre = titre;
        this.description = description;
        this.statut = statut;
        this.avis = avis;
        this.user = user;
        this.date_creation = date_creation;
    }

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public int getAvis() { return avis; }
    public void setAvis(int avis) { this.avis = avis; }

    public utilisateur getUser() { return user; }
    public void setUser(utilisateur user) { this.user = user; }

    public Timestamp getDate_creation() { return date_creation; }
    public void setDate_creation(Timestamp date_creation) { this.date_creation = date_creation; }

    @Override
    public String toString() {
        return "reclamation{" +
                "id=" + id +
                ", titre='" + titre + '\'' +
                ", description='" + description + '\'' +
                ", statut='" + statut + '\'' +
                ", avis=" + avis +
                ", user=" + user +
                ", date_creation=" + date_creation +
                '}';
    }
}
