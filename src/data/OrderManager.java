
package data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Queue;
import java.util.LinkedList;
import java.util.ArrayList;

public class OrderManager {

    // Main DSA: Queue using LinkedList (FIFO)
    private static final Queue<Order> pendingOrders = new LinkedList<>();

    // Add a new order to MySQL
    public static boolean addOrder(String items, double total) {

        String getNumberSQL =
                "SELECT COALESCE(MAX(order_number), 0) + 1 AS next_number FROM orders";

        String insertSQL =
                "INSERT INTO orders (order_number, items, total, status) VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                System.out.println("Database connection unavailable.");
                return false;
            }

            con.setAutoCommit(false);

            try {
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

                    int inserted = pst.executeUpdate();

                    if (inserted > 0) {
                        con.commit();
                        System.out.println("Order saved successfully!");
                        return true;
                    }

                    con.rollback();
                    return false;
                }

            } catch (SQLException e) {
                con.rollback();
                throw e;

            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Error saving order: " + e.getMessage());
            return false;
        }
    }

    // Get all orders from MySQL
    public static ArrayList<Order> getAllOrders() {

        ArrayList<Order> allOrders = new ArrayList<>();

        String sql = "SELECT order_id, order_number, items, total, status "
                   + "FROM orders ORDER BY order_id ASC";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                System.out.println("Database connection unavailable.");
                return allOrders;
            }

            try (PreparedStatement pst = con.prepareStatement(sql);
                 ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    Order order = new Order(
                            rs.getInt("order_id"),
                            rs.getInt("order_number"),
                            rs.getString("items"),
                            rs.getDouble("total")
                    );

                    order.setStatus(rs.getString("status"));
                    allOrders.add(order);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error loading orders: " + e.getMessage());
        }

        return allOrders;
    }

    // Process the first pending order using FIFO
    public static Order processNextOrder() {

        pendingOrders.clear();

        String selectSQL =
                "SELECT order_id, order_number, items, total "
              + "FROM orders WHERE status = 'Pending' "
              + "ORDER BY order_id ASC FOR UPDATE";

        String updateSQL =
                "UPDATE orders SET status = 'Preparing' "
              + "WHERE order_id = ? AND status = 'Pending'";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                System.out.println("Database connection unavailable.");
                return null;
            }

            con.setAutoCommit(false);

            try {
                // Load pending orders into the Queue
                try (PreparedStatement pst = con.prepareStatement(selectSQL);
                     ResultSet rs = pst.executeQuery()) {

                    while (rs.next()) {

                        Order order = new Order(
                                rs.getInt("order_id"),
                                rs.getInt("order_number"),
                                rs.getString("items"),
                                rs.getDouble("total")
                        );

                        order.setStatus("Pending");
                        pendingOrders.offer(order);
                    }
                }

                // Check the first order in the Queue
                Order order = pendingOrders.peek();

                if (order == null) {
                    con.commit();
                    return null;
                }

                // Update the oldest pending order
                try (PreparedStatement pst = con.prepareStatement(updateSQL)) {

                    pst.setInt(1, order.getOrderId());

                    int updated = pst.executeUpdate();

                    if (updated > 0) {
                        con.commit();

                        order.setStatus("Preparing");

                        // Remove the processed order from the Queue
                        pendingOrders.poll();

                        System.out.println("Order is now being prepared!");
                        return order;
                    }

                    con.rollback();
                    return null;
                }

            } catch (SQLException e) {
                con.rollback();
                throw e;

            } finally {
                pendingOrders.clear();
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Error processing order: " + e.getMessage());
            return null;
        }
    }

    // Complete an order using its unique database ID
    public static boolean completeOrder(Order order) {

        if (order == null) {
            System.out.println("Invalid order.");
            return false;
        }

        String sql =
                "UPDATE orders SET status = 'Completed' "
              + "WHERE order_id = ? AND status = 'Preparing'";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                System.out.println("Database connection unavailable.");
                return false;
            }

            try (PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setInt(1, order.getOrderId());

                int updated = pst.executeUpdate();

                if (updated > 0) {
                    order.setStatus("Completed");
                    System.out.println("Order completed successfully!");
                    return true;
                }

                System.out.println("Order was not completed.");
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Error completing order: " + e.getMessage());
            return false;
        }
    }
}