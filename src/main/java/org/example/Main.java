package org.example;

import utils.DataSource;

public class Main {
    public static void main(String[] args) {

        DataSource ds = DataSource.getInstance();
        System.out.println(ds);
    }
}