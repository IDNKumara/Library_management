package patterns.decorator;

public class FeaturedBookDecorator extends BookDecorator {
    public FeaturedBookDecorator(BookComponent bookComponent) {
        super(bookComponent);
    }

    @Override
    public String getDescription() {
        return "⭐ FEATURED: " + super.getDescription();
    }

    @Override
    public double getPriority() {
        return super.getPriority() * 3.0;
    }
}