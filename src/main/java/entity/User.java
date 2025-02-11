package entity;

import java.time.LocalDateTime;
import java.util.List;

public class User {
    private String id ;
    private String name;
    private String surname ;
    private String email ;
    private int age ;
    private String password ;
    private boolean verified ;
    private boolean disabled;
    private LocalDateTime time_disabled ;
    private int phone_number ;
    private byte[] profile_photo ;
    private byte[] cv ;
    private String bio ;
    private List<User> following ;

    public User (){}

    public User(String id, String name, String surname, String email, int age, String password, boolean verified, boolean disabled, LocalDateTime time_disabled, int phone_number, byte[] profile_photo, byte[] cv, String bio) {
        this.id = id;
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.age = age;
        this.password = password;
        this.verified = verified;
        this.disabled = disabled;
        this.time_disabled = time_disabled;
        this.phone_number = phone_number;
        this.profile_photo = profile_photo;
        this.cv = cv;
        this.bio = bio;
    }

    //constructor without the nullable data ( minimal data )
    public User(String id, String name, String surname, String email, int age, String password, String bio, int phone_number) {
        this.id = id;
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.age = age;
        this.password = password;
        this.bio = bio;
        this.phone_number = phone_number;
    }

    //getters - setters

    public List<User> getFollowing() {
        return following;
    }
    public void setFollowing(List<User> following) {
        this.following = following;
    }
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    public boolean isDisabled() {
        return disabled;
    }

    public void setDisabled(boolean disabled) {
        this.disabled = disabled;
    }

    public LocalDateTime getTimeDisabled() {
        return time_disabled;
    }

    public void setTimeDisabled(LocalDateTime time_disabled) {
        this.time_disabled = time_disabled;
    }

    public int getPhoneNumber() {
        return phone_number;
    }

    public void setPhoneNumber(int phone_number) {
        this.phone_number = phone_number;
    }

    public byte[] getProfilePhoto() {
        return profile_photo;
    }

    public void setProfilePhoto(byte[] profile_photo) {
        this.profile_photo = profile_photo;
    }

    public byte[] getCv() {
        return cv;
    }

    public void setCv(byte[] cv) {
        this.cv = cv;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    @Override
    public String toString() {
        return "User{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", surname='" + surname + '\'' +
                ", email='" + email + '\'' +
                ", age=" + age +
                ", password='" + password + '\'' +
                ", phone_number=" + phone_number +
                '}';
    }
}
