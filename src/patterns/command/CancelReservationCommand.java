package patterns.command;

import services.LibraryService;

public class CancelReservationCommand implements Command {
    private LibraryService libraryService;
    private String reservationId;
    private boolean executed;
    
    public CancelReservationCommand(LibraryService libraryService, String reservationId) {
        this.libraryService = libraryService;
        this.reservationId = reservationId;
        this.executed = false;
    }
    
    @Override
    public void execute() {
        executed = libraryService.cancelReservation(reservationId);
    }
    
    @Override
    public void undo() {
        if (executed) {
            // Would need to restore reservation (simplified)
            System.out.println("Undo cancel reservation not fully implemented");
        }
    }
    
    @Override
    public String getDescription() {
        return "Cancel reservation " + reservationId;
    }
}