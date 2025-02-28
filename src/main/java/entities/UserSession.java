package entities;

import enums.Language;

import java.time.LocalDateTime;
    //singleton
public class UserSession {


        private static UserSession instance;

        private LocalDateTime last_login;
    private Language lang;
    private boolean active=true ;
    private boolean remember_me =false;
    private String mac_address; //hashed
    private LocalDateTime expiration_time;
    private User User;



    public entities.User getUser() {
        return User;
    }

    public void setUser(entities.User user) {
        User = user;
    }

    public UserSession() {
    }

        public static UserSession getInstance() {
            if (instance == null) {
                instance = new UserSession();
            }
            return instance;
        }

    public LocalDateTime getLast_login() {
        return last_login;
    }

    public void setLast_login(LocalDateTime last_login) {
        this.last_login = last_login;
    }

    public Language getLang() {
        return lang;
    }

    public void setLang(Language lang) {
        this.lang = lang;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isRemember_me() {
        return remember_me;
    }

    public void setRemember_me(boolean remember_me) {
        this.remember_me = remember_me;
    }

    public String getMac_address() {
        return mac_address;
    }

    public void setMac_address(String mac_address) {
        this.mac_address = mac_address;
    }

    public LocalDateTime getExpiration_time() {
        return expiration_time;
    }

    public void setExpiration_time(LocalDateTime expiration_time) {
        this.expiration_time = expiration_time;
    }

        public void updateSession(UserSession newSession) {
            this.User = newSession.getUser();
            this.mac_address = newSession.getMac_address();
            this.lang = newSession.getLang();
            this.last_login = newSession.getLast_login();
            this.remember_me = newSession.isRemember_me();
            this.expiration_time = newSession.getExpiration_time();
            this.active = newSession.isActive();
        }


        @Override
        public String toString() {
            return "UserSession{" +
                    "active=" + active +
                    ", last_login=" + last_login +
                    ", remember_me=" + remember_me +
                    ", mac_address='" + mac_address + '\'' +
                    ", User=" + User +
                    '}';
        }
        public void clearSession() {
            System.out.println("✅ Clearing user session...");
            instance = null;  // Removes the user session
        }

    }
