package utility;

import java.sql.Connection;

public class TestDB {
    public static void main(String[] args) {
        try {
            Connection con = DatabaseConnection.getConnection();

            if (con != null) {
                System.out.println("JDBC CONNECTED SUCCESSFULLY!");
            }

            con.close();

        } catch (Exception e) {
            System.out.println("JDBC CONNECTION FAILED!");
            e.printStackTrace();
        }
    }
}