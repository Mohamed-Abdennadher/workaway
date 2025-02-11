package org.example;

import entity.User;
import servise.UserServise;
import utils.DataSource;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
    DataSource ds = DataSource.getInstance();
    UserServise us = new UserServise();
    User user1 =new User("mohamed", "Abdennadher", "Abdennadher.mohamed@esprit.tn", 21, "it nerd", 94945011);
    user1.setPassword("qfdsfgsdgsdg");
    System.out.println(user1);





    User user = new User();

        user.setName("name");
        user.setSurname("surname");
        user.setEmail("email");
        user.setAge(0);
        user.setPassword("password");
        user.setVerified(false);
        user.setDisabled(false);
        user.setTimeDisabled(null);
        user.setPhoneNumber(1324654);
        user.setProfilePhoto(null);
        user.setCv(null);
        user.setBio(null);
        user.setFollowing(null);


        us.insert(user1);
    
    
    
    //testing insertion
    //us.insert(user1);

    //testing finding all users
//    List<User> usersList= new ArrayList<User>();
//    usersList = us.findAll();
//    for (User userfollowed : usersList) {
//        System.out.println(userfollowed);
//    }
//
//    //testing update and findByID
//    user1.setName("mohha");
//    user1.setSurname("ABD");
//    System.out.println(us.findById(user1.getId()));
//
//    //testing verification
//        us.verifyUser(user1);







    }
}