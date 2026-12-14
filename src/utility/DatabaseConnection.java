package utility;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class DatabaseConnection {

    private static Properties properties = new Properties();

    static {
        try {
            FileInputStream file = new FileInputStream("config/db.properties");
            properties.load(file);
            file.close();
        } catch (IOException e) {
            System.out.println("Error loading database configuration!");
        }
    }

    public static Connection getConnection() throws SQLException {
        String url = properties.getProperty("db.url");
        String user = properties.getProperty("db.user");
        String password = properties.getProperty("db.password");

        return DriverManager.getConnection(url, user, password);
    }

    public static Connection getServerConnection() throws SQLException {
        String user = properties.getProperty("db.user");
        String password = properties.getProperty("db.password");

        return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/",
                user,
                password);
    }
}