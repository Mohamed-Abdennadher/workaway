package entities;

import java.time.LocalDateTime;
import java.util.Objects;


public class Entretien {
    private int idEntretien;
    private String userName;  // ✅ This field needs to be set correctly
    private String userId;
    private int offerId;
    private String offerTitle;
    private LocalDateTime dateEntretien;
    private String status;
    private String type;



    // ✅ Fix: Make sure userName is properly set
    public Entretien(String userName, int offerId, LocalDateTime dateEntretien, String type) {
        this.userName = userName;  // ✅ Correctly setting user name
        this.offerId = offerId;
        this.dateEntretien = dateEntretien;
        this.type = type;
        this.status = "Scheduled"; // Default value
    }



    // ✅ Fix: Constructor when userId is needed
    public Entretien(String userId, String userName, int offerId, LocalDateTime dateEntretien, String type) {
        this.userId = userId;
        this.userName = userName; // ✅ Ensure userName is stored correctly
        this.offerId = offerId;
        this.dateEntretien = dateEntretien;
        this.type = type;
        this.status = "Scheduled";
    }




    public int getIdEntretien() { return idEntretien; }
    public void setIdEntretien(int idEntretien) { this.idEntretien = idEntretien; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public int getOfferId() { return offerId; }
    public void setOfferId(int offerId) { this.offerId = offerId; }

    public String getOfferTitle() { return offerTitle; }
    public void setOfferTitle(String offerTitle) { this.offerTitle = offerTitle; }

    public LocalDateTime getDateEntretien() { return dateEntretien; }
    public void setDateEntretien(LocalDateTime dateEntretien) { this.dateEntretien = dateEntretien; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Entretien entretien = (Entretien) o;
        return idEntretien == entretien.idEntretien && offerId == entretien.offerId && Objects.equals(userName, entretien.userName) && Objects.equals(userId, entretien.userId) && Objects.equals(offerTitle, entretien.offerTitle) && Objects.equals(dateEntretien, entretien.dateEntretien) && Objects.equals(status, entretien.status) && Objects.equals(type, entretien.type);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idEntretien, userName, userId, offerId, offerTitle, dateEntretien, status, type);
    }

    @Override
    public String toString() {
        return "Entretien{" +
                "idEntretien=" + idEntretien +
                ", userName='" + userName + '\'' +
                ", userId='" + userId + '\'' +
                ", offerId=" + offerId +
                ", offerTitle='" + offerTitle + '\'' +
                ", dateEntretien=" + dateEntretien +
                ", status='" + status + '\'' +
                ", type='" + type + '\'' +
                '}';
    }
}
