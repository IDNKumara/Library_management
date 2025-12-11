package gui;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import models.*;
import patterns.command.*;
import services.LibraryService;

public class ReservationPanel extends JPanel {
    private LibraryService libraryService;
    private CommandInvoker commandInvoker;
    private JTable reservationTable;
    private DefaultTableModel tableModel;
    
    public ReservationPanel(LibraryService libraryService, CommandInvoker commandInvoker) {
        this.libraryService = libraryService;
        this.commandInvoker = commandInvoker;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        initializeUI();
        loadReservations();
    }
    
    private void initializeUI() {
        // Top panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel titleLabel = new JLabel("Book Reservations");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        topPanel.add(titleLabel);
        
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadReservations());
        topPanel.add(refreshBtn);
        
        // Center panel - Table
        String[] columns = {"Reservation ID", "User ID", "User Name", "Book ID", "Book Title", "Reservation Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        reservationTable = new JTable(tableModel);
        reservationTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(reservationTable);
        
        // Bottom panel - Buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton reserveBtn = new JButton("Reserve Book");
        JButton cancelBtn = new JButton("Cancel Reservation");
        JButton viewDetailsBtn = new JButton("View Details");
        
        reserveBtn.addActionListener(e -> reserveBook());
        cancelBtn.addActionListener(e -> cancelReservation());
        viewDetailsBtn.addActionListener(e -> viewDetails());
        
        bottomPanel.add(reserveBtn);
        bottomPanel.add(cancelBtn);
        bottomPanel.add(viewDetailsBtn);
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void loadReservations() {
        tableModel.setRowCount(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        
        for (User user : libraryService.getAllUsers()) {
            List<Reservation> reservations = libraryService.getUserReservations(user.getUserId());
            for (Reservation reservation : reservations) {
                Book book = libraryService.getBook(reservation.getBookId());
                if (book != null) {
                    Object[] row = {
                        reservation.getReservationId(),
                        user.getUserId(),
                        user.getName(),
                        book.getBookId(),
                        book.getTitle(),
                        reservation.getReservationDate().format(formatter),
                        reservation.isActive() ? "Active" : "Inactive"
                    };
                    tableModel.addRow(row);
                }
            }
        }
    }
    
    private void reserveBook() {
        // Get users
        List<User> users = libraryService.getAllUsers();
        if (users.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No users available!", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Get books that can be reserved (borrowed books)
        List<Book> allBooks = libraryService.getAllBooks();
        List<Book> reservableBooks = allBooks.stream()
                .filter(Book::canReserve)
                .toList();
        
        if (reservableBooks.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                    "No books available for reservation!\nOnly borrowed books can be reserved.", 
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // Create selection dialog
        JComboBox<String> userCombo = new JComboBox<>();
        for (User user : users) {
            userCombo.addItem(user.getUserId() + " - " + user.getName());
        }
        
        JComboBox<String> bookCombo = new JComboBox<>();
        for (Book book : reservableBooks) {
            bookCombo.addItem(book.getBookId() + " - " + book.getTitle() + " (" + book.getStateString() + ")");
        }
        
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        panel.add(new JLabel("Select User:"));
        panel.add(userCombo);
        panel.add(new JLabel("Select Book:"));
        panel.add(bookCombo);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Reserve Book", 
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            String userSelection = (String) userCombo.getSelectedItem();
            String bookSelection = (String) bookCombo.getSelectedItem();
            
            String userId = userSelection.split(" - ")[0];
            String bookId = bookSelection.split(" - ")[0];
            
            // Use Command Pattern
            ReserveCommand command = new ReserveCommand(libraryService, userId, bookId);
            commandInvoker.executeCommand(command);
            
            loadReservations();
            JOptionPane.showMessageDialog(this, 
                    "Book reserved successfully!\nYou will be notified when the book becomes available.", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void cancelReservation() {
        int selectedRow = reservationTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a reservation to cancel!", 
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String reservationId = (String) tableModel.getValueAt(selectedRow, 0);
        String bookTitle = (String) tableModel.getValueAt(selectedRow, 4);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
                "Cancel reservation for: " + bookTitle + "?", 
                "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            // Use Command Pattern
            CancelReservationCommand command = new CancelReservationCommand(libraryService, reservationId);
            commandInvoker.executeCommand(command);
            
            loadReservations();
            JOptionPane.showMessageDialog(this, "Reservation cancelled successfully!", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void viewDetails() {
        int selectedRow = reservationTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a reservation to view!", 
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String reservationId = (String) tableModel.getValueAt(selectedRow, 0);
        String userId = (String) tableModel.getValueAt(selectedRow, 1);
        String bookId = (String) tableModel.getValueAt(selectedRow, 3);
        
        User user = libraryService.getUser(userId);
        Book book = libraryService.getBook(bookId);
        
        // Find the reservation
        Reservation reservation = null;
        for (Reservation res : libraryService.getUserReservations(userId)) {
            if (res.getReservationId().equals(reservationId)) {
                reservation = res;
                break;
            }
        }
        
        if (reservation == null) {
            return;
        }
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        
        StringBuilder details = new StringBuilder();
        details.append("=== Reservation Details ===\n\n");
        details.append("Reservation ID: ").append(reservation.getReservationId()).append("\n\n");
        
        details.append("--- User Information ---\n");
        details.append("User ID: ").append(user.getUserId()).append("\n");
        details.append("Name: ").append(user.getName()).append("\n");
        details.append("Email: ").append(user.getEmail()).append("\n");
        details.append("Membership: ").append(user.getMembershipType()).append("\n\n");
        
        details.append("--- Book Information ---\n");
        details.append("Book ID: ").append(book.getBookId()).append("\n");
        details.append("Title: ").append(book.getTitle()).append("\n");
        details.append("Author: ").append(book.getAuthor()).append("\n");
        details.append("Current Status: ").append(book.getStateString()).append("\n\n");
        
        details.append("--- Reservation Details ---\n");
        details.append("Reserved On: ").append(reservation.getReservationDate().format(formatter)).append("\n");
        details.append("Status: ").append(reservation.isActive() ? "Active" : "Inactive").append("\n");
        
        if (reservation.isActive()) {
            details.append("\n📢 You will be notified when this book becomes available!");
        }
        
        JOptionPane.showMessageDialog(this, details.toString(), 
                "Reservation Details", JOptionPane.INFORMATION_MESSAGE);
    }
}