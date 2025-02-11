package entity;

public class Candidature {
    private int idCandidature;
    private int idCv;
    private String lienCv;

    // Constructors, Getters, Setters, and toString
    public Candidature() {}

    public Candidature(int idCv, String lienCv) {
        this.idCv = idCv;
        this.lienCv = lienCv;
    }

    public Candidature(int idCandidature, int idCv, String lienCv) {
        this.idCandidature = idCandidature;
        this.idCv = idCv;
        this.lienCv = lienCv;
    }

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

    public String getLienCv() {
        return lienCv;
    }

    public void setLienCv(String lienCv) {
        this.lienCv = lienCv;
    }

    @Override
    public String toString() {
        return "Candidature{" +
                "idCandidature=" + idCandidature +
                ", idCv=" + idCv +
                ", lienCv='" + lienCv + '\'' +
                '}';
    }
}