package servise;

import com.mysql.cj.Session;
import entity.User;
import entity.UserSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

//singleton

public class AuthService {

    private final PasswordEncoder passwordEncoder= new BCryptPasswordEncoder();
    private final UserServise userServise =UserServise.getInstance() ;
    private final UserSessionManager userSessionManager=UserSessionManager.getInstance() ;

    private static AuthService instance; // Singleton instance
    public static AuthService getInstance() {
        if (instance == null) {
            instance = new AuthService();
        }
        return instance;
    }

    public User autoAuthenticate(String mac){
        UserSession userSession = userSessionManager.findById(mac);
        if(userSession!=null){
            return userSession.getUser();
        }
        return null;
    }

    public User authenticate(String email, String rawPassword) throws RuntimeException {
        User user = userServise.findByEmail(email);
        if (user == null || !passwordEncoder.matches(rawPassword,user.getPassword())) {
            throw new RuntimeException("invalid credentials");
        }
        return user;
    }

    public boolean registerUser(User user ) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));//Bcrypt
        return userServise.insert(user);
        }
    }
