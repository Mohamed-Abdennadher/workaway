package entity;

import java.util.Date;

public class Visa {
    private int idDoc;
    private String typeDoc;
    private byte[] fichier;
    private Date dateUpload;
    private String lienPaiement;
    private String status;

    // Constructors, Getters, Setters, and toString
    public Visa() {}

    public Visa(String typeDoc, byte[] fichier, Date dateUpload, String lienPaiement, String status) {
        this.typeDoc = typeDoc;
        this.fichier = fichier;
        this.dateUpload = dateUpload;
        this.lienPaiement = lienPaiement;
        this.status = status;
    }

    public Visa(int idDoc, String typeDoc, byte[] fichier, Date dateUpload, String lienPaiement, String status) {
        this.idDoc = idDoc;
        this.typeDoc = typeDoc;
        this.fichier = fichier;
        this.dateUpload = dateUpload;
        this.lienPaiement = lienPaiement;
        this.status = status;
    }

    public int getIdDoc() {
        return idDoc;
    }

    public void setIdDoc(int idDoc) {
        this.idDoc = idDoc;
    }

    public String getTypeDoc() {
        return typeDoc;
    }

    public void setTypeDoc(String typeDoc) {
        this.typeDoc = typeDoc;
    }

    public byte[] getFichier() {
        return fichier;
    }

    public void setFichier(byte[] fichier) {
        this.fichier = fichier;
    }

    public Date getDateUpload() {
        return dateUpload;
    }

    public void setDateUpload(Date dateUpload) {
        this.dateUpload = dateUpload;
    }

    public String getLienPaiement() {
        return lienPaiement;
    }

    public void setLienPaiement(String lienPaiement) {
        this.lienPaiement = lienPaiement;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Visa{" +
                "idDoc=" + idDoc +
                ", typeDoc='" + typeDoc + '\'' +
                ", dateUpload=" + dateUpload +
                ", lienPaiement='" + lienPaiement + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}