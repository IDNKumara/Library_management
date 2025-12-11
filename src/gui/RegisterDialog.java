package gui;

import services.AuthenticationServices;
import models.User;
import javax.swing.*;
import java.awt.*;

public class RegisterDialog extends JDialog {
    private AuthenticationServices authService;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JTextField nameField;
    private JTextField emailField;
    private JTextField contactField;
    private JComboBox<User.MembershipType> membershipCombo;

    public RegisterDialog(Frame parent, AuthenticationServices authService) {
        super(parent, "Register New Account", true);
        this.authService = authService;

        setSize(450, 500);
        setLocationRelativeTo(parent);
        setResizable(false);

        initializeUI();
    }

    private void initializeUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);

        // Title
        JLabel titleLabel = new JLabel("Create New Account", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));

        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        // Username
        addFormField(formPanel, gbc, row++, "Username:", usernameField = new JTextField(20));

        // Password
        addFormField(formPanel, gbc, row++, "Password:", passwordField = new JPasswordField(20));

        // Confirm Password
        addFormField(formPanel, gbc, row++, "Confirm Password:", confirmPasswordField = new JPasswordField(20));

        // Name
        addFormField(formPanel, gbc, row++, "Full Name:", nameField = new JTextField(20));

        // Email
        addFormField(formPanel, gbc, row++, "Email:", emailField = new JTextField(20));

        // Contact
        addFormField(formPanel, gbc, row++, "Contact Number:", contactField = new JTextField(20));

        // Membership Type
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.3;
        formPanel.add(new JLabel("Membership Type:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        membershipCombo = new JComboBox<>(User.MembershipType.values());
        formPanel.add(membershipCombo, gbc);

        // Info Label
        JLabel infoLabel = new JLabel("<html><small>Password must be at least 6 characters</small></html>");
        infoLabel.setForeground(Color.GRAY);
        gbc.gridx = 0;
        gbc.gridy = ++row;
        gbc.gridwidth = 2;
        formPanel.add(infoLabel, gbc);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(Color.WHITE);

        JButton registerBtn = new JButton("Register");
        registerBtn.setPreferredSize(new Dimension(120, 35));
        registerBtn.setBackground(new Color(92, 184, 92));
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setFocusPainted(false);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setPreferredSize(new Dimension(120, 35));
        cancelBtn.setBackground(new Color(217, 83, 79));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFocusPainted(false);

        buttonPanel.add(registerBtn);
        buttonPanel.add(cancelBtn);

        // Add to main panel
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Event Listeners
        registerBtn.addActionListener(e -> handleRegister());
        cancelBtn.addActionListener(e -> dispose());
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.3;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        panel.add(field, gbc);
    }

    private void handleRegister() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String contact = contactField.getText().trim();
        User.MembershipType type = (User.MembershipType) membershipCombo.getSelectedItem();

        // Validation
        if (username.isEmpty() || password.isEmpty() || name.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in all required fields!",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this,
                    "Password must be at least 6 characters long!",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this,
                    "Passwords do not match!",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Register
        boolean success = authService.register(username, password, confirmPassword,
                name, email, contact, type);

        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Registration successful!\nYou can now login with your credentials.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Registration failed!\nUsername might already be taken.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}