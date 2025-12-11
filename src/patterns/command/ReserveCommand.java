package patterns.command;

import services.LibraryService;

public class ReserveCommand implements Command {
    private LibraryService libraryService;
    private String userId;
    private String bookId;
    private String reservationId;
    private boolean executed;
    
    public ReserveCommand(LibraryService libraryService, String userId, String bookId) {
        this.libraryService = libraryService;
        this.userId = userId;
        this.bookId = bookId;
        this.executed = false;
    }
    
    @Override
    public void execute() {
        reservationId = libraryService.reserveBook(userId, bookId);
        executed = (reservationId != null);
    }
    
    @Override
    public void undo() {
        if (executed && reservationId != null) {
            libraryService.cancelReservation(reservationId);
        }
    }
    
    @Override
    public String getDescription() {
        return "Reserve book " + bookId + " by user " + userId;
    }
}