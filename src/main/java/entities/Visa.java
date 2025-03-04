package entities;

import java.util.Date;

public class Visa {
    private int idDoc;
    private String typeDoc;
    private byte[] fichier;
    private Date dateUpload;
    private String lienPaiement;
    private String status;
    private String idUser; // ✅ Correction : UUID sous forme de String

    // Constructeurs
    public Visa() {}

    public Visa(String typeDoc, byte[] fichier, Date dateUpload, String lienPaiement, String status, String idUser) {
        this.typeDoc = typeDoc;
        this.fichier = fichier;
        this.dateUpload = dateUpload;
        this.lienPaiement = lienPaiement;
        this.status = status;
        this.idUser = idUser;
    }

    public Visa(int idDoc, String typeDoc, byte[] fichier, Date dateUpload, String lienPaiement, String status, String idUser) {
        this.idDoc = idDoc;
        this.typeDoc = typeDoc;
        this.fichier = fichier;
        this.dateUpload = dateUpload;
        this.lienPaiement = lienPaiement;
        this.status = status;
        this.idUser = idUser;
    }

    // Getters et Setters
    public int getIdDoc() { return idDoc; }
    public void setIdDoc(int idDoc) { this.idDoc = idDoc; }

    public String getTypeDoc() { return typeDoc; }
    public void setTypeDoc(String typeDoc) { this.typeDoc = typeDoc; }

    public byte[] getFichier() { return fichier; }
    public void setFichier(byte[] fichier) { this.fichier = fichier; }

    public Date getDateUpload() { return dateUpload; }
    public void setDateUpload(Date dateUpload) { this.dateUpload = dateUpload; }

    public String getLienPaiement() { return lienPaiement; }
    public void setLienPaiement(String lienPaiement) { this.lienPaiement = lienPaiement; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getIdUser() { return idUser; }
    public void setIdUser(String idUser) { this.idUser = idUser; }
}