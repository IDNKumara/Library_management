package patterns.decorator;

import models.Book;

public class BasicBook implements BookComponent {
    private Book book;

    public BasicBook(Book book) {
        this.book = book;
    }

    @Override
    public String getDescription() {
        return book.getTitle() + " by " + book.getAuthor();
    }

    @Override
    public double getPriority() {
        return 1.0;
    }

    public Book getBook() {
        return book;
    }
}
