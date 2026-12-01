package com.college.attendance;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

class LoginFrame extends JFrame {

    private final JTextField username = new JTextField("admin");
    private final JPasswordField password = new JPasswordField();

    LoginFrame() {

        setTitle("Student Attendance Management System - Sign in");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 570);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.setBackground(Color.WHITE);

        // LEFT BRAND PANEL
        JPanel brand = new JPanel();
        brand.setBackground(new Color(31, 83, 145));
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(new EmptyBorder(70, 48, 50, 48));

        JLabel mark = new JLabel("SA");
        mark.setFont(new Font("Segoe UI", Font.BOLD, 42));
        mark.setForeground(Color.WHITE);

        JLabel title = new JLabel("<html>Student<br>Attendance<br>Management</html>");
        title.setFont(new Font("Segoe UI", Font.BOLD, 31));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel(
            "<html><div style='width:270px'>A simple and reliable way to manage student attendance, records and reports.</div></html>"
        );
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        sub.setForeground(new Color(220, 233, 250));

        brand.add(mark);
        brand.add(Box.createVerticalStrut(30));
        brand.add(title);
        brand.add(Box.createVerticalStrut(20));
        brand.add(sub);

        // RIGHT LOGIN PANEL
        JPanel form = new JPanel();
        form.setBackground(Color.WHITE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(90, 55, 70, 55));

        JLabel welcome = new JLabel("Welcome back");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 27));
        welcome.setForeground(new Color(35, 49, 68));

        JLabel helper = new JLabel("Sign in to continue to your dashboard");
        helper.setForeground(new Color(115, 128, 145));
        helper.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        styleField(username);
        styleField(password);

        // SIGN IN BUTTON
        JButton signIn = new JButton("Sign in");

        signIn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        signIn.setForeground(Color.WHITE);
        signIn.setBackground(new Color(37, 99, 235));

        signIn.setOpaque(true);
        signIn.setContentAreaFilled(true);
        signIn.setBorderPainted(false);
        signIn.setFocusPainted(false);

        signIn.setBorder(BorderFactory.createEmptyBorder(13, 20, 13, 20));
        signIn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        signIn.addMouseListener(new java.awt.event.MouseAdapter() {

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                signIn.setBackground(new Color(29, 78, 216));
                signIn.setForeground(Color.WHITE);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                signIn.setBackground(new Color(37, 99, 235));
                signIn.setForeground(Color.WHITE);
            }
        });

        JLabel hint = new JLabel(
            "<html><b>Demo account</b><br>Username: admin &nbsp; Password: admin123</html>"
        );
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        hint.setForeground(new Color(105, 119, 137));

        // ADD COMPONENTS
        form.add(welcome);
        form.add(Box.createVerticalStrut(8));
        form.add(helper);
        form.add(Box.createVerticalStrut(35));

        form.add(label("USERNAME"));
        form.add(Box.createVerticalStrut(7));
        form.add(username);
        form.add(Box.createVerticalStrut(18));

        form.add(label("PASSWORD"));
        form.add(Box.createVerticalStrut(7));
        form.add(password);
        form.add(Box.createVerticalStrut(25));

        signIn.setAlignmentX(Component.LEFT_ALIGNMENT);
        signIn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        form.add(signIn);
        form.add(Box.createVerticalStrut(25));
        form.add(hint);

        signIn.addActionListener(e -> doLogin());
        password.addActionListener(e -> doLogin());

        root.add(brand);
        root.add(form);

        setContentPane(root);
    }

    private JLabel label(String text) {

        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 11));
        l.setForeground(new Color(87, 102, 121));

        return l;
    }

    private void styleField(JTextField field) {

        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setForeground(new Color(35, 49, 68));
        field.setBackground(Color.WHITE);

        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 43));
        field.setPreferredSize(new Dimension(300, 43));

        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(218, 226, 236)),
            new EmptyBorder(8, 11, 8, 11)
        ));

        field.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void doLogin() {

        String user = username.getText().trim();
        String pass = new String(password.getPassword());

        try {

            if (AuthService.login(user, pass)) {

                dispose();
                new DashboardFrame(user).setVisible(true);

            } else {

                JOptionPane.showMessageDialog(
                    this,
                    "Incorrect username or password.",
                    "Sign in failed",
                    JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (RuntimeException ex) {

            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Database connection error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}