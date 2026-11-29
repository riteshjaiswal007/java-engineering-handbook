package lld.library.strategy;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Strategy Pattern: interchangeable fine calculation policies. */
public interface FineCalculationStrategy {
    BigDecimal calculateFine(LocalDate dueDate, LocalDate returnDate);
}
