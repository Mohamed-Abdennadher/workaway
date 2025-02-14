package service;

import entity.UserSession;
import enums.Language;
import utils.DataSource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


//singleton
public class UserSessionManager implements CrudInterface<UserSession> {
    private Connection cnx;
    private final UserServise userServise = UserServise.getInstance();
    private static UserSessionManager instance; // Singleton instance

    public UserSessionManager() {
        this.cnx = DataSource.getInstance().getConnection();
    }

    public static UserSessionManager getInstance() {
        if (instance == null) {
            instance = new UserSessionManager();
        }
        return instance;
    }

    @Override
    public boolean insert(UserSession session) {
        try {
            //session number is auto increment + primary key (user_id,session_num)
            String req = "INSERT INTO UserSessions (remember_me,mac_address,expiration_time,user_id) VALUES (?,?,?,?)";
            PreparedStatement stm = cnx.prepareStatement(req,Statement.RETURN_GENERATED_KEYS);

            // Remplissage des paramètres
            stm.setBoolean(1, session.isRemember_me());
            stm.setString(2, session.getMac_address());
            stm.setTimestamp(3, Timestamp.valueOf(session.getExpiration_time()));
            stm.setString(4, session.getUser().getId());

            // Exécution de la requête
            stm.executeUpdate();
            ResultSet rs = stm.getGeneratedKeys();
            if (rs.next()) {
                int SessionNumber = rs.getInt(1);
            }
            return true;
        } catch (SQLException e) {
            System.out.println("Erreur lors de l'ajout de la session : " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(UserSession session) {
        //nothing to update by bulk
        return false;
    }

    @Override
    public boolean delete(UserSession session) {
        String req = "DELETE FROM Usersessions WHERE mac_address=?";
        try {
            PreparedStatement stm = cnx.prepareStatement(req);
            stm.setString(1,session.getMac_address());

            // Execute the query
            int rowsAffected = stm.executeUpdate();
            if (rowsAffected < 0) {
                System.out.println("session with mac" + session.getMac_address() + " not found.");
            }
            System.out.println("session with mac" + session.getMac_address() + " has been deleted.");
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public UserSession findById(String mac) {
        UserSession session= null;
        String req = "SELECT * FROM Usersessions WHERE mac_address?";
        try  {
            PreparedStatement stm = cnx.prepareStatement(req);
            stm.setString(1, mac);
            try (ResultSet rs = stm.executeQuery()) {
                if (rs.next()) {
                    session = new UserSession();
                    session.setLast_login(rs.getTimestamp("last_login").toLocalDateTime());
                    session.setLang(Language.valueOf(rs.getString("language")));
                    session.setActive(rs.getBoolean("active"));
                    session.setRemember_me(rs.getBoolean("remember_me"));
                    session.setMac_address(rs.getString("mac_address"));
                    session.setExpiration_time(rs.getTimestamp("exppiration_time").toLocalDateTime());
                    session.setUser(userServise.findById(rs.getString("user_id")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return session; // Return null if no user found or return the User object
    }

    public List<UserSession> findAll() {
        List<UserSession> sessions = new ArrayList<>() ;
        String req = "SELECT * FROM Usersessions";

        try {
            PreparedStatement stm = cnx.prepareStatement(req);
            ResultSet rs = stm.executeQuery();
            UserSession session = new UserSession();

            while (rs.next()) {
                session.setLast_login(rs.getTimestamp("last_login").toLocalDateTime());
                session.setLang(Language.valueOf(rs.getString("language")));
                session.setActive(rs.getBoolean("active"));
                session.setRemember_me(rs.getBoolean("remember_me"));
                session.setMac_address(rs.getString("mac_address"));
                session.setExpiration_time(rs.getTimestamp("exppiration_time").toLocalDateTime());
                session.setUser(userServise.findById(rs.getString("user_id")));

                sessions.add(session);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return !sessions.isEmpty() ? sessions : null;
    }

    public boolean activateSession(UserSession session){
        String req = "UPDATE Usersessions SET active=true WHERE mac_address=?";
        try {
            PreparedStatement stm = cnx.prepareStatement(req);
            stm.setString(1, session.getMac_address());
            stm.executeUpdate(); //for updating
            session.setActive(true);
        }catch(SQLException e) {
            e.printStackTrace();
        }
        return session.isActive();
    }
    public boolean deativateSession(UserSession session){
        String req = "UPDATE Usersessions SET active=true WHERE mac_address=?";
        try {
            PreparedStatement stm = cnx.prepareStatement(req);
            stm.setString(1, session.getMac_address());
            stm.executeUpdate(); //for updating
            session.setActive(true);
        }catch(SQLException e) {
            e.printStackTrace();
        }
        return session.isActive();
    }





}











