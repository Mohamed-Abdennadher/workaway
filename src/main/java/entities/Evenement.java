package entities;
import enums.TypeEvenement;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class Evenement {

    private int idEvent;

    private String nomEvent;

    private String description;

    private TypeEvenement type;

    private List<Skill> skillsRequired;

    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;

    private int maxParticipants;
    private int currentParticipants;
    private String idUser;


    public Evenement(){}



    public Evenement(int idEvent, String nomEvent, TypeEvenement type, String description, LocalDateTime dateDebut, LocalDateTime dateFin) {
        this.idEvent = idEvent;
        this.nomEvent = nomEvent;
        this.type = type;
        this.description = description;
        this.skillsRequired = skillsRequired;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.maxParticipants = maxParticipants;
        this.currentParticipants = currentParticipants;
        this.idUser = idUser; // 🔥 Assign creator ID


    }

    public Evenement(int idEvent, String nomEvent, TypeEvenement type, String description, LocalDateTime dateDebut, LocalDateTime dateFin, String idUser) {
        this.idEvent = idEvent;
        this.nomEvent = nomEvent;
        this.type = type;
        this.description = description;
        this.skillsRequired = skillsRequired;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.idUser = idUser;

    }

    public String getIdUser() {
        return idUser;
    }

    public void setIdUser(String idUser) {
        this.idUser = idUser;
    }


    public int getIdEvent() {
        return idEvent;
    }

    public void setIdEvent(int idEvent) {
        this.idEvent = idEvent;
    }

    public String getNomEvent() {
        return nomEvent;
    }

    public void setNomEvent(String nomEvent) {
        this.nomEvent = nomEvent;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TypeEvenement getType() {
        return type;
    }

    public void setType(TypeEvenement type) {
        this.type = type;
    }

    public List<Skill> getSkillsRequired() {
        return skillsRequired;
    }

    public void setSkillsRequired(List<Skill> skillsRequired) {
        this.skillsRequired = skillsRequired;
    }

    public LocalDateTime getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDateTime dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDateTime getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDateTime dateFin) {
        this.dateFin = dateFin;
    }

    public int getMaxParticipants() {
        return maxParticipants;
    }

    public void setMaxParticipants(int maxParticipants) {
        this.maxParticipants = maxParticipants;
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
        Evenement evenement = (Evenement) o;
        return idEvent == evenement.idEvent && maxParticipants == evenement.maxParticipants && currentParticipants == evenement.currentParticipants && Objects.equals(nomEvent, evenement.nomEvent) && Objects.equals(description, evenement.description) && type == evenement.type && Objects.equals(skillsRequired, evenement.skillsRequired) && Objects.equals(dateDebut, evenement.dateDebut) && Objects.equals(dateFin, evenement.dateFin);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idEvent, nomEvent, description, type, skillsRequired, dateDebut, dateFin, maxParticipants, currentParticipants);
    }

    @Override
    public String toString() {
        return "Evenement{" +
                "idEvent=" + idEvent +
                ", nomEvent='" + nomEvent + '\'' +
                ", description='" + description + '\'' +
                ", type=" + type +
                ", skillsRequired='" + skillsRequired + '\'' +
                ", dateDebut=" + dateDebut +
                ", dateFin=" + dateFin +
                ", maxParticipants=" + maxParticipants +
                ", currentParticipants=" + currentParticipants +
                '}';
    }
// Constructeurs, getters et setters
}
