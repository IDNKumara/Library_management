
package gui;

import services.LibraryService;
import models.User;
import models.User.MembershipType;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UserManagementPanel extends JPanel {
    private LibraryService libraryService;
    private JTable userTable;
    private DefaultTableModel tableModel;

    public UserManagementPanel(LibraryService libraryService) {
        this.libraryService = libraryService;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        initializeUI();
        loadUsers();
    }

    private void initializeUI() {
        // Top panel - Title
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel titleLabel = new JLabel("User Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        topPanel.add(titleLabel);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadUsers());
        topPanel.add(refreshBtn);

        // Center panel - Table
        String[] columns = {"User ID", "Name", "Email", "Contact", "Type", "Borrowed Books"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        userTable = new JTable(tableModel);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(userTable);

        // Bottom panel - Buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton addBtn = new JButton("Add User");
        JButton updateBtn = new JButton("Update User");
        JButton deleteBtn = new JButton("Delete User");
        JButton viewBtn = new JButton("View Details");

        addBtn.addActionListener(e -> addUser());
        updateBtn.addActionListener(e -> updateUser());
        deleteBtn.addActionListener(e -> deleteUser());
        viewBtn.addActionListener(e -> viewUserDetails());

        bottomPanel.add(addBtn);
        bottomPanel.add(updateBtn);
        bottomPanel.add(deleteBtn);
        bottomPanel.add(viewBtn);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void loadUsers() {
        tableModel.setRowCount(0);
        List<User> users = libraryService.getAllUsers();
        for (User user : users) {
            Object[] row = {
                    user.getUserId(),
                    user.getName(),
                    user.getEmail(),
                    user.getContactNumber(),
                    user.getMembershipType(),
                    user.getBorrowedBooks().size()
            };
            tableModel.addRow(row);
        }
    }

    private void addUser() {
        JTextField nameField = new JTextField(20);
        JTextField emailField = new JTextField(20);
        JTextField contactField = new JTextField(20);
        JComboBox<MembershipType> typeCombo = new JComboBox<>(MembershipType.values());

        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Contact Number:"));
        panel.add(contactField);
        panel.add(new JLabel("Membership Type:"));
        panel.add(typeCombo);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New User",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String contact = contactField.getText().trim();
            MembershipType type = (MembershipType) typeCombo.getSelectedItem();

            if (name.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name and Email are required!",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String userId = libraryService.addUser(name, email, contact, type);
            loadUsers();

            String info = "User added successfully!\n\n" +
                    "User ID: " + userId + "\n" +
                    "Borrowing Limit: " + libraryService.getUser(userId).getBorrowingLimit() + " books\n" +
                    "Borrowing Period: " + libraryService.getUser(userId).getBorrowingDays() + " days";

            JOptionPane.showMessageDialog(this, info, "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void updateUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to update!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String userId = (String) tableModel.getValueAt(selectedRow, 0);
        User user = libraryService.getUser(userId);

        JTextField nameField = new JTextField(user.getName(), 20);
        JTextField emailField = new JTextField(user.getEmail(), 20);
        JTextField contactField = new JTextField(user.getContactNumber(), 20);

        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Contact Number:"));
        panel.add(contactField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Update User",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            boolean success = libraryService.updateUser(userId,
                    nameField.getText().trim(),
                    emailField.getText().trim(),
                    contactField.getText().trim());

            if (success) {
                loadUsers();
                JOptionPane.showMessageDialog(this, "User updated successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void viewUserDetails() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to view!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String userId = (String) tableModel.getValueAt(selectedRow, 0);
        User user = libraryService.getUser(userId);

        StringBuilder details = new StringBuilder();
        details.append("User ID: ").append(user.getUserId()).append("\n");
        details.append("Name: ").append(user.getName()).append("\n");
        details.append("Email: ").append(user.getEmail()).append("\n");
        details.append("Contact: ").append(user.getContactNumber()).append("\n");
        details.append("Membership Type: ").append(user.getMembershipType()).append("\n\n");

        details.append("--- Membership Benefits ---\n");
        details.append("Borrowing Limit: ").append(user.getBorrowingLimit()).append(" books\n");
        details.append("Borrowing Period: ").append(user.getBorrowingDays()).append(" days\n");
        details.append("Fine Rate: ");
        switch(user.getMembershipType()) {
            case STUDENT: details.append("LKR 50/day"); break;
            case FACULTY: details.append("LKR 20/day"); break;
            case GUEST: details.append("LKR 100/day"); break;
        }
        details.append("\n\n");

        details.append("Currently Borrowed: ").append(user.getBorrowedBooks().size()).append(" books\n");
        details.append("Available to Borrow: ")
                .append(user.getBorrowingLimit() - user.getBorrowedBooks().size())
                .append(" books");

        JOptionPane.showMessageDialog(this, details.toString(),
                "User Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to delete!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String userId = (String) tableModel.getValueAt(selectedRow, 0);
        String name = (String) tableModel.getValueAt(selectedRow, 1);
        User user = libraryService.getUser(userId);

        // Check if user has active borrowings
        if (!user.getBorrowedBooks().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Cannot delete user '" + name + "'!\n\n" +
                            "User has " + user.getBorrowedBooks().size() + " active borrowed book(s).\n" +
                            "Please ensure all books are returned before deleting the user.",
                    "Delete Not Allowed",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Confirm deletion
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete user:\n\n" +
                        "ID: " + userId + "\n" +
                        "Name: " + name + "\n\n" +
                        "This action cannot be undone!",
                "Confirm Delete User",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = libraryService.removeUser(userId);
            if (success) {
                loadUsers();
                JOptionPane.showMessageDialog(this,
                        "User '" + name + "' deleted successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to delete user. Please try again.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}