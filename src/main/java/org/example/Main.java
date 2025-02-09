package org.example;

import entity.User;
import servise.UserServise;
import utils.DataSource;

public class Main {
    public static void main(String[] args) {

        DataSource ds = DataSource.getInstance();
        UserServise us = new UserServise();
        User user1 =new User();
        us.insert(user1);
        System.out.println(ds);

    }
}