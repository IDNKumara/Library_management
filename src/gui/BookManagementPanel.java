
package gui;

import services.LibraryService;
import models.Book;
import patterns.builder.BookBuilder;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BookManagementPanel extends JPanel {
    private LibraryService libraryService;
    private JTable bookTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    
    public BookManagementPanel(LibraryService libraryService) {
        this.libraryService = libraryService;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        initializeUI();
        loadBooks();
    }
    
    private void initializeUI() {
        // Top panel - Search
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Search:"));
        searchField = new JTextField(20);
        JButton searchBtn = new JButton("Search");
        JButton refreshBtn = new JButton("Refresh");
        
        searchBtn.addActionListener(e -> searchBooks());
        refreshBtn.addActionListener(e -> loadBooks());
        
        topPanel.add(searchField);
        topPanel.add(searchBtn);
        topPanel.add(refreshBtn);
        
        // Center panel - Table
        String[] columns = {"Book ID", "Title", "Author", "Category", "ISBN", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        bookTable = new JTable(tableModel);
        bookTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(bookTable);
        
        // Bottom panel - Buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton addBtn = new JButton("Add Book");
        JButton updateBtn = new JButton("Update Book");
        JButton deleteBtn = new JButton("Delete Book");
        JButton viewBtn = new JButton("View Details");
        
        addBtn.addActionListener(e -> addBook());
        updateBtn.addActionListener(e -> updateBook());
        deleteBtn.addActionListener(e -> deleteBook());
        viewBtn.addActionListener(e -> viewBookDetails());
        
        bottomPanel.add(addBtn);
        bottomPanel.add(updateBtn);
        bottomPanel.add(deleteBtn);
        bottomPanel.add(viewBtn);
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void loadBooks() {
        tableModel.setRowCount(0);
        List<Book> books = libraryService.getAllBooks();
        for (Book book : books) {
            Object[] row = {
                book.getBookId(),
                book.getTitle(),
                book.getAuthor(),
                book.getCategory(),
                book.getIsbn(),
                book.getStateString()
            };
            tableModel.addRow(row);
        }
    }
    
    private void searchBooks() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            loadBooks();
            return;
        }
        
        tableModel.setRowCount(0);
        List<Book> books = libraryService.searchBooks(query);
        for (Book book : books) {
            Object[] row = {
                book.getBookId(),
                book.getTitle(),
                book.getAuthor(),
                book.getCategory(),
                book.getIsbn(),
                book.getStateString()
            };
            tableModel.addRow(row);
        }
    }
    
    private void addBook() {
        JTextField titleField = new JTextField(20);
        JTextField authorField = new JTextField(20);
        JTextField categoryField = new JTextField(20);
        JTextField isbnField = new JTextField(20);
        JTextField editionField = new JTextField(20);
        String[] features = {"Standard", "Featured", "Recommended", "Special Edition"};
        JComboBox<String> featureCombo = new JComboBox<>(features);
        
        JPanel panel = new JPanel(new GridLayout(6, 2, 5, 5));
        panel.add(new JLabel("Title:"));
        panel.add(titleField);
        panel.add(new JLabel("Author:"));
        panel.add(authorField);
        panel.add(new JLabel("Category:"));
        panel.add(categoryField);
        panel.add(new JLabel("ISBN:"));
        panel.add(isbnField);
        panel.add(new JLabel("Edition:"));
        panel.add(editionField);
        panel.add(new JLabel("Feature:"));
        panel.add(featureCombo);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Book", 
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            String category = categoryField.getText().trim();
            String isbn = isbnField.getText().trim();
            String edition = editionField.getText().trim();
            String feature = (String) featureCombo.getSelectedItem();
            
            if (title.isEmpty() || author.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Title and Author are required!", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Using Builder Pattern
            String bookId = libraryService.addBook(title, author, category, isbn);
            Book book = libraryService.getBook(bookId);
            if (!edition.isEmpty()) {
                book.setEdition(edition);
            }
            book.setFeature(feature);
            
            loadBooks();
            JOptionPane.showMessageDialog(this, "Book added successfully! ID: " + bookId, 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void updateBook() {
        int selectedRow = bookTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a book to update!", 
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String bookId = (String) tableModel.getValueAt(selectedRow, 0);
        Book book = libraryService.getBook(bookId);
        
        JTextField titleField = new JTextField(book.getTitle(), 20);
        JTextField authorField = new JTextField(book.getAuthor(), 20);
        JTextField categoryField = new JTextField(book.getCategory(), 20);
        JTextField isbnField = new JTextField(book.getIsbn(), 20);
        
        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.add(new JLabel("Title:"));
        panel.add(titleField);
        panel.add(new JLabel("Author:"));
        panel.add(authorField);
        panel.add(new JLabel("Category:"));
        panel.add(categoryField);
        panel.add(new JLabel("ISBN:"));
        panel.add(isbnField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Update Book", 
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            boolean success = libraryService.updateBook(bookId, 
                    titleField.getText().trim(),
                    authorField.getText().trim(),
                    categoryField.getText().trim(),
                    isbnField.getText().trim());
            
            if (success) {
                loadBooks();
                JOptionPane.showMessageDialog(this, "Book updated successfully!", 
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
    
    private void deleteBook() {
        int selectedRow = bookTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a book to delete!", 
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String bookId = (String) tableModel.getValueAt(selectedRow, 0);
        String title = (String) tableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to delete '" + title + "'?", 
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = libraryService.removeBook(bookId);
            if (success) {
                loadBooks();
                JOptionPane.showMessageDialog(this, "Book deleted successfully!", 
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Cannot delete book! It may be borrowed or reserved.", 
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void viewBookDetails() {
        int selectedRow = bookTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a book to view!", 
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String bookId = (String) tableModel.getValueAt(selectedRow, 0);
        Book book = libraryService.getBook(bookId);
        
        StringBuilder details = new StringBuilder();
        details.append("Book ID: ").append(book.getBookId()).append("\n");
        details.append("Title: ").append(book.getTitle()).append("\n");
        details.append("Author: ").append(book.getAuthor()).append("\n");
        details.append("Category: ").append(book.getCategory()).append("\n");
        details.append("ISBN: ").append(book.getIsbn()).append("\n");
        details.append("Status: ").append(book.getStateString()).append("\n");
        details.append("Feature: ").append(book.getFeature()).append("\n");
        if (book.getEdition() != null && !book.getEdition().isEmpty()) {
            details.append("Edition: ").append(book.getEdition()).append("\n");
        }
        details.append("Times Borrowed: ").append(book.getBorrowedHistory().size()).append("\n");
        
        JOptionPane.showMessageDialog(this, details.toString(), 
                "Book Details", JOptionPane.INFORMATION_MESSAGE);
    }
}