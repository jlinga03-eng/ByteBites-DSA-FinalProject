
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

        String sql = "SELECT food_name, price FROM foods ORDER BY food_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                String name = rs.getString("food_name");
                double price = rs.getDouble("price");

                foodList.add(new Food(name, price));
            }

        } catch (SQLException e) {
            System.out.println("Error loading foods!");
            e.printStackTrace();
        }

        return foodList;
    }

    // Add new food
    public static void addFood(String name, double price) {

        String sql = "INSERT INTO foods (food_name, price) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, name);
            pst.setDouble(2, price);
            pst.executeUpdate();

            System.out.println("Food added successfully!");

        } catch (SQLException e) {
            System.out.println("Error adding food!");
            e.printStackTrace();
        }
    }

    // Get food ID based on its position in the menu
    private static int getFoodIdAtIndex(int index) throws SQLException {

        String sql = "SELECT food_id FROM foods ORDER BY food_id LIMIT 1 OFFSET ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, index);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("food_id");
                }
            }
        }

        return -1;
    }

    // Edit food
    public static void updateFood(int index, String name, double price) {

        try {
            int foodId = getFoodIdAtIndex(index);

            if (foodId == -1) {
                System.out.println("Food not found!");
                return;
            }

            String sql = "UPDATE foods SET food_name = ?, price = ? WHERE food_id = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setString(1, name);
                pst.setDouble(2, price);
                pst.setInt(3, foodId);
                pst.executeUpdate();

                System.out.println("Food updated successfully!");
            }

        } catch (SQLException e) {
            System.out.println("Error updating food!");
            e.printStackTrace();
        }
    }

    // Delete food
    public static void deleteFood(int index) {

        try {
            int foodId = getFoodIdAtIndex(index);

            if (foodId == -1) {
                System.out.println("Food not found!");
                return;
            }

            String sql = "DELETE FROM foods WHERE food_id = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setInt(1, foodId);
                pst.executeUpdate();

                System.out.println("Food deleted successfully!");
            }

        } catch (SQLException e) {
            System.out.println("Error deleting food!");
            e.printStackTrace();
        }
    }
}
