package lld.library;



import lld.library.model.Book;
import lld.library.model.BookCopy;
import lld.library.model.Loan;
import lld.library.model.Member;
import lld.library.repository.BookRepository;
import lld.library.repository.MemberRepository;
import lld.library.service.LibraryService;
import lld.library.strategy.DefaultFineStrategy;

import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        BookRepository bookRepository = new BookRepository();
        MemberRepository memberRepository = new MemberRepository();

        Book cleanCode = new Book("9780132350884", "Clean Code", "Robert C. Martin");
        bookRepository.addBook(cleanCode);
        bookRepository.addCopy(new BookCopy("COPY-001", cleanCode));
        bookRepository.addCopy(new BookCopy("COPY-002", cleanCode));

        memberRepository.add(new Member("M-001", "Alice"));

        LibraryService libraryService = new LibraryService(
                bookRepository, memberRepository, new DefaultFineStrategy());

        Loan loan = libraryService.issueBook(
                cleanCode.getIsbn(), "M-001", LocalDate.now(), 14);

        System.out.println("Issued copy: " + loan.getCopy().getCopyId());
        System.out.println("Due date: " + loan.getDueDate());

        var fine = libraryService.returnBook(loan, loan.getDueDate().plusDays(3));
        System.out.println("Returned copy. Fine: Rs. " + fine);
    }
}
