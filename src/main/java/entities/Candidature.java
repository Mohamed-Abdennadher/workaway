package entities;

import java.util.Arrays;

public class Candidature {
    private int idCandidature;
    private int idCv;
    private byte[] lienCv;  // Utilisation de byte[] pour stocker le fichier

    // Constructors
    public Candidature() {}

    public Candidature(int idCv, byte[] lienCv) {
        this.idCv = idCv;
        this.lienCv = lienCv;
    }

    public Candidature(int idCandidature, int idCv, byte[] lienCv) {
        this.idCandidature = idCandidature;
        this.idCv = idCv;
        this.lienCv = lienCv;
    }

    // Getters and Setters
    public int getIdCandidature() {
        return idCandidature;
    }

    public void setIdCandidature(int idCandidature) {
        this.idCandidature = idCandidature;
    }

    public int getIdCv() {
        return idCv;
    }

    public void setIdCv(int idCv) {
        this.idCv = idCv;
    }

    public byte[] getLienCv() {
        return lienCv;
    }

    public void setLienCv(byte[] lienCv) {
        this.lienCv = lienCv;
    }

    @Override
    public String toString() {
        return "Candidature{" +
                "idCandidature=" + idCandidature +
                ", idCv=" + idCv +
                ", lienCv=" + Arrays.toString(lienCv) +
                '}';
    }
}
