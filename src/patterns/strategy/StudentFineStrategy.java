package patterns.strategy;

public class StudentFineStrategy implements FineCalculationStrategy {
    private static final double FINE_PER_DAY = 50.0; // LKR
    
    @Override
    public double calculateFine(int daysOverdue) {
        return daysOverdue * FINE_PER_DAY;
    }
}