package servise;

import entity.User;
import utils.DataSource;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class UserServise implements CrudInterface<User> {
    private Connection cnx ;
    public UserServise() {
        this.cnx = DataSource.getInstance().getConnection();
    }



    //CRUD

    @Override
    public void insert(User user) {
        try {
            String req = "INSERT INTO users (name, surname, email, age, password, phone_number, profile_photo, cv, bio) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement stm = this.cnx.prepareStatement(req, Statement.RETURN_GENERATED_KEYS);

            //filling the statement
            stm.setString(1, user.getName());
            stm.setString(2, user.getSurname());
            stm.setString(3, user.getEmail());
            stm.setInt(4, user.getAge());
            stm.setString(5, user.getPassword());
            stm.setLong(6, user.getPhoneNumber());
            stm.setBytes(7, user.getProfilePhoto() != null ? user.getProfilePhoto() : null );
            stm.setBytes(8, user.getCv() != null? user.getCv() : null);
            stm.setString(9, user.getBio());
            stm.executeUpdate(req);

            ResultSet rs = stm.getGeneratedKeys();
            if (rs.next()) {
                String generatedId = rs.getString(1);
                System.out.println("Generated User ID: " + generatedId);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    @Override
    public void update(User user) {
        try {
            String req = "UPDATE users SET name = ?, surname = ?, email = ?, age = ?, password = ?, verified = ?, disabled = ?, time_disabled = ?, phone_number = ?, profile_photo = ?, cv = ?, bio = ? WHERE id = ?";
            PreparedStatement stm = this.cnx.prepareStatement(req);

            //filling the statement
            stm.setString(1, user.getName());
            stm.setString(2, user.getSurname());
            stm.setString(3, user.getEmail());
            stm.setInt(4, user.getAge());
            stm.setString(5, user.getPassword());
            stm.setBoolean(6, user.isVerified());
            stm.setBoolean(7, user.isDisabled());
            stm.setTimestamp(8, user.getTimeDisabled() != null ? Timestamp.valueOf(user.getTimeDisabled()) : null);
            stm.setLong(9, user.getPhoneNumber());
            stm.setBytes(10, user.getProfilePhoto() != null ? user.getProfilePhoto() : null );
            stm.setBytes(11, user.getCv() != null? user.getCv() : null);
            stm.setString(12, user.getBio());
            stm.setString(13, user.getId());

            stm.executeUpdate(req);

        } catch (SQLException e) {
            e.printStackTrace();
        }

    }

    @Override
    public void delete(User user) {
        String req = "DELETE FROM users WHERE id = ?";

        try {
            PreparedStatement stm = cnx.prepareStatement(req);
            stm.setString(1, user.getId());

            // Execute the query
            int rowsAffected = stm.executeUpdate();

            if (rowsAffected < 0) {
                System.out.println("Event with ID " + user.getId() + " not found.");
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
                user.setTimeDisabled(rs.getTimestamp("time_disabled").toLocalDateTime());
                user.setPhoneNumber(rs.getInt("phone_number"));
                user.setProfilePhoto(rs.getBytes("profile_photo"));
                user.setCv(rs.getBytes("cv"));
                user.setBio(rs.getString("bio"));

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
                    user.setTimeDisabled(rs.getTimestamp("time_disabled").toLocalDateTime());
                    user.setPhoneNumber(rs.getInt("phone_number"));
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
        String req = "INSERT INTO follow values (?,?)";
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


    //update user for saving
    public boolean verifyUser(User user){
        if (user.isVerified()){
            System.out.println("user already verified");
        }
        else{
            user.setVerified(true);
        }
        return user.isVerified();
    }

    //update for saving
    public boolean disableUser(User user, LocalDateTime reactivation){
        user.setDisabled(true);
        user.setTimeDisabled(reactivation);
        return user.isDisabled();
    }





}
