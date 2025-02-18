package entities;

import java.util.Objects;


public class Entreprise {
    private int id_entreprise;
    private String nom_entreprise;
    private String email_contact;
    private String tel_contact;
    private String secteur_activite;
    private String adresse;
    private String site_web;
    private String description;
    private int id_utilisateur;


    public int getId_entreprise() {
        return id_entreprise;
    }

    public void setId_entreprise(int id_entreprise) {
        this.id_entreprise = id_entreprise;
    }

    public String getNom_entreprise() {
        return nom_entreprise;
    }

    public void setNom_entreprise(String nom_entreprise) {
        this.nom_entreprise = nom_entreprise;
    }

    public String getEmail_contact() {
        return email_contact;
    }

    public void setEmail_contact(String email_contact) {
        this.email_contact = email_contact;
    }

    public String getTel_contact() {
        return tel_contact;
    }

    public void setTel_contact(String tel_contact) {
        this.tel_contact = tel_contact;
    }

    public String getSecteur_activite() {
        return secteur_activite;
    }

    public void setSecteur_activite(String secteur_activite) {
        this.secteur_activite = secteur_activite;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getSite_web() {
        return site_web;
    }

    public void setSite_web(String site_web) {
        this.site_web = site_web;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getId_utilisateur() {
        return id_utilisateur;
    }

    public void setId_utilisateur(int id_utilisateur) {
        this.id_utilisateur = id_utilisateur;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Entreprise that = (Entreprise) o;
        return id_entreprise == that.id_entreprise && id_utilisateur == that.id_utilisateur && Objects.equals(nom_entreprise, that.nom_entreprise) && Objects.equals(email_contact, that.email_contact) && Objects.equals(tel_contact, that.tel_contact) && Objects.equals(secteur_activite, that.secteur_activite) && Objects.equals(adresse, that.adresse) && Objects.equals(site_web, that.site_web) && Objects.equals(description, that.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id_entreprise, nom_entreprise, email_contact, tel_contact, secteur_activite, adresse, site_web, description, id_utilisateur);
    }

    @Override
    public String toString() {
        return "Entreprise{" +
                "id_entreprise=" + id_entreprise +
                ", nom_entreprise='" + nom_entreprise + '\'' +
                ", email_contact='" + email_contact + '\'' +
                ", tel_contact='" + tel_contact + '\'' +
                ", secteur_activite='" + secteur_activite + '\'' +
                ", adresse='" + adresse + '\'' +
                ", site_web='" + site_web + '\'' +
                ", description='" + description + '\'' +
                ", id_utilisateur=" + id_utilisateur +
                '}';
    }
}
