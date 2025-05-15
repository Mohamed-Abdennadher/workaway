package entities;

import java.sql.Timestamp;

public class Reclamation {
    private int id;
    private String titre;
    private String description;
    private String statut;
    private int avis;
    private User user;
    private Timestamp date_creation;

    // ✅ Existing full constructor
    public Reclamation(int id, String titre, String description, String statut, int avis, User user, Timestamp date_creation) {
        this.id = id;
        this.titre = titre;
        this.description = description;
        this.statut = statut;
        this.avis = avis;
        this.user = user;
        this.date_creation = date_creation;
    }

    // ✅ Minimal constructor (Only ID & Title)
    public Reclamation(int id, String titre) {
        this.id = id;
        this.titre = titre;
    }

    // ✅ New Constructor to Support `ajouterReclamation`
    public Reclamation(User user, String titre, String description, String statut, int avis) {
        this.user = user;
        this.titre = titre;
        this.description = description;
        this.statut = statut;
        this.avis = avis;
        this.date_creation = new Timestamp(System.currentTimeMillis()); // Auto-generate creation time
    }

    // ✅ Getter and Setter methods
    public int getId() { return this.id; }
    public void setId(int id) { this.id = id; }

    public String getTitre() { return this.titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getDescription() { return this.description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatut() { return this.statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public int getAvis() { return this.avis; }
    public void setAvis(int avis) { this.avis = avis; }

    public User getUser() { return this.user; }
    public void setUser(User user) { this.user = user; }

    public Timestamp getDate_creation() { return this.date_creation; }
    public void setDate_creation(Timestamp date_creation) { this.date_creation = date_creation; }

    // ✅ Updated toString() for debugging
    @Override
    public String toString() {
        return "📌 [" + id + "] " + titre;
    }
}
