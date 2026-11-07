package main;

import javax.swing.*;
import java.awt.*;

import ui.StudentDashboard;
import ui.StaffDashboard;

public class Main {

    public static void main(String[] args) {

        JFrame frame = new JFrame("ByteBites");
        frame.setSize(600, 450);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(
            new BoxLayout(panel, BoxLayout.Y_AXIS)
        );

        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("BYTEBITES");
        title.setFont(new Font("Arial", Font.BOLD, 35));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Order Smart. Eat Easy.");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 18));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton studentButton = new JButton("Student");
        JButton staffButton = new JButton("Canteen Staff");

        studentButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        staffButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Open Student Dashboard
        studentButton.addActionListener(e -> {
            new StudentDashboard().setVisible(true);
        });

        // Open Staff Dashboard
        staffButton.addActionListener(e -> {
            new StaffDashboard().setVisible(true);
        });

        panel.add(Box.createVerticalStrut(90));
        panel.add(title);
        panel.add(Box.createVerticalStrut(10));
        panel.add(subtitle);
        panel.add(Box.createVerticalStrut(40));
        panel.add(studentButton);
        panel.add(Box.createVerticalStrut(15));
        panel.add(staffButton);

        frame.add(panel);
        frame.setVisible(true);
    }
}