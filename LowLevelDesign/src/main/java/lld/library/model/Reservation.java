package lld.library.model;

import java.time.LocalDate;

/** A member's reservation for a title. */
public class Reservation {
    private final String reservationId;
    private final Book book;
    private final Member member;
    private final LocalDate reservationDate;

    public Reservation(String reservationId, Book book, Member member, LocalDate reservationDate) {
        this.reservationId = reservationId;
        this.book = book;
        this.member = member;
        this.reservationDate = reservationDate;
    }

    public String getReservationId() { return reservationId; }
    public Book getBook() { return book; }
    public Member getMember() { return member; }
    public LocalDate getReservationDate() { return reservationDate; }
}
