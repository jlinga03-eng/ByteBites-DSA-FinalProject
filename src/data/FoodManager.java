
package data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class FoodManager {

    // DSA: ArrayList stores food items retrieved from MySQL

    // View all food
    public static ArrayList<Food> getAllFoods() {

        ArrayList<Food> foodList = new ArrayList<>();

        String sql =
                "SELECT food_name, price FROM foods ORDER BY food_id";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                System.out.println("Database connection failed!");
                return foodList;
            }

            try (PreparedStatement pst = con.prepareStatement(sql);
                 ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    String name = rs.getString("food_name");
                    double price = rs.getDouble("price");

                    foodList.add(new Food(name, price));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error loading foods: " + e.getMessage());
        }

        return foodList;
    }

    // Add new food
    public static boolean addFood(String name, double price) {

        String sql =
                "INSERT INTO foods (food_name, price) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                System.out.println("Database connection failed!");
                return false;
            }

            try (PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setString(1, name);
                pst.setDouble(2, price);

                int rowsAffected = pst.executeUpdate();

                if (rowsAffected > 0) {
                    System.out.println("Food added successfully!");
                    return true;
                }
            }

        } catch (SQLException e) {
            System.out.println("Error adding food: " + e.getMessage());
        }

        return false;
    }

    // Get food ID based on its position in the menu
    private static int getFoodIdAtIndex(int index)
            throws SQLException {

        if (index < 0) {
            return -1;
        }

        String sql =
                "SELECT food_id FROM foods ORDER BY food_id LIMIT 1 OFFSET ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                System.out.println("Database connection failed!");
                return -1;
            }

            try (PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setInt(1, index);

                try (ResultSet rs = pst.executeQuery()) {

                    if (rs.next()) {
                        return rs.getInt("food_id");
                    }
                }
            }
        }

        return -1;
    }

    // Edit food
    public static boolean updateFood(
            int index, String name, double price) {

        try {

            int foodId = getFoodIdAtIndex(index);

            if (foodId == -1) {
                System.out.println("Food not found!");
                return false;
            }

            String sql =
                    "UPDATE foods SET food_name = ?, price = ? "
                  + "WHERE food_id = ?";

            try (Connection con = DBConnection.getConnection()) {

                if (con == null) {
                    System.out.println("Database connection failed!");
                    return false;
                }

                try (PreparedStatement pst = con.prepareStatement(sql)) {

                    pst.setString(1, name);
                    pst.setDouble(2, price);
                    pst.setInt(3, foodId);

                    int rowsAffected = pst.executeUpdate();

                    if (rowsAffected > 0) {
                        System.out.println("Food updated successfully!");
                        return true;
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error updating food: " + e.getMessage());
        }

        return false;
    }

    // Delete food
    public static boolean deleteFood(int index) {

        try {

            int foodId = getFoodIdAtIndex(index);

            if (foodId == -1) {
                System.out.println("Food not found!");
                return false;
            }

            String sql =
                    "DELETE FROM foods WHERE food_id = ?";

            try (Connection con = DBConnection.getConnection()) {

                if (con == null) {
                    System.out.println("Database connection failed!");
                    return false;
                }

                try (PreparedStatement pst = con.prepareStatement(sql)) {

                    pst.setInt(1, foodId);

                    int rowsAffected = pst.executeUpdate();

                    if (rowsAffected > 0) {
                        System.out.println("Food deleted successfully!");
                        return true;
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error deleting food: " + e.getMessage());
        }

        return false;
    }
}