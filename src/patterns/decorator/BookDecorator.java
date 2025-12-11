package patterns.decorator;

public abstract class BookDecorator implements BookComponent {
    protected BookComponent bookComponent;

    public BookDecorator(BookComponent bookComponent) {
        this.bookComponent = bookComponent;
    }

    @Override
    public String getDescription() {
        return bookComponent.getDescription();
    }

    @Override
    public double getPriority() {
        return bookComponent.getPriority();
    }
}
