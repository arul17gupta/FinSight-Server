package finance_tracker.backend.modules.demo;

import finance_tracker.backend.modules.transaction.entities.PaymentMethod;
import finance_tracker.backend.modules.transaction.entities.Transaction;
import finance_tracker.backend.modules.transaction.entities.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class DemoDataGeneratorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 6);
    private static final Set<String> WEB_CATEGORIES = Set.of(
            "Food", "Transport", "Shopping", "Entertainment", "Utilities",
            "Healthcare", "Education", "Housing", "Income", "Others");

    private final List<Transaction> data = DemoDataGenerator.generate(TODAY, 12, 2026L);

    @Test
    void generatesAYearOfRealisticVolume() {
        assertTrue(data.size() >= 500, "expected 500+ transactions, got " + data.size());
        LocalDate earliest = data.stream().map(Transaction::getDate).min(LocalDate::compareTo).orElseThrow();
        assertEquals(LocalDate.of(2026, 1, 1), earliest);
    }

    @Test
    void neverCreatesFutureTransactions() {
        assertTrue(data.stream().noneMatch(t -> t.getDate().isAfter(TODAY)));
    }

    @Test
    void usesOnlyCategoriesTheWebAppKnows() {
        Set<String> used = data.stream().map(Transaction::getCategory).collect(Collectors.toSet());
        assertTrue(WEB_CATEGORIES.containsAll(used), "unknown categories: " + used);
    }

    @Test
    void coversEveryPaymentMethod() {
        Set<PaymentMethod> used = data.stream().map(Transaction::getPaymentMethod)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(PaymentMethod.class)));
        assertEquals(EnumSet.allOf(PaymentMethod.class), used);
    }

    @Test
    void incomeExceedsSpending() {
        BigDecimal income = total(TransactionType.INCOME);
        BigDecimal expense = total(TransactionType.EXPENSE);
        assertTrue(income.compareTo(expense) > 0, "income " + income + " vs expense " + expense);
    }

    @Test
    void sameSeedGivesSameData() {
        List<Transaction> again = DemoDataGenerator.generate(TODAY, 12, 2026L);
        assertEquals(data.size(), again.size());
        assertEquals(data.get(data.size() - 1).getDescription(), again.get(again.size() - 1).getDescription());
    }

    private BigDecimal total(TransactionType type) {
        return data.stream().filter(t -> t.getType() == type)
                .map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
