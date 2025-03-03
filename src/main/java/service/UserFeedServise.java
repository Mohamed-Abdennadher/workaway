package service;

import entities.Offre;
import entities.PostOfferCard;
import entities.User;
import entities.UserSession;
import enums.Type_contrat;
import utils.DataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class UserFeedServise {
    Connection cnx = DataSource.getInstance().getConnection();
    User user  = UserSession.getInstance().getUser();

    private static UserFeedServise instance;

    public static UserFeedServise getInstance() {
        if (instance == null) {
            instance=new UserFeedServise();
        }
        return instance;
    }


    public List<PostOfferCard> fetchFeedByUser(User user) {
        List<PostOfferCard> feedOffres = new ArrayList<>();
        String req = "SELECT o.id_offre, o.titre_offre,o.description, o.date_pub,e.id_entreprise ,e.nom_entreprise,e.email_contact" +
                " FROM offre o" +
                " JOIN entreprises e ON o.id_entreprise = e.id_entreprise" +
                " WHERE e.id_entreprise in (" +
                " SELECT id_entreprise" +
                " FROM follow" +
                " WHERE id_user=?"+
                ")" +
                " ORDER BY o.date_pub desc;";
        try  {
            PreparedStatement stm = cnx.prepareStatement(req);
            stm.setString(1,user.getId());
            try (ResultSet rs = stm.executeQuery()) {
                while (rs.next()) {
                    PostOfferCard offreCard = new PostOfferCard();
                    offreCard.setIdOffre(rs.getInt("id_offre"));
                    offreCard.setTitle(rs.getString("titre_offre"));
                    offreCard.setDescription(rs.getString("description"));
                    offreCard.setDatePub(rs.getTimestamp("date_pub").toLocalDateTime());
                    offreCard.setEmailContact(rs.getString("email_contact"));
                    offreCard.setIdEntreprise(rs.getInt("id_entreprise"));
                    offreCard.setEntrepriseName(rs.getString("nom_entreprise"));
                    feedOffres.add(offreCard);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
         return feedOffres; // Return null if no user found or return the User object
    }
}
