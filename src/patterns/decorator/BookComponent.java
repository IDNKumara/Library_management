package patterns.decorator;

public interface BookComponent {
    String getDescription();
    double getPriority(); // For sorting featured books
}
