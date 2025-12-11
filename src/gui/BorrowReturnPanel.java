package gui;

import services.LibraryService;
import models.*;
import patterns.command.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BorrowReturnPanel extends JPanel {
    private LibraryService libraryService;
    private CommandInvoker commandInvoker;
    private JTable borrowTable;
    private DefaultTableModel tableModel;
    
    public BorrowReturnPanel(LibraryService libraryService, CommandInvoker commandInvoker) {
        this.libraryService = libraryService;
        this.commandInvoker = commandInvoker;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        initializeUI();
        loadBorrowRecords();
    }
    
    private void initializeUI() {
        // Top panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel titleLabel = new JLabel("Borrow & Return Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        topPanel.add(titleLabel);
        
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadBorrowRecords());
        topPanel.add(refreshBtn);
        
        // Center panel - Table
        String[] columns = {"Record ID", "User ID", "Book ID", "Borrow Date", "Due Date", "Status", "Days Overdue", "Fine (LKR)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        borrowTable = new JTable(tableModel);
        borrowTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(borrowTable);
        
        // Bottom panel - Buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton borrowBtn = new JButton("Borrow Book");
        JButton returnBtn = new JButton("Return Book");
        JButton viewDetailsBtn = new JButton("View Details");
        JButton undoBtn = new JButton("Undo Last Action");
        
        borrowBtn.addActionListener(e -> borrowBook());
        returnBtn.addActionListener(e -> returnBook());
        viewDetailsBtn.addActionListener(e -> viewDetails());
        undoBtn.addActionListener(e -> undoLastAction());
        
        bottomPanel.add(borrowBtn);
        bottomPanel.add(returnBtn);
        bottomPanel.add(viewDetailsBtn);
        bottomPanel.add(undoBtn);
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void loadBorrowRecords() {
        tableModel.setRowCount(0);
        List<BorrowRecord> records = libraryService.getActiveBorrowRecords();
        for (BorrowRecord record : records) {
            User user = libraryService.getUser(record.getUserId());
            int daysOverdue = record.getDaysOverdue();
            double fine = daysOverdue > 0 && user != null ? user.calculateFine(daysOverdue) : 0.0;
            
            Object[] row = {
                record.getRecordId(),
                record.getUserId(),
                record.getBookId(),
                record.getBorrowDate().toString(),
                record.getDueDate().toString(),
                record.isReturned() ? "Returned" : (daysOverdue > 0 ? "OVERDUE" : "Active"),
                daysOverdue > 0 ? daysOverdue : "-",
                fine > 0 ? String.format("%.2f", fine) : "-"
            };
            tableModel.addRow(row);
        }
    }
    
    private void borrowBook() {
        // Get available users
        List<User> users = libraryService.getAllUsers();
        if (users.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No users available!", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Get available books
        List<Book> allBooks = libraryService.getAllBooks();
        List<Book> availableBooks = allBooks.stream()
                .filter(Book::canBorrow)
                .toList();
        
        if (availableBooks.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No books available for borrowing!", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Create selection dialog
        JComboBox<String> userCombo = new JComboBox<>();
        for (User user : users) {
            userCombo.addItem(user.getUserId() + " - " + user.getName());
        }
        
        JComboBox<String> bookCombo = new JComboBox<>();
        for (Book book : availableBooks) {
            bookCombo.addItem(book.getBookId() + " - " + book.getTitle());
        }
        
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        panel.add(new JLabel("Select User:"));
        panel.add(userCombo);
        panel.add(new JLabel("Select Book:"));
        panel.add(bookCombo);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Borrow Book", 
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            String userSelection = (String) userCombo.getSelectedItem();
            String bookSelection = (String) bookCombo.getSelectedItem();
            
            String userId = userSelection.split(" - ")[0];
            String bookId = bookSelection.split(" - ")[0];
            
            User user = libraryService.getUser(userId);
            
            if (!user.canBorrowMore()) {
                JOptionPane.showMessageDialog(this, 
                        "User has reached borrowing limit of " + user.getBorrowingLimit() + " books!", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Use Command Pattern
            BorrowCommand command = new BorrowCommand(libraryService, userId, bookId);
            commandInvoker.executeCommand(command);
            
            loadBorrowRecords();
            JOptionPane.showMessageDialog(this, 
                    "Book borrowed successfully!\nDue date: " + user.getBorrowingDays() + " days from now", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void returnBook() {
        int selectedRow = borrowTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a borrow record!", 
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String recordId = (String) tableModel.getValueAt(selectedRow, 0);
        String status = (String) tableModel.getValueAt(selectedRow, 5);
        
        if ("Returned".equals(status)) {
            JOptionPane.showMessageDialog(this, "This book has already been returned!", 
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        BorrowRecord record = libraryService.getBorrowRecord(recordId);
        User user = libraryService.getUser(record.getUserId());
        Book book = libraryService.getBook(record.getBookId());
        
        int daysOverdue = record.getDaysOverdue();
        double fine = daysOverdue > 0 ? user.calculateFine(daysOverdue) : 0.0;
        
        String message = "Return book: " + book.getTitle() + "?\n\n";
        if (daysOverdue > 0) {
            message += "WARNING: This book is " + daysOverdue + " days overdue!\n";
            message += "Fine: LKR " + String.format("%.2f", fine);
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, message, 
                "Confirm Return", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            // Use Command Pattern
            ReturnCommand command = new ReturnCommand(libraryService, recordId);
            commandInvoker.executeCommand(command);
            
            loadBorrowRecords();
            
            String successMsg = "Book returned successfully!";
            if (fine > 0) {
                successMsg += "\n\nFine collected: LKR " + String.format("%.2f", fine);
            }
            JOptionPane.showMessageDialog(this, successMsg, 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void viewDetails() {
        int selectedRow = borrowTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a borrow record!", 
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String recordId = (String) tableModel.getValueAt(selectedRow, 0);
        BorrowRecord record = libraryService.getBorrowRecord(recordId);
        User user = libraryService.getUser(record.getUserId());
        Book book = libraryService.getBook(record.getBookId());
        
        StringBuilder details = new StringBuilder();
        details.append("=== Borrow Record Details ===\n\n");
        details.append("Record ID: ").append(record.getRecordId()).append("\n\n");
        
        details.append("--- User Information ---\n");
        details.append("User ID: ").append(user.getUserId()).append("\n");
        details.append("Name: ").append(user.getName()).append("\n");
        details.append("Membership: ").append(user.getMembershipType()).append("\n\n");
        
        details.append("--- Book Information ---\n");
        details.append("Book ID: ").append(book.getBookId()).append("\n");
        details.append("Title: ").append(book.getTitle()).append("\n");
        details.append("Author: ").append(book.getAuthor()).append("\n\n");
        
        details.append("--- Borrow Details ---\n");
        details.append("Borrow Date: ").append(record.getBorrowDate()).append("\n");
        details.append("Due Date: ").append(record.getDueDate()).append("\n");
        
        int daysOverdue = record.getDaysOverdue();
        if (daysOverdue > 0) {
            double fine = user.calculateFine(daysOverdue);
            details.append("\n⚠️ OVERDUE: ").append(daysOverdue).append(" days\n");
            details.append("Fine: LKR ").append(String.format("%.2f", fine));
        } else {
            details.append("Status: On Time");
        }
        
        JOptionPane.showMessageDialog(this, details.toString(), 
                "Record Details", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void undoLastAction() {
        List<Command> history = commandInvoker.getCommandHistory();
        if (history.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No actions to undo!", 
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        Command lastCommand = history.get(history.size() - 1);
        int confirm = JOptionPane.showConfirmDialog(this, 
                "Undo last action: " + lastCommand.getDescription() + "?", 
                "Confirm Undo", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            commandInvoker.undoLastCommand();
            loadBorrowRecords();
            JOptionPane.showMessageDialog(this, "Action undone successfully!", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}