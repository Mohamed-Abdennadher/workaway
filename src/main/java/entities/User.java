package entities;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class User {
    private String id = null ;
    private String name = null;
    private String surname = null ;
    private String email = null  ;
    private int age = 0  ;
    private String password = null  ;
    private boolean verified  = false ;
    private boolean disabled = false ;
    private LocalDateTime time_disabled  = null ;
    private String phone_number  ;
    private byte[] profile_photo  = null ;
    private byte[] cv  = null ;
    private String bio = null;
    private List<User> following  = null ;
    private List<User> representing =null ;//users because entreprise not yet on me (entreprise is better)

    public User (){}

    public User(String name, String surname, String email, int age, boolean verified, boolean disabled, LocalDateTime time_disabled, String phone_number, byte[] profile_photo, byte[] cv, String bio) {
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.age = age;
        this.verified = verified;
        this.disabled = disabled;
        this.time_disabled = time_disabled;
        this.phone_number = phone_number;
        this.profile_photo = profile_photo;
        this.cv = cv;
        this.bio = bio;
    }

    //constructor without the nullable data ( minimal data )
    public User(String name, String surname, String email, int age,  String bio, String phone_number) {
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.age = age;
        this.bio = bio;
        this.phone_number = phone_number;
    }

    //getters - setters


    public List<User> getRepresenting() { //users because entreprise not yet on me
        return representing;
    }

    public void setRepresenting(List<User> representing) {
        this.representing = representing;
    }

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

    public String getPhoneNumber() {
        return phone_number;
    }

    public void setPhoneNumber(String phone_number) {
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(id, user.id) && Objects.equals(email, user.email) ;
    }

}
