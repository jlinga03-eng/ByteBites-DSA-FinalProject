
package data;

import java.sql.Connection;
import java.sql.SQLException;

public class TestConnection {

    public static void main(String[] args) {

        Connection connection = DBConnection.getConnection();

        if (connection != null) {
            System.out.println("MySQL Connected Successfully!");
            System.out.println("ByteBites Database is Ready!");

            try {
                connection.close();
            } catch (SQLException e) {
                System.out.println("Error closing connection: " + e.getMessage());
            }

        } else {
            System.out.println("Connection Failed!");
        }
    }
}
