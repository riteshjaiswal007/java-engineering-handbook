package lld.library.strategy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Default policy: Rs. 5 per overdue day. */
public class DefaultFineStrategy implements FineCalculationStrategy {
    private static final BigDecimal DAILY_FINE = new BigDecimal("5.00");

    @Override
    public BigDecimal calculateFine(LocalDate dueDate, LocalDate returnDate) {
        long overdueDays = Math.max(0, ChronoUnit.DAYS.between(dueDate, returnDate));
        return DAILY_FINE.multiply(BigDecimal.valueOf(overdueDays));
    }
}
