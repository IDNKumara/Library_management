package patterns.state;

public class ReservedState extends BookState {
    public ReservedState() {
        super("Reserved");
    }
    
    @Override
    public boolean canBorrow() {
        return false;
    }
    
    @Override
    public boolean canReserve() {
        return false;
    }
    
    @Override
    public boolean canReturn() {
        return true;
    }
}