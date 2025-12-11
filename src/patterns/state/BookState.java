package patterns.state;

public abstract class BookState {
    protected String stateName;
    
    public BookState(String stateName) {
        this.stateName = stateName;
    }
    
    public String getStateName() {
        return stateName;
    }
    
    public abstract boolean canBorrow();
    public abstract boolean canReserve();
    public abstract boolean canReturn();
}
