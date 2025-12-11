package patterns.state;

public class BorrowedState extends BookState {
    public BorrowedState() {
        super("Borrowed");
    }
    
    @Override
    public boolean canBorrow() {
        return false;
    }
    
    @Override
    public boolean canReserve() {
        return true;
    }
    
    @Override
    public boolean canReturn() {
        return true;
    }
}
