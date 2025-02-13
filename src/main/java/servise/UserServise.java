package servise;

import entity.User;
import utils.DataSource;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


public class UserServise implements CrudInterface<User> {
    private Connection cnx ;
    public UserServise() {
        this.cnx = DataSource.getInstance().getConnection();
    }



    //CRUD

    @Override
    public void insert(User user) {
        user.setId(UUID.randomUUID().toString());
        try {

            String req = "INSERT INTO users (id ,name, surname, email, password, age, phone_number, profile_photo, cv, bio) VALUES (?,?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement stm = cnx.prepareStatement(req);

            // Remplissage des paramètres
            stm.setString(1, user.getId());
            stm.setString(2, user.getName());
            stm.setString(3, user.getSurname());
            stm.setString(4, user.getEmail());
            stm.setString(5, user.getPassword());
            stm.setInt(6, user.getAge());
            stm.setString(7, user.getPhoneNumber());

            if (user.getProfilePhoto() != null) {
                stm.setBytes(8, user.getProfilePhoto());
            } else {
                stm.setNull(8, Types.BLOB);
            }

            if (user.getCv() != null) {
                stm.setBytes(9, user.getCv());
            } else {
                stm.setNull(9, Types.BLOB);
            }

            stm.setString(10, user.getBio());

            // Exécution de la requête
            stm.executeUpdate();

            System.out.println(user.getId());


        } catch (SQLException e) {
            System.out.println("Erreur lors de l'ajout de l'utilisateur : " + e.getMessage());
        }
    }
    @Override
    public void update(User user) {
        try {
            String req = "UPDATE users SET surname=?, name=?, email=?, age=?, phone_number=?, profile_photo=?, cv=?, bio=? WHERE id=?";
            PreparedStatement stm = this.cnx.prepareStatement(req);

            //filling the statement
            stm.setString(1, user.getSurname());
            stm.setString(2, user.getName());
            stm.setString(3, user.getEmail());
            stm.setInt(4, user.getAge());
            stm.setString(5, user.getPhoneNumber());
            if (user.getProfilePhoto() != null) {
                stm.setBytes(6, user.getProfilePhoto());
            } else {
                stm.setNull(6, Types.BLOB);
            }

            if (user.getCv() != null) {
                stm.setBytes(7, user.getCv());
            } else {
                stm.setNull(7, Types.BLOB);
            }
            stm.setString(8, user.getBio());
            stm.setString(9, user.getId());

            stm.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }

    }


