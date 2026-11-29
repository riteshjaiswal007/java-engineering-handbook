package lld.library.service;

import lld.library.enums.CopyStatus;
import lld.library.enums.LoanStatus;
import lld.library.model.*;
import lld.library.repository.BookRepository;
import lld.library.repository.MemberRepository;
import lld.library.strategy.FineCalculationStrategy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/** Coordinates issue/return operations. Synchronization prevents two threads
 * from issuing the same copy through this service instance.
 */
public class LibraryService {
    private final BookRepository books;
    private final MemberRepository members;
    private final FineCalculationStrategy fineStrategy;

    public LibraryService(BookRepository books, MemberRepository members,
                          FineCalculationStrategy fineStrategy) {
        this.books = books;
        this.members = members;
        this.fineStrategy = fineStrategy;
    }

    public synchronized Loan issueBook(String isbn, String memberId, LocalDate issueDate,
                                       int loanDays) {
        Member member = members.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found: " + memberId));

        BookCopy availableCopy = books.findCopiesByIsbn(isbn).stream()
                .filter(copy -> copy.getStatus() == CopyStatus.AVAILABLE)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No available copy for ISBN: " + isbn));

        availableCopy.setStatus(CopyStatus.ISSUED);
        return new Loan(UUID.randomUUID().toString(), availableCopy, member,
                issueDate, issueDate.plusDays(loanDays));
    }

    public synchronized BigDecimal returnBook(Loan loan, LocalDate returnDate) {
        if (loan.getStatus() != LoanStatus.ACTIVE
                && loan.getStatus() != LoanStatus.OVERDUE) {
            throw new IllegalStateException("Loan is already returned");
        }

        BigDecimal fine = fineStrategy.calculateFine(loan.getDueDate(), returnDate);
        loan.markReturned(returnDate);
        loan.getCopy().setStatus(CopyStatus.AVAILABLE);
        return fine;
    }
}
