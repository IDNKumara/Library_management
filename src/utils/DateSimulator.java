package utils;

import java.time.LocalDate;

/**
 * Date Simulator for testing overdue fines and due dates
 * Allows system to simulate different dates for testing purposes
 */
public class DateSimulator {
    private static LocalDate simulatedDate = null;
    private static boolean simulationEnabled = false;
    
    /**
     * Enable date simulation mode
     */
    public static void enableSimulation() {
        simulationEnabled = true;
        if (simulatedDate == null) {
            simulatedDate = LocalDate.now();
        }
    }
    
    /**
     * Disable date simulation mode (use real date)
     */
    public static void disableSimulation() {
        simulationEnabled = false;
    }
    
    /**
     * Set the simulated date
     */
    public static void setSimulatedDate(LocalDate date) {
        simulatedDate = date;
        simulationEnabled = true;
    }
    
    /**
     * Get current date (simulated or real)
     */
    public static LocalDate now() {
        if (simulationEnabled && simulatedDate != null) {
            return simulatedDate;
        }
        return LocalDate.now();
    }
    
    /**
     * Check if simulation is enabled
     */
    public static boolean isSimulationEnabled() {
        return simulationEnabled;
    }
    
    /**
     * Get the simulated date (if any)
     */
    public static LocalDate getSimulatedDate() {
        return simulatedDate;
    }
    
    /**
     * Reset to real date
     */
    public static void reset() {
        simulatedDate = LocalDate.now();
        simulationEnabled = false;
    }
}
