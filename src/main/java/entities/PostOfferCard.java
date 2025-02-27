package entities;

import java.time.LocalDateTime;

public class PostOfferCard {

    private int id_offre;
    private String title;
    private String description;
    private LocalDateTime date_pub;
    private int id_entreprise;
    private String entreprise_name;
    private String email_contact;

    public PostOfferCard() {
    }

    public int getIdOffre() {
        return id_offre;
    }

    public void setIdOffre(int id_offre) {
        this.id_offre = id_offre;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getDatePub() {
        return date_pub;
    }

    public void setDatePub(LocalDateTime date_pub) {
        this.date_pub = date_pub;
    }

    public int getIdEntreprise() {
        return id_entreprise;
    }

    public void setIdEntreprise(int id_entreprise) {
        this.id_entreprise = id_entreprise;
    }

    public String getEntrepriseName() {
        return entreprise_name;
    }

    public void setEntrepriseName(String entreprise_name) {
        this.entreprise_name = entreprise_name;
    }

    public String getEmailContact() {
        return email_contact;
    }

    public void setEmailContact(String email_contact) {
        this.email_contact = email_contact;
    }
}
