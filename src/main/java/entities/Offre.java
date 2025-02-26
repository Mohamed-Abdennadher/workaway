package entities;

import enums.Type_contrat;

import java.time.LocalDateTime;
import java.util.Objects;

public class Offre {
    private int id_offre;
    private String titre_offre;
    private String description;
    private float salaire;
    private Type_contrat type_contrat;
    private String localisation;
    private LocalDateTime date_pub;
    private LocalDateTime date_exp;
    private int nbr_employes_requis;
    private int id_entreprise;  // Existing field

    private Entreprise entreprise;
    public int getId_offre() {
        return id_offre;
    }

    public void setId_offre(int id_offre) {
        this.id_offre = id_offre;
    }

    public String getTitre_offre() {
        return titre_offre;
    }

    public void setTitre_offre(String titre_offre) {
        this.titre_offre = titre_offre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public float getSalaire() {
        return salaire;
    }

    public void setSalaire(float salaire) {
        this.salaire = salaire;
    }

    public Type_contrat getType_contrat() {
        return type_contrat;
    }

    public void setType_contrat(Type_contrat type_contrat) {
        this.type_contrat = type_contrat;
    }

    public String getLocalisation() {
        return localisation;
    }

    public void setLocalisation(String localisation) {
        this.localisation = localisation;
    }

    public LocalDateTime getDate_pub() {
        return date_pub;
    }

    public void setDate_pub(LocalDateTime date_pub) {
        this.date_pub = date_pub;
    }

    public LocalDateTime getDate_exp() {
        return date_exp;
    }

    public void setDate_exp(LocalDateTime date_exp) {
        this.date_exp = date_exp;
    }

    public int getNbr_employes_requis() {
        return nbr_employes_requis;
    }

    public void setNbr_employes_requis(int nbr_employes_requis) {
        this.nbr_employes_requis = nbr_employes_requis;
    }

    public int getId_entreprise() {
        return id_entreprise;
    }

    public void setId_entreprise(int id_entreprise) {
        this.id_entreprise = id_entreprise;
    }

    public Entreprise getEntreprise() { return entreprise; }
    public void setEntreprise(Entreprise entreprise) { this.entreprise = entreprise; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Offre offre = (Offre) o;
        return id_offre == offre.id_offre && Float.compare(salaire, offre.salaire) == 0 && nbr_employes_requis == offre.nbr_employes_requis && id_entreprise == offre.id_entreprise && Objects.equals(titre_offre, offre.titre_offre) && Objects.equals(description, offre.description) && type_contrat == offre.type_contrat && Objects.equals(localisation, offre.localisation) && Objects.equals(date_pub, offre.date_pub) && Objects.equals(date_exp, offre.date_exp);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id_offre, titre_offre, description, salaire, type_contrat, localisation, date_pub, date_exp, nbr_employes_requis, id_entreprise);
    }

    @Override
    public String toString() {
        return "Offre{" +
                "id_offre=" + id_offre +
                ", titre_offre='" + titre_offre + '\'' +
                ", description='" + description + '\'' +
                ", salaire=" + salaire +
                ", type_contrat=" + type_contrat +
                ", localisation='" + localisation + '\'' +
                ", date_pub=" + date_pub +
                ", date_exp=" + date_exp +
                ", nbr_employes_requis=" + nbr_employes_requis +
                ", id_entreprise=" + id_entreprise +
                '}';
    }
}
