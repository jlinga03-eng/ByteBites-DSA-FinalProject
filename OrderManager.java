
package data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Queue;
import java.util.LinkedList;
import java.util.ArrayList;

public class OrderManager {

    // DSA: Queue using LinkedList for FIFO order processing
    private static Queue<Order> pendingOrders = new LinkedList<>();

    // Add a new order to MySQL
    public static void addOrder(String items, double total) {

        String getNumberSQL =
                "SELECT COALESCE(MAX(order_number), 0) + 1 AS next_number FROM orders";

        String insertSQL =
                "INSERT INTO orders (order_number, items, total, status) VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            int nextOrderNumber = 1;

            try (PreparedStatement pst = con.prepareStatement(getNumberSQL);
                 ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    nextOrderNumber = rs.getInt("next_number");
                }
            }

            try (PreparedStatement pst = con.prepareStatement(insertSQL)) {

                pst.setInt(1, nextOrderNumber);
                pst.setString(2, items);
                pst.setDouble(3, total);
                pst.setString(4, "Pending");

                pst.executeUpdate();

                System.out.println("Order saved successfully!");
            }

        } catch (SQLException e) {
            System.out.println("Error saving order!");
            e.printStackTrace();
        }
    }

    // Get all orders from MySQL
    public static ArrayList<Order> getAllOrders() {

        ArrayList<Order> allOrders = new ArrayList<>();

        String sql = "SELECT order_number, items, total, status "
                   + "FROM orders ORDER BY order_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                Order order = new Order(
                    rs.getInt("order_number"),
                    rs.getString("items"),
                    rs.getDouble("total")
                );

                order.setStatus(rs.getString("status"));

                allOrders.add(order);
            }

        } catch (SQLException e) {
            System.out.println("Error loading orders!");
            e.printStackTrace();
        }

        return allOrders;
    }

    // Process the first pending order using FIFO
    public static Order processNextOrder() {

        pendingOrders.clear();

        String sql = "SELECT order_number, items, total "
                   + "FROM orders WHERE status = 'Pending' "
                   + "ORDER BY order_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                Order order = new Order(
                    rs.getInt("order_number"),
                    rs.getString("items"),
                    rs.getDouble("total")
                );

                pendingOrders.add(order);
            }

        } catch (SQLException e) {
            System.out.println("Error loading pending orders!");
            e.printStackTrace();
            return null;
        }

        Order order = pendingOrders.poll();

        if (order != null) {

            String updateSQL =
                    "UPDATE orders SET status = 'Preparing' WHERE order_number = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(updateSQL)) {

                pst.setInt(1, order.getOrderNumber());
                pst.executeUpdate();

                order.setStatus("Preparing");

            } catch (SQLException e) {
                System.out.println("Error processing order!");
                e.printStackTrace();
                return null;
            }
        }

        return order;
    }

    // Complete an order and save its status in MySQL
    public static void completeOrder(Order order) {

        if (order != null) {

            String sql =
                    "UPDATE orders SET status = 'Completed' WHERE order_number = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setInt(1, order.getOrderNumber());

                int updated = pst.executeUpdate();

                if (updated > 0) {
                    order.setStatus("Completed");
                    System.out.println("Order completed successfully!");
                }

            } catch (SQLException e) {
                System.out.println("Error completing order!");
                e.printStackTrace();
            }
        }
    }
}
