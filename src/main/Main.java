// Main.java
// Location: src/main/Main.java

package main;

import gui.LoginFrame;
import services.LibraryService;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            LibraryService libraryService = new LibraryService();
            LoginFrame loginFrame = new LoginFrame(libraryService);
            loginFrame.setVisible(true);
        });
    }
}