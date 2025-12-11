package patterns.decorator;

public class SpecialEditionDecorator extends BookDecorator {
    private String editionInfo;

    public SpecialEditionDecorator(BookComponent bookComponent, String editionInfo) {
        super(bookComponent);
        this.editionInfo = editionInfo;
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " [Special " + editionInfo + " Edition]";
    }

    @Override
    public double getPriority() {
        return super.getPriority() * 1.5;
    }
}