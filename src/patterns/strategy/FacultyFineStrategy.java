package patterns.strategy;

public class FacultyFineStrategy implements FineCalculationStrategy {
    private static final double FINE_PER_DAY = 20.0; // LKR
    
    @Override
    public double calculateFine(int daysOverdue) {
        return daysOverdue * FINE_PER_DAY;
    }
}
