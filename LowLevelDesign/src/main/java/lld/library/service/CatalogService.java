package lld.library.service;

import lld.library.model.Book;
import lld.library.repository.BookRepository;
import lld.library.repository.BookRepository;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** Search facade over the book repository. */
public class CatalogService {
    private final BookRepository books;

    public CatalogService(BookRepository books) {
        this.books = books;
    }

    public List<Book> searchByTitle(String query) {
        String normalized = query.toLowerCase(Locale.ROOT);
        return books.findAllBooks().stream()
                .filter(book -> book.getTitle().toLowerCase(Locale.ROOT).contains(normalized))
                .collect(Collectors.toList());
    }

    public List<Book> searchByAuthor(String query) {
        String normalized = query.toLowerCase(Locale.ROOT);
        return books.findAllBooks().stream()
                .filter(book -> book.getAuthor().toLowerCase(Locale.ROOT).contains(normalized))
                .collect(Collectors.toList());
    }
}