    //cascade
    @Override
    public void delete(User user) {
        String req = "DELETE FROM users WHERE id = ?";
        String req2 = "DELETE FROM follow Where id_user = ?";

        try {
            PreparedStatement stm = cnx.prepareStatement(req);
            stm.setString(1, user.getId());

            // Execute the query
            int rowsAffected = stm.executeUpdate();

            if (rowsAffected < 0) {
                System.out.println("user with ID " + user.getId() + " not found.");
            }
            System.out.println("user with ID " + user.getId() + " has been deleted.");
            try{
                stm = cnx.prepareStatement(req2);
                stm.setString(1, user.getId());
                int rowsAffected2 = stm.executeUpdate();

                if (rowsAffected2 < 0) {
                    System.out.println("no follows to be deleted");
                }
                System.out.println(rowsAffected2 + "follows has been deleted.");
            }
            catch (SQLException e) {
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<User> findAll() {
        List<User> users = new ArrayList<>() ;
        String req = "SELECT * FROM users";

        try {
            PreparedStatement stm = cnx.prepareStatement(req);
            ResultSet rs = stm.executeQuery();

            while (rs.next()) {
                User user = new User();
                user.setId(rs.getString("id"));
                user.setName(rs.getString("name"));
                user.setSurname(rs.getString("surname"));
                user.setEmail(rs.getString("email"));
                user.setAge(rs.getInt("age"));
                user.setPassword(rs.getString("password"));
                user.setVerified(rs.getBoolean("verified"));
                user.setDisabled(rs.getBoolean("disabled"));

                if (rs.getTimestamp("time_disabled")!=null) {
                    user.setTimeDisabled(rs.getTimestamp("time_disabled").toLocalDateTime());
                }
                user.setPhoneNumber(rs.getString("phone_number"));
                user.setProfilePhoto(rs.getBytes("profile_photo"));
                user.setCv(rs.getBytes("cv"));
                user.setBio(rs.getString("bio"));
                user.setFollowing(readFollowing(user.getId()));

                users.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return !users.isEmpty() ? users : null;
    }

    @Override
    public User findById(String id) {
        User user = null;

        String req = "SELECT * FROM users WHERE id = ?";
        try  {
            PreparedStatement stm = cnx.prepareStatement(req);
            stm.setString(1, id);
            try (ResultSet rs = stm.executeQuery()) {
                if (rs.next()) {
                    user = new User();
                    user.setId(rs.getString("id"));
                    user.setName(rs.getString("name"));
                    user.setSurname(rs.getString("surname"));
                    user.setEmail(rs.getString("email"));
                    user.setAge(rs.getInt("age"));
                    user.setPassword(rs.getString("password"));
                    user.setVerified(rs.getBoolean("verified"));
                    user.setDisabled(rs.getBoolean("disabled"));
                    if (rs.getTimestamp("time_disabled")!=null) {
                        user.setTimeDisabled(rs.getTimestamp("time_disabled").toLocalDateTime());
                    }
                    user.setPhoneNumber(rs.getString("phone_number"));
                    user.setProfilePhoto(rs.getBytes("profile_photo"));
                    user.setCv(rs.getBytes("cv"));
                    user.setBio(rs.getString("bio"));
                    user.setFollowing(readFollowing(user.getId()));
                }
            }
        } catch (SQLException e) {
        e.printStackTrace();
    }
        return user; // Return null if no user found or return the User object
    }

    //lazy fetching //getting only ids and names
    public List<User> readFollowing(String id) {
        List<User> followedUsers = new ArrayList<>() ;
        String req = "SELECT id, name FROM users as followers join follow on follow.id_entreprise = followers.id where follow.id_user = ?";
        try {
            PreparedStatement stm = cnx.prepareStatement(req);
            stm.setString(1, id);
            ResultSet rs = stm.executeQuery();
            while (rs.next()){
                User followed = new User();
                followed.setId(rs.getString("id"));
                followed.setName(rs.getString("name"));
                followedUsers.add(followed);
            }
        }catch(SQLException e){
            e.printStackTrace();
        }
        return !followedUsers.isEmpty()? followedUsers : null ;
    }

    public boolean follow(User follower , User ent){
        String req = "INSERT INTO follow values(?,?)";
        try {
            PreparedStatement stm = cnx.prepareStatement(req);
            stm.setString(1, follower.getId());
            stm.setString(2, ent.getId());
            stm.executeUpdate(req);
            readFollowing(follower.getId()); //for updating
            return true;
        }catch(SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean unfollow(User follower , User ent){
        String req = "DELETE FROM follow WHERE id_user = ? AND id_entreprise = ?";
        try {
            PreparedStatement stm = cnx.prepareStatement(req);
            stm.setString(1, follower.getId());
            stm.setString(2, ent.getId());
            stm.executeUpdate(req);
            readFollowing(follower.getId()); //for updating
            return true;
        }catch(SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    //update user for saving //  ig nbaddel fl user w khaw
    public boolean verifyUser(User user){
        String req = "UPDATE users SET verified=true WHERE id=?";
        try {
            PreparedStatement stm = cnx.prepareStatement(req);
            stm.setString(1, user.getId());
            stm.executeUpdate(); //for updating
            user.setVerified(true);
            return true;
        }catch(SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    //update for saving
    public boolean disableUser(User user, LocalDateTime reactivation){
        String req = "UPDATE users SET disabled=true ,time_disabled=? WHERE id=?";
        try {
            PreparedStatement stm = cnx.prepareStatement(req);
            stm.setTimestamp(1, Timestamp.valueOf(reactivation));
            stm.setString(2, user.getId());
            stm.executeUpdate(); //for updating
            user.setDisabled(true);
            user.setTimeDisabled(reactivation);
        }catch(SQLException e) {
            e.printStackTrace();
        }
        return user.isDisabled();
    }


}
