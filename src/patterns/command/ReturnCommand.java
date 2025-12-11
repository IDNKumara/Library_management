package patterns.command;

import services.LibraryService;
import models.BorrowRecord;

public class ReturnCommand implements Command {
    private LibraryService libraryService;
    private String recordId;
    private BorrowRecord previousRecord;
    private boolean executed;
    
    public ReturnCommand(LibraryService libraryService, String recordId) {
        this.libraryService = libraryService;
        this.recordId = recordId;
        this.executed = false;
    }
    
    @Override
    public void execute() {
        previousRecord = libraryService.getBorrowRecord(recordId);
        executed = libraryService.returnBook(recordId);
    }
    
    @Override
    public void undo() {
        if (executed && previousRecord != null) {
            // Restore the borrow record (simplified - in real app would need more logic)
            System.out.println("Undo return not fully implemented");
        }
    }
    
    @Override
    public String getDescription() {
        return "Return book for record " + recordId;
    }
}
