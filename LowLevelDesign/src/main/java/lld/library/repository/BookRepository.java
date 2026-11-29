package lld.library.repository;

import lld.library.model.Book;
import lld.library.model.BookCopy;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** In-memory repository; replace with database implementation in production. */
public class BookRepository {
    private final Map<String, Book> booksByIsbn = new ConcurrentHashMap<>();
    private final Map<String, BookCopy> copiesById = new ConcurrentHashMap<>();

    public void addBook(Book book) {
        booksByIsbn.put(book.getIsbn(), book);
    }

    public void addCopy(BookCopy copy) {
        copiesById.put(copy.getCopyId(), copy);
    }

    public Optional<Book> findBookByIsbn(String isbn) {
        return Optional.ofNullable(booksByIsbn.get(isbn));
    }

    public List<BookCopy> findCopiesByIsbn(String isbn) {
        List<BookCopy> result = new ArrayList<>();
        for (BookCopy copy : copiesById.values()) {
            if (copy.getBook().getIsbn().equals(isbn)) result.add(copy);
        }
        return result;
    }

    public Optional<BookCopy> findCopyById(String copyId) {
        return Optional.ofNullable(copiesById.get(copyId));
    }

    public Collection<Book> findAllBooks() {
        return Collections.unmodifiableCollection(booksByIsbn.values());
    }
}
