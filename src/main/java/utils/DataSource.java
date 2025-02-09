package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DataSource {
    private Connection cnx;
    private static DataSource instance;

    private String username = "workawayDataBase_cryrubber";
    private String password = "60494286cafd954dc90e66d5320183fb825dc9a0";
    private String url = "jdbc:mysql://workawayDataBase_cryrubber:60494286cafd954dc90e66d5320183fb825dc9a0@ymip2.h.filess.io:3307/workawayDataBase_cryrubber";


    private DataSource(){
        try {
            cnx = DriverManager.getConnection(url, username, password);
            System.out.println("Connected to DB !");
        } catch (SQLException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public static DataSource getInstance(){
        if(instance == null){
            instance = new DataSource();
        }
        return instance;
    }

    public Connection getConnection(){
        return this.cnx;
    }
}
