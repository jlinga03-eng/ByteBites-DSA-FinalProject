
package ui;

import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.LinkedList;
import java.util.regex.Pattern;

import data.Food;
import data.FoodManager;
import data.OrderManager;

public class StudentDashboard extends JFrame {

    // DSA: LinkedList for the shopping cart
    LinkedList<Food> cart = new LinkedList<>();

    DefaultTableModel menuModel;
    DefaultTableModel cartModel;

    JTable menuTable;
    JTable cartTable;
    JLabel totalLabel;
    JTextField searchField;

    public StudentDashboard() {

        setTitle("ByteBites - Student Dashboard");
        setSize(850, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel title = new JLabel("BYTEBITES - STUDENT DASHBOARD");
        title.setFont(new Font("Arial", Font.BOLD, 23));
        title.setHorizontalAlignment(SwingConstants.CENTER);

        mainPanel.add(title, BorderLayout.NORTH);

        // Menu table
        menuModel = new DefaultTableModel(
            new String[]{"Food Name", "Price (PHP)"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        menuTable = new JTable(menuModel);

        TableRowSorter<DefaultTableModel> sorter =
            new TableRowSorter<>(menuModel);

        menuTable.setRowSorter(sorter);

        // Search field
        searchField = new JTextField();

        searchField.getDocument().addDocumentListener(
            new DocumentListener() {

                private void search() {
                    String text = searchField.getText();

                    if (text.trim().isEmpty()) {
                        sorter.setRowFilter(null);
                    } else {
                        sorter.setRowFilter(
                            RowFilter.regexFilter(
                                "(?i)" + Pattern.quote(text), 0
                            )
                        );
                    }
                }

                public void insertUpdate(DocumentEvent e) {
                    search();
                }

                public void removeUpdate(DocumentEvent e) {
                    search();
                }

                public void changedUpdate(DocumentEvent e) {
                    search();
                }
            }
        );

        JScrollPane menuScroll = new JScrollPane(menuTable);

        // Cart table
        cartModel = new DefaultTableModel(
            new String[]{"Food Name", "Price (PHP)"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        cartTable = new JTable(cartModel);
        JScrollPane cartScroll = new JScrollPane(cartTable);

        // Buttons
        JButton addButton = new JButton("Add to Cart");
        JButton refreshMenuButton = new JButton("Refresh Menu");
        JButton removeButton = new JButton("Remove Item");
        JButton orderButton = new JButton("Place Order");

        totalLabel = new JLabel("Total: PHP 0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));

        // Add food to cart
        addButton.addActionListener(e -> {

            int selectedRow = menuTable.getSelectedRow();

            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this,
                    "Please select a food item first.");
                return;
            }

            int modelRow =
                menuTable.convertRowIndexToModel(selectedRow);

            Food selectedFood =
                FoodManager.getAllFoods().get(modelRow);

            cart.add(selectedFood);

            cartModel.addRow(new Object[]{
                selectedFood.getName(),
                selectedFood.getPrice()
            });

            updateTotal();
        });

        // Refresh student menu
        refreshMenuButton.addActionListener(e -> {
            loadMenu();
            JOptionPane.showMessageDialog(this,
                "Food menu updated!");
        });

        // Remove food from cart
        removeButton.addActionListener(e -> {

            int selectedRow = cartTable.getSelectedRow();

            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this,
                    "Please select an item to remove.");
                return;
            }

            cart.remove(selectedRow);
            cartModel.removeRow(selectedRow);

            updateTotal();
        });

        // Place order
        orderButton.addActionListener(e -> {

            if (cart.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Your cart is empty!");
                return;
            }

            StringBuilder items = new StringBuilder();

            double total = 0;

            for (Food food : cart) {
                items.append(food.getName()).append(", ");
                total += food.getPrice();
            }

            OrderManager.addOrder(items.toString(), total);

            JOptionPane.showMessageDialog(this,
                "Your order has been placed!\n"
                + String.format("Total: PHP %.2f", total));

            cart.clear();
            cartModel.setRowCount(0);

            updateTotal();
        });

        // Menu panel
        JPanel menuPanel = new JPanel(new BorderLayout(5, 5));

        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));

        searchPanel.add(
            new JLabel("AVAILABLE FOOD - SEARCH"),
            BorderLayout.NORTH
        );

        searchPanel.add(searchField, BorderLayout.CENTER);

        menuPanel.add(searchPanel, BorderLayout.NORTH);
        menuPanel.add(menuScroll, BorderLayout.CENTER);

        JPanel menuButtons = new JPanel(new GridLayout(2, 1, 5, 5));
        menuButtons.add(addButton);
        menuButtons.add(refreshMenuButton);

        menuPanel.add(menuButtons, BorderLayout.SOUTH);

        // Cart panel
        JPanel cartPanel = new JPanel(new BorderLayout(5, 5));

        cartPanel.add(
            new JLabel("YOUR SHOPPING CART"),
            BorderLayout.NORTH
        );

        cartPanel.add(cartScroll, BorderLayout.CENTER);

        JPanel cartBottom = new JPanel(new GridLayout(3, 1, 5, 5));

        cartBottom.add(totalLabel);
        cartBottom.add(removeButton);
        cartBottom.add(orderButton);

        cartPanel.add(cartBottom, BorderLayout.SOUTH);

        // Side-by-side layout
        JPanel centerPanel = new JPanel(
            new GridLayout(1, 2, 15, 0)
        );

        centerPanel.add(menuPanel);
        centerPanel.add(cartPanel);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);

        // Load shared food menu
        loadMenu();
    }

    // Load food from FoodManager
    private void loadMenu() {

        menuModel.setRowCount(0);

        for (Food food : FoodManager.getAllFoods()) {
            menuModel.addRow(new Object[]{
                food.getName(),
                food.getPrice()
            });
        }
    }

    // Calculate cart total
    private void updateTotal() {

        double total = 0;

        for (Food food : cart) {
            total += food.getPrice();
        }

        totalLabel.setText(
            String.format("Total: PHP %.2f", total)
        );
    }
}
