package entities;

public class utilisateur {
    private int id_u;
    private String nom;
    private String email;
    private String mot_de_passe;
    private String role;

    // Constructeur mis à jour
    public utilisateur(int id_u, String nom, String email, String mot_de_passe, String role) {
        this.id_u = id_u;
        this.nom = nom;
        this.email = email;
        this.mot_de_passe = mot_de_passe;
        this.role = role;
    }

    // Getters et setters
    public int getId_u() { return id_u; }
    public void setId_u(int id_u) { this.id_u = id_u; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMot_de_passe() { return mot_de_passe; }
    public void setMot_de_passe(String mot_de_passe) { this.mot_de_passe = mot_de_passe; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    @Override
    public String toString() {
        return "user{" +
                "id_u=" + id_u +
                ", nom='" + nom + '\'' +
                ", email='" + email + '\'' +
                ", mot_de_passe='" + mot_de_passe + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}
