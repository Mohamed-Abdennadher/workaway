package entities;

import java.time.LocalDateTime;
import java.util.Objects;

public class Formation {

    private int idFormation;

    private String nomFormation;

    private String description;

    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;

    private int maxParticipants;
    private int currentParticipants;
    //private Admin admin;


    public int getIdFormation() {
        return idFormation;
    }

    public void setIdFormation(int idFormation) {
        this.idFormation = idFormation;
    }

    public String getNomFormation() {
        return nomFormation;
    }

    public void setNomFormation(String nomFormation) {
        this.nomFormation = nomFormation;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDateTime dateDebut) {
        this.dateDebut = dateDebut;
    }

    public int getMaxParticipants() {
        return maxParticipants;
    }

    public void setMaxParticipants(int maxParticipants) {
        this.maxParticipants = maxParticipants;
    }

    public LocalDateTime getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDateTime dateFin) {
        this.dateFin = dateFin;
    }

    public int getCurrentParticipants() {
        return currentParticipants;
    }

    public void setCurrentParticipants(int currentParticipants) {
        this.currentParticipants = currentParticipants;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Formation formation = (Formation) o;
        return idFormation == formation.idFormation && maxParticipants == formation.maxParticipants && currentParticipants == formation.currentParticipants && Objects.equals(nomFormation, formation.nomFormation) && Objects.equals(description, formation.description) && Objects.equals(dateDebut, formation.dateDebut) && Objects.equals(dateFin, formation.dateFin);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idFormation, nomFormation, description, dateDebut, dateFin, maxParticipants, currentParticipants);
    }

    @Override
    public String toString() {
        return "Formation{" +
                "idFormation=" + idFormation +
                ", nomFormation='" + nomFormation + '\'' +
                ", description='" + description + '\'' +
                ", dateDebut=" + dateDebut +
                ", dateFin=" + dateFin +
                ", maxParticipants=" + maxParticipants +
                ", currentParticipants=" + currentParticipants +
                '}';
    }
}