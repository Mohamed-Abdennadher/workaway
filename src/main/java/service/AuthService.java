package service;

import entities.User;
import entities.UserSession;
import enums.Language;
import javafx.scene.control.Alert;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import utils.UserDevice;
import java.time.LocalDateTime;

//singleton

public class AuthService {
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final UserService userService = UserService.getInstance();
    private final UserSessionManager userSessionManager = UserSessionManager.getInstance();
    UserSession userSession =UserSession.getInstance();

    private static AuthService instance; // Singleton instance


    public static AuthService getInstance() {

        if (instance == null) {
            instance = new AuthService();
        }
        return instance;
    }


    public UserSession autoAuthenticate() {
        UserSession session = userSessionManager.findById(UserDevice.MAC);

        if (session != null) {
            User user = userService.findById(session.getUser().getId());
            if(user.isDisabled()) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Warning");
                alert.setHeaderText("Your account has been disabled until "+ user.getTimeDisabled().toString());
                logOff();
                return null;
            }
            else{
                userSession.updateSession(session);
                userSessionManager.activateSession(userSession);
                System.out.println("session recovered");
                System.out.println(userSession);
                return userSession;
            }
        }
        else return null;
    }

    public UserSession authenticate(String email, String rawPassword,boolean rememberMe) throws RuntimeException {
        User user = userService.findByEmail(email);
        if (user == null || !passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new RuntimeException("invalid credentials");
        }
        if (user.isDisabled()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Warning");
            alert.setHeaderText("Your account has been disabled until " + user.getTimeDisabled().toString());
            logOff();
            throw new RuntimeException();
        } else {
            UserSession session = userSessionManager.findByUserId(user.getId());

            if (session != null) {
                userSession.updateSession(session);
                userSessionManager.changeMacAddress(userSession, UserDevice.MAC);
                userSessionManager.activateSession(userSession);
            } else {
                userSession.setUser(user);
                userSession.setMac_address(UserDevice.MAC);
                userSession.setLang(Language.En);
                if (rememberMe) {
                    userSession.setRemember_me(true);
                    userSession.setExpiration_time(LocalDateTime.now().plusDays(30)); //deactivation apres 1 month
                }
                userSessionManager.insert(userSession);
                userSessionManager.activateSession(userSession);
            }
            return userSession;
        }
    }

    public UserSession registerUser(User user) throws RuntimeException {
        String pass = user.getPassword();
        user.setPassword(passwordEncoder.encode(user.getPassword()));//Bcrypt
        userService.insert(user);
        return authenticate(user.getEmail(), pass, false);
    }


    public boolean quitApp() throws RuntimeException {
        if (userSession.getMac_address() != null) {
            if (!userSession.isRemember_me()) {
                return userSessionManager.delete(userSession);
            } else {
                return userSessionManager.deativateSession(userSession);
            }
        }
        return false;
    }

    public boolean logOff(){
        return userSessionManager.delete(userSession);
    }

}
