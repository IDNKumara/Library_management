package gui;

import services.LibraryService;
import services.AuthenticationServices;
import patterns.command.CommandInvoker;
import javax.swing.*;
import java.awt.*;

public class LibraryGUI extends JFrame {
    private LibraryService libraryService;
    private AuthenticationServices authService;
    private CommandInvoker commandInvoker;
    private JTabbedPane tabbedPane;
    
    // Panels
    private BookManagementPanel bookPanel;
    private UserManagementPanel userPanel;
    private BorrowReturnPanel borrowReturnPanel;
    private ReservationPanel reservationPanel;
    private ReportsPanel reportsPanel;
    private DateSimulatorPanel dateSimulatorPanel;
    
    public LibraryGUI(LibraryService libraryService, AuthenticationServices authService) {
        this.libraryService = libraryService;
        this.authService = authService;
        commandInvoker = new CommandInvoker();
        
        setTitle("Smart Library Management System - " + 
                (authService.isLibrarian() ? "Librarian Mode" : "Member Mode"));
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initializeUI();
    }
    
    private void initializeUI() {
        tabbedPane = new JTabbedPane();
        
        // Initialize panels
        bookPanel = new BookManagementPanel(libraryService);
        userPanel = new UserManagementPanel(libraryService);
        borrowReturnPanel = new BorrowReturnPanel(libraryService, commandInvoker);
        reservationPanel = new ReservationPanel(libraryService, commandInvoker);
        reportsPanel = new ReportsPanel(libraryService);
        dateSimulatorPanel = new DateSimulatorPanel(libraryService);
        
        // Add tabs based on role
        tabbedPane.addTab("Books", createIcon("📚"), bookPanel, "Manage Books");
        
        if (authService.isLibrarian()) {
            // Librarian has access to all features
            tabbedPane.addTab("Users", createIcon("👥"), userPanel, "Manage Users");
            tabbedPane.addTab("Borrow/Return", createIcon("📖"), borrowReturnPanel, "Borrow and Return Books");
            tabbedPane.addTab("Reservations", createIcon("📅"), reservationPanel, "Book Reservations");
            tabbedPane.addTab("Reports", createIcon("📊"), reportsPanel, "View Reports");
            tabbedPane.addTab("Date Simulator", createIcon("📆"), dateSimulatorPanel, "Test Penalty Fees");
        } else {
            // Members have limited access
            tabbedPane.addTab("My Borrowings", createIcon("📖"), borrowReturnPanel, "My Borrowed Books");
            tabbedPane.addTab("My Reservations", createIcon("📅"), reservationPanel, "My Reservations");
        }
        
        add(tabbedPane);
        
        // Menu bar
        createMenuBar();
    }
    
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        // File Menu
        JMenu fileMenu = new JMenu("File");
        
        JMenuItem profileItem = new JMenuItem("My Profile");
        profileItem.addActionListener(e -> showProfile());
        
        JMenuItem changePasswordItem = new JMenuItem("Change Password");
        changePasswordItem.addActionListener(e -> changePassword());
        
        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.addActionListener(e -> logout());
        
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        
        fileMenu.add(profileItem);
        fileMenu.add(changePasswordItem);
        fileMenu.addSeparator();
        fileMenu.add(logoutItem);
        fileMenu.add(exitItem);
        
        // Notification Menu (Only for librarians)
        if (authService.isLibrarian()) {
            JMenu notificationMenu = new JMenu("Notifications");
            JMenuItem checkOverdueItem = new JMenuItem("Check Overdue Books");
            checkOverdueItem.addActionListener(e -> {
                libraryService.checkOverdueBooks();
                JOptionPane.showMessageDialog(this, "Overdue notifications sent!", "Success", JOptionPane.INFORMATION_MESSAGE);
            });
            
            JMenuItem checkDueDateItem = new JMenuItem("Check Due Date Reminders");
            checkDueDateItem.addActionListener(e -> {
                libraryService.checkDueDateReminders();
                JOptionPane.showMessageDialog(this, "Due date reminders sent!", "Success", JOptionPane.INFORMATION_MESSAGE);
            });
            
            notificationMenu.add(checkOverdueItem);
            notificationMenu.add(checkDueDateItem);
            menuBar.add(notificationMenu);
        }
        
