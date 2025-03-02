package entities;

import java.util.Arrays;

public class Candidature {
    private int idCandidature;
    private String userId;  // ✅ Add userId as a String
    private int idCv;
    private byte[] lienCv;

    public Candidature() {}

    public Candidature(String userId, int idCv, byte[] lienCv) {  // ✅ Include userId
        this.userId = userId;
        this.idCv = idCv;
        this.lienCv = lienCv;
    }

    public Candidature(int idCandidature, String userId, int idCv, byte[] lienCv) {  // ✅ Include userId
        this.idCandidature = idCandidature;
        this.userId = userId;
        this.idCv = idCv;
        this.lienCv = lienCv;
    }

    public int getIdCandidature() {
        return idCandidature;
    }

    public void setIdCandidature(int idCandidature) {
        this.idCandidature = idCandidature;
    }

    public String getUserId() {  // ✅ Ensure userId is a String
        return userId;
    }

    public void setUserId(String userId) {  // ✅ Ensure userId is a String
        this.userId = userId;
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
                ", userId='" + userId + '\'' +  // ✅ Include userId in toString()
                ", idCv=" + idCv +
                ", lienCv=" + Arrays.toString(lienCv) +
                '}';
    }
}
