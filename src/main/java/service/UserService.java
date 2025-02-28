package service;

import entities.Entreprise;
import entities.Skill;
import entities.User;
import enums.Role;
import utils.DataSource;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;


//Singleton
public class UserService implements CrudInterface<User> {
    private Connection cnx ;
    private static UserService instance; // Singleton instance
    public UserService() {
        this.cnx = DataSource.getInstance().getConnection();
    }
    public static UserService getInstance() {
        if (instance == null) {
            instance = new UserService();
        }
        return instance;
    }



    //CRUD

    @Override
    public boolean insert(User user) throws RuntimeException {
        if(findByEmail(user.getEmail())!= null) throw new RuntimeException("email already in use");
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
            return true;


        } catch (SQLException e) {
            System.out.println("Erreur lors de l'ajout de l'utilisateur : " + e.getMessage());
            return false;
        }
    }
    @Override
    public boolean update(User user) {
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
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false ;
        }

    }

    @Override
    public boolean delete(User user) {
        String req = "DELETE FROM users WHERE id = ?"; //followers are delete by cascade
        try {
            PreparedStatement stm = cnx.prepareStatement(req);
            stm.setString(1, user.getId());

            // Execute the query
            int rowsAffected = stm.executeUpdate();
            if (rowsAffected < 0) {
                System.out.println("user with ID " + user.getId() + " not found.");
            }
            System.out.println("user with ID " + user.getId() + " has been deleted.");
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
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
                user.setRoles(getRolesByUserId(user.getId()));

                users.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return !users.isEmpty() ? users : null;
    }
    public User findByEmail(String email) {
        User user = null;

        String req = "SELECT * FROM users WHERE email=?";
        try  {
            PreparedStatement stm = cnx.prepareStatement(req);
            stm.setString(1, email);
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
                    user.setRoles(getRolesByUserId(user.getId()));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return user; // Return null if no user found or return the User object
    }

    @Override
    public User findById(String id) {
        User user = null;

        String req = "SELECT * FROM users WHERE id=?";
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
                    user.setRoles(getRolesByUserId(user.getId()));

                    if(user.getRoles().contains(Role.USER)){
                        user.setFollowing(readFollowing(user.getId()));
                        user.setSkills(getUserSkills(user.getId()));
                    }
                    if(user.getRoles().contains(Role.REPRESENTATIVE)){
                        user.setRepresenting(readReprisenting(user.getId()));
                    }

                }
            }
        } catch (SQLException e) {
        e.printStackTrace();
    }
        return user; // Return null if no user found or return the User object
    }

    //lazy fetching //getting only ids and names
    public List<Entreprise> readFollowing(String id) {
        List<Entreprise> followedEntreprises = new ArrayList<>() ;
        String req = "SELECT * FROM entreprises as following join follow on follow.id_entreprise = following.id_entreprise where follow.id_user=?";        try {
            PreparedStatement stm = cnx.prepareStatement(req);
            stm.setString(1, id);
            ResultSet rs = stm.executeQuery();
            while (rs.next()){
                Entreprise entreprise = new Entreprise();
                entreprise.setId_entreprise(rs.getInt("id_entreprise"));
                entreprise.setNom_entreprise(rs.getString("nom_entreprise"));
                entreprise.setEmail_contact(rs.getString("email_contact"));
                entreprise.setTel_contact(rs.getString("tel_contact"));
                entreprise.setSecteur_activite(rs.getString("secteur_activite"));
                entreprise.setAdresse(rs.getString("adresse"));
                entreprise.setSite_web(rs.getString("site_web"));
                entreprise.setDescription(rs.getString("description"));
                followedEntreprises.add(entreprise);
            }
        }catch(SQLException e){
            e.printStackTrace();
        }
        return !followedEntreprises.isEmpty()? followedEntreprises : null ;
    }

    public List<Entreprise> readReprisenting(String id) {
        List<Entreprise> representedEntreprises = new ArrayList<>() ;
        String req = "SELECT representing.id_entreprise, representing.nom_entreprise, representing.email_contact, representing.tel_contact, representing.secteur_activite, representing.adresse, representing.site_web, representing.description FROM entreprises as representing join represents on represents.id_entreprise = representing.id_entreprise where represents.id_user=?";
        ;
        try {
            PreparedStatement stm = cnx.prepareStatement(req);
            stm.setString(1, id);
            ResultSet rs = stm.executeQuery();
            while (rs.next()){
                Entreprise entreprise= new Entreprise();
                entreprise.setId_entreprise(rs.getInt("id_entreprise"));
                entreprise.setNom_entreprise(rs.getString("nom_entreprise"));
                entreprise.setEmail_contact(rs.getString("email_contact"));
                entreprise.setTel_contact(rs.getString("tel_contact"));
                entreprise.setSecteur_activite(rs.getString("secteur_activite"));
                entreprise.setAdresse(rs.getString("adresse"));
                entreprise.setSite_web(rs.getString("site_web"));
                entreprise.setDescription(rs.getString("description"));
                representedEntreprises.add(entreprise);
            }
        }catch(SQLException e){
            e.printStackTrace();
        }
        return !representedEntreprises.isEmpty()? representedEntreprises : null ;
    }


    public boolean follow(User follower , Entreprise ent){
        String req = "INSERT INTO follow values(?,?)";
        try {
            PreparedStatement stm = cnx.prepareStatement(req);
            stm.setString(1, follower.getId());
            stm.setInt(2, ent.getId_entreprise());
            stm.executeUpdate();
            follower.getFollowing().add(ent);
            return true;
        }catch(SQLException e) {
            e.printStackTrace();
            return false;
        }
    }





    public boolean unfollow(User follower , Entreprise ent){
        String req = "DELETE FROM follow WHERE id_user=? AND id_entreprise=?";
        try {
            PreparedStatement stm = cnx.prepareStatement(req);
            stm.setString(1, follower.getId());
            stm.setInt(2, ent.getId_entreprise());
            stm.executeUpdate();
            follower.getFollowing().remove(ent);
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
            System.out.println("disabled from userService");
        }catch(SQLException e) {
            e.printStackTrace();
        }
        return user.isDisabled();
    }

    public boolean enableUser(User user){
        String req = "UPDATE users SET disabled=false ,time_disabled=? WHERE id=?";
        try {
            PreparedStatement stm = cnx.prepareStatement(req);
            stm.setNull(1,java.sql.Types.NULL);
            stm.setString(2, user.getId());
            stm.executeUpdate(); //for updating
            user.setDisabled(false);
            user.setTimeDisabled(null);
        }catch(SQLException e) {
            e.printStackTrace();
        }
        return user.isDisabled();
    }


    public Set<Role> getRolesByUserId(String userId) throws SQLException {
        Set<Role> roles = new HashSet<>();
        String sql = "SELECT r.role_name FROM roles r " +
                "JOIN user_roles ur ON r.role_id = ur.role_id " +
                "WHERE ur.user_id = ?";

        try (PreparedStatement stm = cnx.prepareStatement(sql)) {
            stm.setString(1, userId);
            try (ResultSet rs = stm.executeQuery()) {
                while (rs.next()) {
                    Role roleName = Role.valueOf(rs.getString("role_name"));
                    roles.add(roleName);
                }
            }
        }
        return roles;
    }

    public long getActiveUsers(){
        String sql = "SELECT count(*) as active_users from userSessions where active=1";
        try{
            Statement stm = cnx.createStatement();
            ResultSet rs = stm.executeQuery(sql);
             if(rs.next()){
                 return rs.getLong("active_users");
             }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return 0;
    }
    public boolean addUserRole(User user, Role role){
        String sql = "insert into user_roles values(?,?)";
        try (PreparedStatement stm = cnx.prepareStatement(sql)) {
            stm.setString(1, user.getId());
            stm.setInt(2, role.getId());
           stm.executeUpdate();
           user.getRoles().add(role);
        }
         catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return true;
    }




    public List<User> getUsersByEvent(int eventId) {
        List<User> users = new ArrayList<>();
        String query = "SELECT u.* FROM users u " +
                "INNER JOIN userevenement_event ue ON u.id = ue.id_user " +
                "WHERE ue.id_event = ?";

        try (
             PreparedStatement stmt = cnx.prepareStatement(query)) {

            stmt.setInt(1, eventId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                User user = new User();
                user.setId(rs.getString("id"));
                user.setName(rs.getString("name"));
                user.setSurname(rs.getString("surname"));
                user.setAge(rs.getInt("age"));
                user.setEmail(rs.getString("email"));
                users.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }



        return users;
    }


    public boolean setUserSkills(User user,List<Skill> skills){
        String sql = "Insert into user_skill values(?,?)";

        try (PreparedStatement stm = cnx.prepareStatement(sql)) {
            for(Skill skill : skills) {
                stm.setString(1, user.getId());
                stm.setInt(2, skill.getId());
                stm.executeUpdate();
                return true;
            }
        }catch (SQLException e){
            e.printStackTrace();
            return false;
        }

    }

    public List<Skill> getUserSkills(String userId) {
        List<Skill> skills = new ArrayList<>();
        String sql = "SELECT s.id s.nom FROM skill s " +
                "JOIN user_skill us ON s.id = us.skill_id " +
                "WHERE us.user_id=?";

        try (PreparedStatement stm = cnx.prepareStatement(sql)) {
            stm.setString(1, userId);
            try (ResultSet rs = stm.executeQuery()) {
                while (rs.next()) {
                    Skill skill = new Skill(rs.getInt("id"),rs.getString("nom"));
                    skills.add(skill);
                }
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return skills;
    }






    public List<User> getUsersWithMatchingSkills(List<Skill> requiredSkills) {
        List<User> matchedUsers = new ArrayList<>();

        if (requiredSkills.isEmpty()) {
            return matchedUsers; // Retourner une liste vide si aucune compétence requise
        }

        String sql = "SELECT DISTINCT u.* FROM users u " +
                "JOIN user_skill us ON u.id = us.user_id " +
                "WHERE us.skill_id IN (" +
                requiredSkills.stream().map(skill -> "?").collect(Collectors.joining(",")) +
                ")";

        try (PreparedStatement stmt = cnx.prepareStatement(sql)) {
            for (int i = 0; i < requiredSkills.size(); i++) {
                stmt.setInt(i + 1, requiredSkills.get(i).getId());
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                User user = new User();
                user.setId(rs.getString("id"));
                user.setName(rs.getString("name"));
                user.setSurname(rs.getString("surname"));
                user.setAge(rs.getInt("age"));
                user.setEmail(rs.getString("email"));
                matchedUsers.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return matchedUsers;
    }






}
