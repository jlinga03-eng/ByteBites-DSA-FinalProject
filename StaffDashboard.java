
package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import data.Food;
import data.FoodManager;
import data.Order;
import data.OrderManager;

public class StaffDashboard extends JFrame {

    private DefaultTableModel orderModel;
    private DefaultTableModel foodModel;

    private JTable orderTable;
    private JTable foodTable;

    public StaffDashboard() {

        setTitle("ByteBites - Canteen Staff Dashboard");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel title = new JLabel(
            "BYTEBITES - CANTEEN STAFF DASHBOARD"
        );

        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setHorizontalAlignment(SwingConstants.CENTER);

        JTabbedPane tabs = new JTabbedPane();

        // Create Orders tab
        tabs.addTab("Order Management", createOrderPanel());

        // Create Food Management tab
        tabs.addTab("Food Management", createFoodPanel());

        setLayout(new BorderLayout(10, 10));
        add(title, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        refreshOrders();
        refreshFoods();
    }

    // ================= ORDER MANAGEMENT =================

    private JPanel createOrderPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        orderModel = new DefaultTableModel(
            new String[]{
                "Order Number",
                "Food Items",
                "Total (PHP)",
                "Status"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        orderTable = new JTable(orderModel);

        panel.add(
            new JScrollPane(orderTable),
            BorderLayout.CENTER
        );

        JButton refreshButton = new JButton("Refresh Orders");
        JButton processButton = new JButton("Process Next Order");
        JButton completeButton = new JButton("Complete Selected Order");

        JPanel buttons = new JPanel(new FlowLayout());

        buttons.add(refreshButton);
        buttons.add(processButton);
        buttons.add(completeButton);

        panel.add(buttons, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> refreshOrders());

        // FIFO Queue
        processButton.addActionListener(e -> {

            Order order = OrderManager.processNextOrder();

            if (order == null) {
                JOptionPane.showMessageDialog(this,
                    "There are no pending orders.");
            } else {
                JOptionPane.showMessageDialog(this,
                    "Order #" + order.getOrderNumber()
                    + " is now being prepared!");

                refreshOrders();
            }
        });

        completeButton.addActionListener(e -> {

            int selectedRow = orderTable.getSelectedRow();

            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this,
                    "Please select an order first.");
                return;
            }

            Order order =
                OrderManager.getAllOrders().get(selectedRow);

            if (!order.getStatus().equals("Preparing")) {
                JOptionPane.showMessageDialog(this,
                    "Only orders being prepared can be completed.");
                return;
            }

            OrderManager.completeOrder(order);

            JOptionPane.showMessageDialog(this,
                "Order #" + order.getOrderNumber()
                + " has been completed!");

            refreshOrders();
        });

        return panel;
    }

    private void refreshOrders() {

        orderModel.setRowCount(0);

        for (Order order : OrderManager.getAllOrders()) {

            orderModel.addRow(new Object[]{
                order.getOrderNumber(),
                order.getItems(),
                String.format("%.2f", order.getTotal()),
                order.getStatus()
            });
        }
    }

    // ================= FOOD MANAGEMENT =================

    private JPanel createFoodPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        foodModel = new DefaultTableModel(
            new String[]{"Food Name", "Price (PHP)"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        foodTable = new JTable(foodModel);

        panel.add(
            new JScrollPane(foodTable),
            BorderLayout.CENTER
        );

        JButton addButton = new JButton("Add Food");
        JButton editButton = new JButton("Edit Food");
        JButton deleteButton = new JButton("Delete Food");
        JButton refreshButton = new JButton("Refresh Menu");

        JPanel buttons = new JPanel(new FlowLayout());

        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(refreshButton);

        panel.add(buttons, BorderLayout.SOUTH);

        // ADD FOOD
        addButton.addActionListener(e -> {

            JTextField nameField = new JTextField();
            JTextField priceField = new JTextField();

            Object[] fields = {
                "Food Name:", nameField,
                "Price (PHP):", priceField
            };

            int result = JOptionPane.showConfirmDialog(
                this,
                fields,
                "Add New Food",
                JOptionPane.OK_CANCEL_OPTION
            );

            if (result == JOptionPane.OK_OPTION) {

                String name = nameField.getText().trim();

                try {
                    double price = Double.parseDouble(
                        priceField.getText().trim()
                    );

                    if (name.isEmpty() || price <= 0) {
                        JOptionPane.showMessageDialog(this,
                            "Enter a valid food name and price.");
                        return;
                    }

                    FoodManager.addFood(name, price);
                    refreshFoods();

                    JOptionPane.showMessageDialog(this,
                        "Food added successfully!");

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this,
                        "Please enter a valid number for the price.");
                }
            }
        });

        // EDIT FOOD
        editButton.addActionListener(e -> {

            int selectedRow = foodTable.getSelectedRow();

            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this,
                    "Please select a food item first.");
                return;
            }

            Food selectedFood =
                FoodManager.getAllFoods().get(selectedRow);

            JTextField nameField =
                new JTextField(selectedFood.getName());

            JTextField priceField =
                new JTextField(String.valueOf(
                    selectedFood.getPrice()
                ));

            Object[] fields = {
                "Food Name:", nameField,
                "Price (PHP):", priceField
            };

            int result = JOptionPane.showConfirmDialog(
                this,
                fields,
                "Edit Food",
                JOptionPane.OK_CANCEL_OPTION
            );

            if (result == JOptionPane.OK_OPTION) {

                String name = nameField.getText().trim();

                try {
                    double price = Double.parseDouble(
                        priceField.getText().trim()
                    );

                    if (name.isEmpty() || price <= 0) {
                        JOptionPane.showMessageDialog(this,
                            "Enter a valid food name and price.");
                        return;
                    }

                    FoodManager.updateFood(
                        selectedRow, name, price
                    );

                    refreshFoods();

                    JOptionPane.showMessageDialog(this,
                        "Food updated successfully!");

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this,
                        "Please enter a valid number for the price.");
                }
            }
        });

        // DELETE FOOD
        deleteButton.addActionListener(e -> {

            int selectedRow = foodTable.getSelectedRow();

            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this,
                    "Please select a food item first.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this food?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {

                FoodManager.deleteFood(selectedRow);
                refreshFoods();

                JOptionPane.showMessageDialog(this,
                    "Food deleted successfully!");
            }
        });

        refreshButton.addActionListener(e -> refreshFoods());

        return panel;
    }

    private void refreshFoods() {

        foodModel.setRowCount(0);

        for (Food food : FoodManager.getAllFoods()) {

            foodModel.addRow(new Object[]{
                food.getName(),
                food.getPrice()
            });
        }
    }
}
