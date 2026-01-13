package com.universityerp.ui;

import com.universityerp.model.User;
import com.universityerp.service.UserService;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.File;
import java.net.URL;
import java.sql.SQLException;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private UserService userService;

    // Theme Colors
    private final Color TEAL = new Color(0, 150, 136);       // Primary Brand Color
    private final Color TEXT_GRAY = new Color(100, 100, 100); // Subtext
    private final Color BG_WHITE = Color.WHITE;

    public LoginFrame() {
        super("University ERP");
        userService = new UserService();

        setSize(1000, 650);
        setMinimumSize(new Dimension(800, 500)); // Prevent making it too small
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Split Screen Layout (50% Image | 50% Form)
        setLayout(new GridLayout(1, 2));

        // =================================================================
        // 1. LEFT PANEL (Dynamic Resizing Image)
        // =================================================================
        JPanel leftPanel = createDynamicImagePanel();
        add(leftPanel);

        // =================================================================
        // 2. RIGHT PANEL (Modern Form)
        // =================================================================
        JPanel rightPanel = new JPanel();
        rightPanel.setBackground(BG_WHITE);
        rightPanel.setLayout(new GridBagLayout()); // Centers the form box

        // The Form Container (Holds the inputs)
        JPanel formBox = new JPanel();
        formBox.setLayout(new BoxLayout(formBox, BoxLayout.Y_AXIS));
        formBox.setBackground(BG_WHITE);
        formBox.setPreferredSize(new Dimension(380, 450)); // Fixed width for clean look

        // -- Header --
        JLabel title = new JLabel("University ERP");
        title.setFont(new Font("Segoe UI", Font.BOLD, 36));
        title.setForeground(new Color(40, 40, 40));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        // -- Inputs --
        JLabel userLbl = createLabel("Username");
        usernameField = createTextField();
        
        JLabel passLbl = createLabel("Password");
        passwordField = createPasswordField();

        // -- Buttons --
        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        btnPanel.setBackground(BG_WHITE);
        btnPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        JButton quitBtn = new JButton("Quit");
        styleSecondaryButton(quitBtn);
        quitBtn.addActionListener(e -> System.exit(0));

        JButton loginBtn = new JButton("Login");
        stylePrimaryButton(loginBtn);
        loginBtn.addActionListener(e -> authenticateUser());

        btnPanel.add(quitBtn);
        btnPanel.add(loginBtn);

        // -- Assembly (Adding Spacers for Breathing Room) --
        formBox.add(title);
        formBox.add(Box.createRigidArea(new Dimension(0, 50))); // Big spacer
        
        formBox.add(userLbl);
        formBox.add(Box.createRigidArea(new Dimension(0, 8)));
        formBox.add(usernameField);
        
        formBox.add(Box.createRigidArea(new Dimension(0, 25)));
        
        formBox.add(passLbl);
        formBox.add(Box.createRigidArea(new Dimension(0, 8)));
        formBox.add(passwordField);
        
        formBox.add(Box.createRigidArea(new Dimension(0, 40))); // Big spacer
        
        formBox.add(btnPanel);

        rightPanel.add(formBox); // Add box to the center of right panel
        add(rightPanel);

        // Allow "Enter" key to trigger login
        getRootPane().setDefaultButton(loginBtn);
    }

    // --- HELPER: Dynamic Image Panel ---
    private JPanel createDynamicImagePanel() {
        // This custom panel paints the image to fill the size
        return new JPanel() {
            private Image img;
            {
                try {
                    URL imgUrl = null;

                    // 1. Check Classpath (inside src or resources folder)
                    imgUrl = getClass().getResource("/login_bg.png");

                    // 2. Check Project Root (This is where you pasted it)
                    if (imgUrl == null) {
                        File f = new File("login_bg.png");
                        if (f.exists()) {
                            imgUrl = f.toURI().toURL();
                            System.out.println("Image found in Project Root!");
                        }
                    }

                    // 3. Check src/main/resources (Standard Maven/Gradle structure)
                    if (imgUrl == null) {
                        File f = new File("src/main/resources/login_bg.png");
                        if (f.exists()) {
                            imgUrl = f.toURI().toURL();
                        }
                    }

                    // Load the image if found
                    if (imgUrl != null) {
                        img = ImageIO.read(imgUrl);
                    } else {
                        System.err.println("Error: Could not find login_bg.png in Root, Src, or Resources.");
                    }

                } catch (Exception e) { 
                    e.printStackTrace(); 
                }
                setBackground(TEAL); // Fallback color
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (img != null) {
                    // Draw image to fill the ENTIRE panel, resizing automatically
                    g.drawImage(img, 0, 0, getWidth(), getHeight(), this);
                } else {
                    // Fallback Text
                    g.setColor(Color.WHITE);
                    g.setFont(new Font("Segoe UI", Font.BOLD, 24));
                    String text = "University ERP";
                    int x = (getWidth() - g.getFontMetrics().stringWidth(text)) / 2;
                    g.drawString(text, x, getHeight() / 2);
                }
            }
        };
    }

    // --- HELPER: Component Styling ---
    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(TEXT_GRAY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField createTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.putClientProperty("JTextField.placeholderText", "Enter here");
        field.putClientProperty("Component.arc", 10); // Round corners (FlatLaf)
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45)); // Taller input
        field.setPreferredSize(new Dimension(300, 45));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        return field;
    }

    private JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.putClientProperty("JTextField.placeholderText", "Enter password");
        field.putClientProperty("Component.arc", 10);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        field.setPreferredSize(new Dimension(300, 45));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        return field;
    }

    private void stylePrimaryButton(JButton btn) {
        btn.setBackground(TEAL);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("JButton.buttonType", "roundRect");
    }

    private void styleSecondaryButton(JButton btn) {
        btn.setBackground(Color.WHITE);
        btn.setForeground(TEXT_GRAY);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setBorder(new LineBorder(new Color(200,200,200), 1));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // --- AUTHENTICATION LOGIC ---
    private void authenticateUser() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        try {
            User user = userService.authenticate(username, password);
            if (user != null) {
                this.dispose();
                String role = user.getRole().toLowerCase();
                switch (role) {
                    case "admin": new AdminPanel(user).setVisible(true); break;
                    case "instructor": new InstructorPanel(user).setVisible(true); break;
                    case "student": new StudentPanel(user).setVisible(true); break;
                    default: JOptionPane.showMessageDialog(this, "Unknown Role");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Credentials", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Connection Error");
        }
    }
}