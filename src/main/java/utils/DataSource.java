package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DataSource {

    private Connection cnx;
    private static DataSource instance;

    private String username = "mohha_mohha";
    private String password = "LnFBbtqTFfJ4K";
    private String url = "jdbc:mysql://@Johnny.heliohost.org/mohha_workaway";


    private DataSource(){
        try {
            cnx = DriverManager.getConnection(url, username, password);
            System.out.println("Connected to DB !");
            KeepAlive.startKeepAlive(cnx);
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
