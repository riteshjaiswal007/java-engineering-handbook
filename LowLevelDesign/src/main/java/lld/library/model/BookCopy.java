package lld.library.model;

import lld.library.enums.CopyStatus;

/** One physical copy of a book. */
public class BookCopy {
    private final String copyId;
    private final Book book;
    private CopyStatus status = CopyStatus.AVAILABLE;

    public BookCopy(String copyId, Book book) {
        this.copyId = copyId;
        this.book = book;
    }

    public String getCopyId() { return copyId; }
    public Book getBook() { return book; }
    public CopyStatus getStatus() { return status; }
    public void setStatus(CopyStatus status) { this.status = status; }
}
