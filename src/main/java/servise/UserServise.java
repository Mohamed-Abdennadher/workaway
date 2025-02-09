package servise;

import entity.User;
import utils.DataSource;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class UserServise implements CrudInterface<User> {
    Connection cnx = DataSource.getInstance().getConnection();
    public UserServise() {
    }

    @Override
    public void insert(User object) {
        try {
            String req = "INSERT INTO users (id, name, surname, email, age, password, phone_number, profile_photo, cv, bio) VALUES" +
                    "(UUID(), 'mohamed', 'Abd', 'mohamed.abd@example.com', 22, 'hashed_password_5',94945045, NULL, NULL, 'babababababa')";
            Statement stm = this.cnx.createStatement();
            stm.executeUpdate(req);
        } catch (SQLException var4) {
            SQLException ex = var4;
            System.out.println(ex.getMessage());
        }
    }
    @Override
    public void update(User object) {

    }

    @Override
    public void delete(User object) {

    }

    @Override
    public List<User> findAll() {
        return List.of();
    }

    @Override
    public User find(User object) {
        return null;
    }
}
