package patterns.decorator;

public class RecommendedBookDecorator extends BookDecorator {
    public RecommendedBookDecorator(BookComponent bookComponent) {
        super(bookComponent);
    }

    @Override
    public String getDescription() {
        return "👍 RECOMMENDED: " + super.getDescription();
    }

    @Override
    public double getPriority() {
        return super.getPriority() * 2.0;
    }
}