        // Help Menu
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> showAbout());
        helpMenu.add(aboutItem);
        
        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
    }
    
    private void showProfile() {
        StringBuilder profile = new StringBuilder();
        profile.append("=== Account Information ===\n\n");
        profile.append("Username: ").append(authService.getCurrentAccount().getUsername()).append("\n");
        profile.append("Role: ").append(authService.getCurrentAccount().getRole()).append("\n");
        profile.append("Account Created: ").append(authService.getCurrentAccount().getCreatedAt()).append("\n");
        
        if (authService.isMember() && authService.getCurrentUser() != null) {
            profile.append("\n=== User Information ===\n\n");
            profile.append("Name: ").append(authService.getCurrentUser().getName()).append("\n");
            profile.append("Email: ").append(authService.getCurrentUser().getEmail()).append("\n");
            profile.append("Contact: ").append(authService.getCurrentUser().getContactNumber()).append("\n");
            profile.append("Membership Type: ").append(authService.getCurrentUser().getMembershipType()).append("\n");
            profile.append("Books Borrowed: ").append(authService.getCurrentUser().getBorrowedBooks().size()).append("\n");
            profile.append("Borrowing Limit: ").append(authService.getCurrentUser().getBorrowingLimit()).append("\n");
        }
        
        JOptionPane.showMessageDialog(this, profile.toString(), "My Profile", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void changePassword() {
        JPasswordField oldPasswordField = new JPasswordField(20);
        JPasswordField newPasswordField = new JPasswordField(20);
        JPasswordField confirmPasswordField = new JPasswordField(20);
        
        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.add(new JLabel("Old Password:"));
        panel.add(oldPasswordField);
        panel.add(new JLabel("New Password:"));
        panel.add(newPasswordField);
        panel.add(new JLabel("Confirm Password:"));
        panel.add(confirmPasswordField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Change Password", 
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            String oldPassword = new String(oldPasswordField.getPassword());
            String newPassword = new String(newPasswordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());
            
            if (!newPassword.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(this, "New passwords do not match!", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (authService.changePassword(oldPassword, newPassword)) {
                JOptionPane.showMessageDialog(this, "Password changed successfully!", 
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to change password. Check your old password.", 
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to logout?", 
                "Confirm Logout", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            authService.logout();
            dispose();
            SwingUtilities.invokeLater(() -> {
                LoginFrame loginFrame = new LoginFrame(libraryService);
                loginFrame.setVisible(true);
            });
        }
    }
    
    private void showAbout() {
        String message = "Smart Library Management System\n\n" +
                        "Design Patterns Used:\n" +
                        "• Observer Pattern - Notifications\n" +
                        "• Strategy Pattern - Fine Calculation\n" +
                        "• State Pattern - Book States\n" +
                        "• Builder Pattern - Book Creation\n" +
                        "• Command Pattern - Operations Logging\n" +
                        "• Decorator Pattern - Book Features\n\n" +
                        "Features:\n" +
                        "• User Authentication & Authorization\n" +
                        "• Role-based Access Control\n" +
                        "• Book Management\n" +
                        "• Borrowing & Returning\n" +
                        "• Reservations\n" +
                        "• Automated Notifications\n" +
                        "• Comprehensive Reports\n\n" +
                        "Version 2.0";
        JOptionPane.showMessageDialog(this, message, "About SLMS", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private Icon createIcon(String emoji) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                g.setFont(new Font("Arial", Font.PLAIN, 20));
                g.drawString(emoji, x, y + 15);
            }
            
            @Override
            public int getIconWidth() { return 24; }
            @Override
            public int getIconHeight() { return 24; }
        };
    }
}