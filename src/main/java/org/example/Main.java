package org.example;

import entity.User;
import servise.AuthService;
import servise.UserServise;
import utils.DataSource;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
    DataSource dataSource = DataSource.getInstance();

    //Mohha
    UserServise userService = UserServise.getInstance();
    AuthService authService = AuthService.getInstance();

    System.out.println(userService);

        User user = new User();
        user.setName("test");
        user.setSurname("test");
        user.setEmail("email@email.com");
        user.setAge(20);
        user.setPassword("password");
        user.setPhoneNumber("1324654");
        user.setBio("it nerd");

        System.out.println(authService.registerUser(user));



    //testing insertion
    //us.insert(user1);

    //testing finding all users

//        List <User> usersList = userService.findAll();
//        for (User userfollowed : usersList) {
//            System.out.println(userfollowed);
//        }
//
//    //testing update and findByID
//        User user2 = us.findById("4178cd22-ea25-11ef-bbd9-000c2930c717");
//    System.out.println(user2);
//    user2.setName("mohha");
//    user2.setSurname("ABD");
//    us.update(user2);
//    System.out.println(us.findById(user2.getId()));
////
////    //testing verification
//        us.verifyUser(user2);
//        System.out.println(us.findById(user2.getId()));
//        System.out.println(user2.isDisabled());
//    User uus = userService.findById("5db8cf4b-e9a3-11ef-bbd9-000c2930c717");
//    userService.disableUser(uus, LocalDateTime.of(2025, 2, 9, 12, 30));
//        System.out.println(uus.getTimeDisabled());
//        System.out.println(uus.getFollowing());








    }
}