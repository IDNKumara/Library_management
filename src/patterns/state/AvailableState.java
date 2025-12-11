package patterns.state;

public class AvailableState extends BookState {
    public AvailableState() {
        super("Available");
    }
    
    @Override
    public boolean canBorrow() {
        return true;
    }
    
    @Override
    public boolean canReserve() {
        return false;
    }
    
    @Override
    public boolean canReturn() {
        return false;
    }
}