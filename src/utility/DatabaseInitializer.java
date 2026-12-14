package utility;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;

public class DatabaseInitializer {

    public static void initializeDatabase() {

        try {
            Connection connection = DatabaseConnection.getServerConnection();
            Statement statement = connection.createStatement();

            statement.executeUpdate(
                    "CREATE DATABASE IF NOT EXISTS campus_lost_found");

            statement.close();
            connection.close();

            System.out.println("Database initialized successfully!");

        } catch (SQLException e) {
            System.out.println("Database initialization failed!");
            e.printStackTrace();
        }
    }
}