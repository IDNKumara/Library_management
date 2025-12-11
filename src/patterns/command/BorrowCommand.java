package patterns.command;

import services.LibraryService;
import java.time.LocalDate;

public class BorrowCommand implements Command {
    private LibraryService libraryService;
    private String userId;
    private String bookId;
    private String recordId;
    private boolean executed;
    
    public BorrowCommand(LibraryService libraryService, String userId, String bookId) {
        this.libraryService = libraryService;
        this.userId = userId;
        this.bookId = bookId;
        this.executed = false;
    }
    
    @Override
    public void execute() {
        recordId = libraryService.borrowBook(userId, bookId);
        executed = (recordId != null);
    }
    
    @Override
    public void undo() {
        if (executed && recordId != null) {
            libraryService.returnBook(recordId);
        }
    }
    
    @Override
    public String getDescription() {
        return "Borrow book " + bookId + " by user " + userId;
    }
}