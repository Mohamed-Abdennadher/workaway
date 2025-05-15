package service;

import entities.User;
import entities.UserSession;
import enums.Language;
import utils.DataSource;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


//singleton
public class UserSessionManager implements CrudInterface<UserSession> {
    private Connection cnx;
    private final UserService userService = UserService.getInstance();
    private static UserSessionManager instance; // Singleton instance
    private User currentUser;  // Stocker l'utilisateur connecté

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
            String req = "INSERT INTO usersessions (last_login,remember_me,mac_address,expiration_time,user_id,lang) VALUES (?,?,?,?,?,?)";
            PreparedStatement stm = cnx.prepareStatement(req);

            // Remplissage des paramètres
            stm.setTimestamp(1,Timestamp.valueOf(LocalDateTime.now()));
            stm.setBoolean(2, session.isRemember_me());
            stm.setString(3, session.getMac_address());

            if (session.getExpiration_time() != null) {
                stm.setTimestamp(4, Timestamp.valueOf(session.getExpiration_time()));
            } else {
                stm.setNull(4, Types.TIMESTAMP);
            }
            stm.setString(5, session.getUser().getId());
            stm.setString(6, session.getLang().toString());

            // Exécution de la requête
            stm.executeUpdate();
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
        String req = "DELETE FROM usersessions WHERE mac_address=?";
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
    public UserSession findByUserId(String userId) {
        UserSession session= null;
        String req = "SELECT * FROM usersessions WHERE user_id=?";
        try  {
            PreparedStatement stm = cnx.prepareStatement(req);
            stm.setString(1, userId);
            try (ResultSet rs = stm.executeQuery()) {
                if (rs.next()) {
                    session = new UserSession();
                        session.setLast_login(rs.getTimestamp("last_login").toLocalDateTime());

                    session.setLang(Language.valueOf(rs.getString("lang")));
                    session.setActive(rs.getBoolean("active"));
                    session.setRemember_me(rs.getBoolean("remember_me"));
                    session.setMac_address(rs.getString("mac_address"));
                    if (rs.getTimestamp("expiration_time") != null) {
                        session.setExpiration_time(rs.getTimestamp("expiration_time").toLocalDateTime());
                    }
                    session.setUser(userService.findById(rs.getString("user_id")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return session; // Return null if no user found or return the User object
    }

    public UserSession findById(String mac) {
        UserSession session= null;
        String req = "SELECT * FROM usersessions WHERE mac_address=?";
        try  {
            PreparedStatement stm = cnx.prepareStatement(req);
            stm.setString(1, mac);
            try (ResultSet rs = stm.executeQuery()) {
                if (rs.next()) {
                    session = new UserSession();
                    session.setLast_login(rs.getTimestamp("last_login").toLocalDateTime());
                    session.setLang(Language.valueOf(rs.getString("lang")));
                    session.setActive(rs.getBoolean("active"));
                    session.setRemember_me(rs.getBoolean("remember_me"));
                    session.setMac_address(rs.getString("mac_address"));
                    if (rs.getTimestamp("expiration_time") != null) {
                        session.setExpiration_time(rs.getTimestamp("expiration_time").toLocalDateTime());
                    }
                    session.setUser(userService.findById(rs.getString("user_id")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return session; // Return null if no user found or return the User object
    }

    public List<UserSession> findAll() {
        List<UserSession> sessions = new ArrayList<>() ;
        String req = "SELECT * FROM usersessions";

        try {
            PreparedStatement stm = cnx.prepareStatement(req);
            ResultSet rs = stm.executeQuery();
            UserSession session = new UserSession();

            while (rs.next()) {
                session.setLast_login(rs.getTimestamp("last_login").toLocalDateTime());
                session.setLang(Language.valueOf(rs.getString("lang")));
                session.setActive(rs.getBoolean("active"));
                session.setRemember_me(rs.getBoolean("remember_me"));
                session.setMac_address(rs.getString("mac_address"));
                if (rs.getTimestamp("expiration_time") != null) {
                    session.setExpiration_time(rs.getTimestamp("expiration_time").toLocalDateTime());
                }
                session.setUser(userService.findById(rs.getString("user_id")));

                sessions.add(session);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return !sessions.isEmpty() ? sessions : null;
    }

    public boolean activateSession(UserSession session){
        String req = "UPDATE usersessions SET last_login=?, active=true WHERE mac_address=?";
        try {
            PreparedStatement stm = cnx.prepareStatement(req);
            stm.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            stm.setString(2, session.getMac_address());
            stm.executeUpdate(); //for updating
            session.setLast_login(LocalDateTime.now());
            session.setActive(true);
        }catch(SQLException e) {
            e.printStackTrace();
        }
        return session.isActive();
    }
    public boolean deativateSession(UserSession session){
        String req = "UPDATE usersessions SET active=false WHERE mac_address=?";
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

    public boolean changeMacAddress(UserSession session,String macAddress){
        String req = "UPDATE usersessions SET mac_address=? where user_id=?";
        try {
            PreparedStatement stm = cnx.prepareStatement(req);
            stm.setString(1, macAddress);
            stm.setString(2, session.getUser().getId());
            stm.executeUpdate(); //for updating
            session.setMac_address(macAddress);
        }catch(SQLException e) {
            e.printStackTrace();
        }
        return session.isActive();
    }




    // ✅ Set the current user
    public void setCurrentUser(User user) {
        this.currentUser = user;
        System.out.println("✅ Utilisateur connecté : " + (user != null ? user.getName() : "NULL"));
    }

    // ✅ Get the current user
    public User getCurrentUser() {
        if (currentUser == null) {
            System.out.println("❌ Aucun utilisateur trouvé en session !");
            loadCurrentUserFromSession();  // 🔄 Try to load the user from the database
        } else {
            System.out.println("✅ Utilisateur en session : " + currentUser.getId() + " | Email : " + currentUser.getEmail());
        }
        return currentUser;
    }

    // ✅ Load the current user from the database if Remember Me is enabled
    public void loadCurrentUserFromSession() {
        System.out.println("🔄 Chargement de l'utilisateur depuis la session active...");

        try {
            String sql = "SELECT * FROM usersessions WHERE active = true ORDER BY last_login DESC LIMIT 1";
            PreparedStatement stm = cnx.prepareStatement(sql);
            ResultSet rs = stm.executeQuery();

            if (rs.next()) {
                String userId = rs.getString("user_id");
                currentUser = userService.findById(userId); // Load the user

                if (currentUser != null) {
                    System.out.println("✅ Utilisateur actif chargé : " + currentUser.getName());
                } else {
                    System.out.println("❌ ERREUR : Utilisateur introuvable en base !");
                }
            } else {
                System.out.println("⚠ Aucun utilisateur actif trouvé.");
            }
        } catch (SQLException e) {
            System.out.println("❌ ERREUR lors du chargement de l'utilisateur en session : " + e.getMessage());
        }
    }



}











