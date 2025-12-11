package gui;

import utils.DateSimulator;
import services.LibraryService;
import models.BorrowRecord;
import models.User;
import models.Book;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DateSimulatorPanel extends JPanel {
    private LibraryService libraryService;
    private JLabel currentDateLabel;
    private JLabel simulatedDateLabel;
    private JLabel statusLabel;
    private JSpinner dateSpinner;
    private JCheckBox enableSimulationCheckBox;
    private JTable penaltyTable;
    private DefaultTableModel tableModel;
    private DateTimeFormatter dateFormatter;
    
    public DateSimulatorPanel(LibraryService libraryService) {
        this.libraryService = libraryService;
        this.dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        initializeUI();
        updateDisplay();
    }
    
    private void initializeUI() {
        // Top Panel - Date Controls
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(BorderFactory.createTitledBorder("Date Simulation Control"));
        
        JPanel infoPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        currentDateLabel = new JLabel("Real Date: " + LocalDate.now().format(dateFormatter));
        currentDateLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        simulatedDateLabel = new JLabel("Simulated Date: Not Active");
        simulatedDateLabel.setFont(new Font("Arial", Font.BOLD, 14));
        simulatedDateLabel.setForeground(new Color(0, 100, 0));
        
        statusLabel = new JLabel("Status: Using Real Date");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        
        infoPanel.add(currentDateLabel);
        infoPanel.add(simulatedDateLabel);
        infoPanel.add(statusLabel);
        
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        
        enableSimulationCheckBox = new JCheckBox("Enable Date Simulation");
        enableSimulationCheckBox.setFont(new Font("Arial", Font.BOLD, 12));
        enableSimulationCheckBox.addActionListener(e -> toggleSimulation());
        
        JLabel dateLabel = new JLabel("Set Date:");
        
        // Date Spinner
        SpinnerDateModel dateModel = new SpinnerDateModel();
        dateSpinner = new JSpinner(dateModel);
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(dateEditor);
        dateSpinner.setPreferredSize(new Dimension(150, 25));
        dateSpinner.addChangeListener(e -> updateSimulatedDate());
        
        JButton todayButton = new JButton("Today");
        todayButton.addActionListener(e -> setToday());
        
        JButton add7DaysButton = new JButton("+7 Days");
        add7DaysButton.addActionListener(e -> addDays(7));
        
        JButton add14DaysButton = new JButton("+14 Days");
        add14DaysButton.addActionListener(e -> addDays(14));
        
        JButton add30DaysButton = new JButton("+30 Days");
        add30DaysButton.addActionListener(e -> addDays(30));
        
        JButton resetButton = new JButton("Reset");
        resetButton.addActionListener(e -> resetSimulation());
        
        controlPanel.add(enableSimulationCheckBox);
        controlPanel.add(dateLabel);
        controlPanel.add(dateSpinner);
        controlPanel.add(todayButton);
        controlPanel.add(add7DaysButton);
        controlPanel.add(add14DaysButton);
        controlPanel.add(add30DaysButton);
        controlPanel.add(resetButton);
        
        topPanel.add(infoPanel, BorderLayout.NORTH);
        topPanel.add(controlPanel, BorderLayout.CENTER);
        
        // Center Panel - Penalty Preview Table
        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.setBorder(BorderFactory.createTitledBorder("Penalty Fee Preview"));
        
        String[] columns = {"Record ID", "User", "Book", "Borrow Date", "Due Date", "Days Overdue", "Fine Rate", "Total Fine (LKR)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        penaltyTable = new JTable(tableModel);
        penaltyTable.setFont(new Font("Monospaced", Font.PLAIN, 11));
        penaltyTable.getColumnModel().getColumn(7).setPreferredWidth(120);
        
        JScrollPane scrollPane = new JScrollPane(penaltyTable);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Bottom Panel - Action Buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton refreshButton = new JButton("🔄 Refresh Penalties");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 12));
        refreshButton.addActionListener(e -> updateDisplay());
        
        JButton calculateAllButton = new JButton("💰 Calculate All Fines");
        calculateAllButton.setFont(new Font("Arial", Font.BOLD, 12));
        calculateAllButton.addActionListener(e -> calculateAllFines());
        
        JButton exportButton = new JButton("📊 Export Report");
        exportButton.addActionListener(e -> exportPenaltyReport());
        
        bottomPanel.add(refreshButton);
        bottomPanel.add(calculateAllButton);
        bottomPanel.add(exportButton);
        
        // Info Panel
        JPanel infoBottomPanel = new JPanel(new BorderLayout());
        JTextArea infoText = new JTextArea(
            "📌 How to Use:\n" +
            "1. Enable 'Date Simulation' checkbox\n" +
            "2. Use date picker or quick buttons to set a future date\n" +
            "3. View penalty fees calculated for overdue books\n" +
            "4. Fine rates: Students LKR 50/day | Faculty LKR 20/day | Guests LKR 100/day\n" +
            "5. Click 'Calculate All Fines' to see total penalties\n" +
            "6. Reset when done testing"
        );
        infoText.setEditable(false);
        infoText.setBackground(new Color(255, 255, 220));
        infoText.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        infoText.setFont(new Font("Arial", Font.PLAIN, 11));
        infoBottomPanel.add(infoText, BorderLayout.CENTER);
        
        // Add all panels
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(bottomPanel, BorderLayout.NORTH);
        southPanel.add(infoBottomPanel, BorderLayout.CENTER);
        add(southPanel, BorderLayout.SOUTH);
    }
    
    private void toggleSimulation() {
        if (enableSimulationCheckBox.isSelected()) {
            DateSimulator.enableSimulation();
            java.util.Date spinnerDate = (java.util.Date) dateSpinner.getValue();
            LocalDate selectedDate = LocalDate.ofInstant(spinnerDate.toInstant(), 
                                                         java.time.ZoneId.systemDefault());
            DateSimulator.setSimulatedDate(selectedDate);
        } else {
            DateSimulator.disableSimulation();
        }
        updateDisplay();
    }
    
    private void updateSimulatedDate() {
        if (enableSimulationCheckBox.isSelected()) {
            java.util.Date spinnerDate = (java.util.Date) dateSpinner.getValue();
            LocalDate selectedDate = LocalDate.ofInstant(spinnerDate.toInstant(), 
                                                         java.time.ZoneId.systemDefault());
            DateSimulator.setSimulatedDate(selectedDate);
            updateDisplay();
        }
    }
    
    private void setToday() {
        dateSpinner.setValue(java.util.Date.from(LocalDate.now()
            .atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()));
        updateSimulatedDate();
    }
    
    private void addDays(int days) {
        java.util.Date currentDate = (java.util.Date) dateSpinner.getValue();
        LocalDate localDate = LocalDate.ofInstant(currentDate.toInstant(), 
                                                   java.time.ZoneId.systemDefault());
        LocalDate newDate = localDate.plusDays(days);
        dateSpinner.setValue(java.util.Date.from(newDate
            .atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()));
        updateSimulatedDate();
    }
    
    private void resetSimulation() {
        DateSimulator.reset();
        enableSimulationCheckBox.setSelected(false);
        setToday();
        updateDisplay();
    }
    
    private void updateDisplay() {
        // Update labels
        currentDateLabel.setText("Real Date: " + LocalDate.now().format(dateFormatter));
        
        if (DateSimulator.isSimulationEnabled()) {
            simulatedDateLabel.setText("Simulated Date: " + 
                DateSimulator.now().format(dateFormatter));
            simulatedDateLabel.setForeground(new Color(200, 0, 0));
            statusLabel.setText("⚠️ Status: Using SIMULATED Date");
            statusLabel.setForeground(new Color(200, 0, 0));
        } else {
            simulatedDateLabel.setText("Simulated Date: Not Active");
            simulatedDateLabel.setForeground(new Color(100, 100, 100));
            statusLabel.setText("✓ Status: Using Real Date");
            statusLabel.setForeground(new Color(0, 100, 0));
        }
        
        // Update penalty table
        updatePenaltyTable();
    }
    
    private void updatePenaltyTable() {
        tableModel.setRowCount(0);
        
        List<BorrowRecord> activeRecords = libraryService.getActiveBorrowRecords();
        
        for (BorrowRecord record : activeRecords) {
            User user = libraryService.getUser(record.getUserId());
            Book book = libraryService.getBook(record.getBookId());
            
            if (user != null && book != null) {
                LocalDate currentDate = DateSimulator.now();
                long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(
                    record.getDueDate(), currentDate);
                int daysOverdue = daysBetween > 0 ? (int) daysBetween : 0;
                
                double fine = daysOverdue > 0 ? user.calculateFine(daysOverdue) : 0.0;
                
                String fineRate = "";
                switch(user.getMembershipType()) {
                    case STUDENT: fineRate = "LKR 50/day"; break;
                    case FACULTY: fineRate = "LKR 20/day"; break;
                    case GUEST: fineRate = "LKR 100/day"; break;
                }
                
                Object[] row = {
                    record.getRecordId(),
                    user.getName(),
                    book.getTitle(),
                    record.getBorrowDate().format(dateFormatter),
                    record.getDueDate().format(dateFormatter),
                    daysOverdue > 0 ? daysOverdue : "-",
                    fineRate,
                    daysOverdue > 0 ? String.format("%.2f", fine) : "-"
                };
                
                tableModel.addRow(row);
            }
        }
        
        if (tableModel.getRowCount() == 0) {
            tableModel.addRow(new Object[]{
                "No active borrowings", "", "", "", "", "", "", ""
            });
        }
    }
    
    private void calculateAllFines() {
        List<BorrowRecord> activeRecords = libraryService.getActiveBorrowRecords();
        
        if (activeRecords.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No active borrowings to calculate fines for.",
                "No Records",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int overdueCount = 0;
        double totalFines = 0.0;
        StringBuilder report = new StringBuilder();
        report.append("PENALTY FEE CALCULATION REPORT\n");
        report.append("="  .repeat(60)).append("\n");
        report.append("Date: ").append(DateSimulator.now().format(dateFormatter)).append("\n");
        report.append("="  .repeat(60)).append("\n\n");
        
        for (BorrowRecord record : activeRecords) {
            User user = libraryService.getUser(record.getUserId());
            Book book = libraryService.getBook(record.getBookId());
            
            if (user != null && book != null) {
                LocalDate currentDate = DateSimulator.now();
                long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(
                    record.getDueDate(), currentDate);
                int daysOverdue = daysBetween > 0 ? (int) daysBetween : 0;
                
                if (daysOverdue > 0) {
                    double fine = user.calculateFine(daysOverdue);
                    totalFines += fine;
                    overdueCount++;
                    
                    report.append(String.format("%-15s: %s\n", "Record ID", record.getRecordId()));
                    report.append(String.format("%-15s: %s (%s)\n", "User", user.getName(), 
                                                user.getMembershipType()));
                    report.append(String.format("%-15s: %s\n", "Book", book.getTitle()));
                    report.append(String.format("%-15s: %s\n", "Due Date", 
                                                record.getDueDate().format(dateFormatter)));
                    report.append(String.format("%-15s: %d days\n", "Overdue", daysOverdue));
                    report.append(String.format("%-15s: LKR %.2f\n", "Fine", fine));
                    report.append("-".repeat(60)).append("\n");
                }
            }
        }
        
        report.append("\n");
        report.append("="  .repeat(60)).append("\n");
        report.append(String.format("Total Overdue Records: %d\n", overdueCount));
        report.append(String.format("Total Penalty Fees: LKR %.2f\n", totalFines));
        report.append("="  .repeat(60)).append("\n");
        
        if (overdueCount == 0) {
            JOptionPane.showMessageDialog(this,
                "No overdue books found!\nAll books are returned on time or still within due date.",
                "No Penalties",
                JOptionPane.INFORMATION_MESSAGE);
        } else {
            JTextArea textArea = new JTextArea(report.toString());
            textArea.setEditable(false);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(600, 400));
            
            JOptionPane.showMessageDialog(this,
                scrollPane,
                "Penalty Fee Report",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void exportPenaltyReport() {
        StringBuilder report = new StringBuilder();
        report.append("LIBRARY PENALTY FEE REPORT\n");
        report.append("Date: ").append(DateSimulator.now().format(dateFormatter)).append("\n");
        report.append("Simulation: ").append(DateSimulator.isSimulationEnabled() ? "ENABLED" : "DISABLED").append("\n");
        report.append("=".repeat(80)).append("\n\n");
        
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            for (int j = 0; j < tableModel.getColumnCount(); j++) {
                report.append(tableModel.getColumnName(j)).append(": ")
                      .append(tableModel.getValueAt(i, j)).append("\n");
            }
            report.append("-".repeat(80)).append("\n");
        }
        
        JTextArea textArea = new JTextArea(report.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(700, 500));
        
        JOptionPane.showMessageDialog(this,
            scrollPane,
            "Export Penalty Report",
            JOptionPane.INFORMATION_MESSAGE);
    }
}