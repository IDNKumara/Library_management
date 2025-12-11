
package gui;

import services.LibraryService;
import models.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class ReportsPanel extends JPanel {
    private LibraryService libraryService;
    private JTextArea reportArea;
    private JComboBox<String> reportTypeCombo;
    
    public ReportsPanel(LibraryService libraryService) {
        this.libraryService = libraryService;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        initializeUI();
    }
    
    private void initializeUI() {
        // Top panel - Report selection
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel titleLabel = new JLabel("Library Reports");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        topPanel.add(titleLabel);
        
        topPanel.add(Box.createHorizontalStrut(20));
        topPanel.add(new JLabel("Select Report:"));
        
        String[] reportTypes = {
            "Most Borrowed Books",
            "Active Borrowers",
            "Overdue Books",
            "All Books Summary",
            "All Users Summary",
            "Current Borrowings"
        };
        reportTypeCombo = new JComboBox<>(reportTypes);
        topPanel.add(reportTypeCombo);
        
        JButton generateBtn = new JButton("Generate Report");
        generateBtn.addActionListener(e -> generateReport());
        topPanel.add(generateBtn);
        
        JButton clearBtn = new JButton("Clear");
        clearBtn.addActionListener(e -> reportArea.setText(""));
        topPanel.add(clearBtn);
        
        // Center panel - Report display
        reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(reportArea);
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void generateReport() {
        String reportType = (String) reportTypeCombo.getSelectedItem();
        StringBuilder report = new StringBuilder();
        
        report.append("=".repeat(80)).append("\n");
        report.append("   ").append(reportType.toUpperCase()).append("\n");
        report.append("   Generated: ").append(java.time.LocalDateTime.now()).append("\n");
        report.append("=".repeat(80)).append("\n\n");
        
        switch (reportType) {
            case "Most Borrowed Books":
                generateMostBorrowedReport(report);
                break;
            case "Active Borrowers":
                generateActiveBorrowersReport(report);
                break;
            case "Overdue Books":
                generateOverdueReport(report);
                break;
            case "All Books Summary":
                generateBooksSummaryReport(report);
                break;
            case "All Users Summary":
                generateUsersSummaryReport(report);
                break;
            case "Current Borrowings":
                generateCurrentBorrowingsReport(report);
                break;
        }
        
        report.append("\n").append("=".repeat(80)).append("\n");
        report.append("END OF REPORT\n");
        report.append("=".repeat(80)).append("\n");
        
        reportArea.setText(report.toString());
        reportArea.setCaretPosition(0);
    }
    
    private void generateMostBorrowedReport(StringBuilder report) {
        Map<String, Integer> mostBorrowed = libraryService.getMostBorrowedBooks();
        
        report.append("Top 10 Most Borrowed Books:\n");
        report.append("-".repeat(80)).append("\n");
        report.append(String.format("%-5s %-50s %s\n", "Rank", "Book Title", "Times Borrowed"));
        report.append("-".repeat(80)).append("\n");
        
        int rank = 1;
        for (Map.Entry<String, Integer> entry : mostBorrowed.entrySet()) {
            report.append(String.format("%-5d %-50s %d\n", 
                    rank++, 
                    truncate(entry.getKey(), 50), 
                    entry.getValue()));
        }
        
        if (mostBorrowed.isEmpty()) {
            report.append("No borrowing history available.\n");
        }
    }
    
    private void generateActiveBorrowersReport(StringBuilder report) {
        Map<String, Integer> activeBorrowers = libraryService.getActiveBorrowers();
        
        report.append("Active Borrowers (Currently have borrowed books):\n");
        report.append("-".repeat(80)).append("\n");
        report.append(String.format("%-30s %s\n", "User Name", "Books Currently Borrowed"));
        report.append("-".repeat(80)).append("\n");
        
        for (Map.Entry<String, Integer> entry : activeBorrowers.entrySet()) {
            report.append(String.format("%-30s %d\n", 
                    truncate(entry.getKey(), 30), 
                    entry.getValue()));
        }
        
        if (activeBorrowers.isEmpty()) {
            report.append("No active borrowers at this time.\n");
        }
        
        report.append("\nTotal Active Borrowers: ").append(activeBorrowers.size()).append("\n");
    }
    
    private void generateOverdueReport(StringBuilder report) {
        List<BorrowRecord> overdueRecords = libraryService.getOverdueRecords();
        
        report.append("Overdue Books Report:\n");
        report.append("-".repeat(80)).append("\n");
        report.append(String.format("%-10s %-10s %-30s %-15s %s\n", 
                "Record ID", "User ID", "Book Title", "Days Overdue", "Fine (LKR)"));
        report.append("-".repeat(80)).append("\n");
        
        double totalFines = 0.0;
        for (BorrowRecord record : overdueRecords) {
            User user = libraryService.getUser(record.getUserId());
            Book book = libraryService.getBook(record.getBookId());
            int daysOverdue = record.getDaysOverdue();
            double fine = user.calculateFine(daysOverdue);
            totalFines += fine;
            
            report.append(String.format("%-10s %-10s %-30s %-15d %.2f\n",
                    record.getRecordId(),
                    user.getUserId(),
                    truncate(book.getTitle(), 30),
                    daysOverdue,
                    fine));
        }
        
        if (overdueRecords.isEmpty()) {
            report.append("No overdue books. Great!\n");
        } else {
            report.append("-".repeat(80)).append("\n");
            report.append(String.format("Total Overdue Books: %d\n", overdueRecords.size()));
            report.append(String.format("Total Fines: LKR %.2f\n", totalFines));
        }
    }
    
    private void generateBooksSummaryReport(StringBuilder report) {
        List<Book> books = libraryService.getAllBooks();
        
        int available = 0, borrowed = 0, reserved = 0;
        
        for (Book book : books) {
            String state = book.getStateString();
            if ("Available".equals(state)) available++;
            else if ("Borrowed".equals(state)) borrowed++;
            else if ("Reserved".equals(state)) reserved++;
        }
        
        report.append("Books Inventory Summary:\n");
        report.append("-".repeat(80)).append("\n");
        report.append(String.format("Total Books: %d\n", books.size()));
        report.append(String.format("Available: %d\n", available));
        report.append(String.format("Borrowed: %d\n", borrowed));
        report.append(String.format("Reserved: %d\n", reserved));
        report.append("-".repeat(80)).append("\n\n");
        
        report.append("Books by Category:\n");
        report.append("-".repeat(80)).append("\n");
        
        Map<String, Long> categoryCounts = books.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        Book::getCategory, 
                        java.util.stream.Collectors.counting()));
        
        for (Map.Entry<String, Long> entry : categoryCounts.entrySet()) {
            report.append(String.format("%-30s : %d books\n", entry.getKey(), entry.getValue()));
        }
    }
    
    private void generateUsersSummaryReport(StringBuilder report) {
        List<User> users = libraryService.getAllUsers();
        
        int students = 0, faculty = 0, guests = 0;
        int totalBorrowed = 0;
        
        for (User user : users) {
            switch (user.getMembershipType()) {
                case STUDENT: students++; break;
                case FACULTY: faculty++; break;
                case GUEST: guests++; break;
            }
            totalBorrowed += user.getBorrowedBooks().size();
        }
        
        report.append("Users Summary:\n");
        report.append("-".repeat(80)).append("\n");
        report.append(String.format("Total Users: %d\n", users.size()));
        report.append(String.format("Students: %d\n", students));
        report.append(String.format("Faculty: %d\n", faculty));
        report.append(String.format("Guests: %d\n", guests));
        report.append("-".repeat(80)).append("\n");
        report.append(String.format("Total Books Currently Borrowed: %d\n", totalBorrowed));
        report.append(String.format("Average Books per Active User: %.2f\n", 
                totalBorrowed > 0 ? (double) totalBorrowed / users.size() : 0.0));
    }
    
    private void generateCurrentBorrowingsReport(StringBuilder report) {
        List<BorrowRecord> activeRecords = libraryService.getActiveBorrowRecords();
        
        report.append("Current Borrowings:\n");
        report.append("-".repeat(80)).append("\n");
        report.append(String.format("%-10s %-15s %-30s %-12s %-12s\n", 
                "Record ID", "User", "Book Title", "Borrow Date", "Due Date"));
        report.append("-".repeat(80)).append("\n");
        
        for (BorrowRecord record : activeRecords) {
            User user = libraryService.getUser(record.getUserId());
            Book book = libraryService.getBook(record.getBookId());
            
            report.append(String.format("%-10s %-15s %-30s %-12s %-12s\n",
                    record.getRecordId(),
                    truncate(user.getName(), 15),
                    truncate(book.getTitle(), 30),
                    record.getBorrowDate().toString(),
                    record.getDueDate().toString()));
        }
        
        if (activeRecords.isEmpty()) {
            report.append("No books currently borrowed.\n");
        } else {
            report.append("-".repeat(80)).append("\n");
            report.append(String.format("Total Active Borrowings: %d\n", activeRecords.size()));
        }
    }
    
    private String truncate(String str, int maxLength) {
        if (str == null) return "";
        return str.length() > maxLength ? str.substring(0, maxLength - 3) + "..." : str;
    }
}