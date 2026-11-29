package lld.library.model;

import lld.library.enums.LoanStatus;
import java.time.LocalDate;

/** Records the borrowing of one physical copy by one member. */
public class Loan {
    private final String loanId;
    private final BookCopy copy;
    private final Member member;
    private final LocalDate issueDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private LoanStatus status = LoanStatus.ACTIVE;

    public Loan(String loanId, BookCopy copy, Member member,
                LocalDate issueDate, LocalDate dueDate) {
        this.loanId = loanId;
        this.copy = copy;
        this.member = member;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
    }

    public String getLoanId() { return loanId; }
    public BookCopy getCopy() { return copy; }
    public Member getMember() { return member; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public LoanStatus getStatus() { return status; }

    public void markReturned(LocalDate date) {
        if (status != LoanStatus.ACTIVE && status != LoanStatus.OVERDUE) {
            throw new IllegalStateException("Loan is not active");
        }
        this.returnDate = date;
        this.status = LoanStatus.RETURNED;
    }

    public void markOverdue() {
        if (status == LoanStatus.ACTIVE) {
            status = LoanStatus.OVERDUE;
        }
    }
}
