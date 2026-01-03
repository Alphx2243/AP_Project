package edu.univ.erp.db;
import edu.univ.erp.app.AppConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class DBUtil{

    public static Connection getAuthConnection() throws SQLException{
        String url=AppConfig.get("auth.jdbc.url");
        String user=AppConfig.get("auth.jdbc.user");
        String pass=AppConfig.get("auth.jdbc.pass");
        return DriverManager.getConnection(url, user, pass);
    }

    public static Connection getERPConnection() throws SQLException{
        String url=AppConfig.get("erp.jdbc.url");
        String user=AppConfig.get("erp.jdbc.user");
        String pass=AppConfig.get("erp.jdbc.pass");
        return DriverManager.getConnection(url, user, pass);
    }

}
