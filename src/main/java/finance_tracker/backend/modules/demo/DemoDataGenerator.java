package finance_tracker.backend.modules.demo;

import finance_tracker.backend.modules.transaction.entities.PaymentMethod;
import finance_tracker.backend.modules.transaction.entities.Transaction;
import finance_tracker.backend.modules.transaction.entities.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static finance_tracker.backend.modules.transaction.entities.PaymentMethod.*;
import static finance_tracker.backend.modules.transaction.entities.TransactionType.EXPENSE;
import static finance_tracker.backend.modules.transaction.entities.TransactionType.INCOME;

/**
 * Builds a realistic, repeatable year of personal-finance data for the public demo:
 * salary and side income, rent and bills, subscriptions, and day-to-day spending
 * across every category and payment method. The same seed always gives the same data.
 */
final class DemoDataGenerator {

    private DemoDataGenerator() {
    }

    static List<Transaction> generate(LocalDate today, int months, long seed) {
        Random random = new Random(seed);
        List<Transaction> out = new ArrayList<>();
        LocalDate firstMonth = today.withDayOfMonth(1).minusMonths(months - 1L);

        for (int m = 0; m < months; m++) {
            Month month = new Month(firstMonth.plusMonths(m), today, random, out);

            // Income
            month.on(1, "Monthly salary", INCOME, BANK_TRANSFER, "Income", 55000);
            if (m % 2 == 1) {
                month.randomDay("Freelance project payment", INCOME, UPI, "Income", 6000, 15000);
            }
            if (random.nextInt(3) == 0) {
                month.randomDay("Credit card cashback", INCOME, CREDIT_CARD, "Income", 100, 500);
            }

            // Fixed monthly costs
            month.on(3, "House rent", EXPENSE, BANK_TRANSFER, "Housing", 15000);
            month.on(2, "Gym membership", EXPENSE, DEBIT_CARD, "Healthcare", 1500);
            month.on(5, "Airtel broadband", EXPENSE, UPI, "Utilities", 799);
            month.on(8, "Electricity bill - BESCOM", EXPENSE, NET_BANKING, "Utilities", between(random, 900, 2200));
            month.on(12, "Mobile recharge", EXPENSE, DIGITAL_WALLET, "Utilities", 299);
            month.on(15, "Netflix subscription", EXPENSE, CREDIT_CARD, "Entertainment", 649);
            month.on(18, "Spotify Premium", EXPENSE, CREDIT_CARD, "Entertainment", 119);

            // Day-to-day spending
            month.repeat(4, 6, new String[]{"BigBasket", "DMart", "Zepto", "Blinkit"},
                    "Food", 300, 2200, UPI, DEBIT_CARD, UPI);
            month.repeat(8, 12, new String[]{"Swiggy", "Zomato"},
                    "Food", 150, 750, UPI, DIGITAL_WALLET);
            month.repeat(2, 3, new String[]{"Third Wave Coffee", "Truffles", "Cafe Coffee Day"},
                    "Food", 250, 1600, UPI, CREDIT_CARD);
            month.repeat(10, 14, new String[]{"Uber", "Ola", "Rapido", "Namma Metro recharge"},
                    "Transport", 60, 480, UPI, DIGITAL_WALLET, CASH);
            month.repeat(1, 3, new String[]{"Amazon", "Myntra", "Flipkart", "Decathlon"},
                    "Shopping", 500, 4000, CREDIT_CARD, UPI);
            month.repeat(1, 2, new String[]{"BookMyShow", "PVR Cinemas"},
                    "Entertainment", 300, 1200, UPI, CREDIT_CARD);
            month.repeat(0, 2, new String[]{"Apollo Pharmacy", "MedPlus"},
                    "Healthcare", 150, 1400, UPI, CASH);
            if (random.nextInt(5) < 2) {
                month.repeat(1, 1, new String[]{"Udemy course", "Coursera subscription", "Books - Amazon"},
                        "Education", 399, 2999, CREDIT_CARD);
            }
            month.repeat(1, 3, new String[]{"Haircut", "Laundry", "Gift for a friend"},
                    "Others", 150, 1500, CASH, UPI);
        }
        return out;
    }

    private static int between(Random random, int min, int max) {
        return min + random.nextInt(max - min + 1);
    }

    /** Adds transactions inside one calendar month, never after today. */
    private record Month(LocalDate start, LocalDate today, Random random, List<Transaction> out) {

        void on(int day, String description, TransactionType type, PaymentMethod method, String category, int amount) {
            add(start.withDayOfMonth(Math.min(day, start.lengthOfMonth())), description, type, method, category, amount);
        }

        void randomDay(String description, TransactionType type, PaymentMethod method, String category, int min, int max) {
            add(randomDate(), description, type, method, category, between(random, min, max));
        }

        void repeat(int minCount, int maxCount, String[] merchants, String category,
                    int minAmount, int maxAmount, PaymentMethod... methods) {
            int count = between(random, minCount, maxCount);
            for (int i = 0; i < count; i++) {
                String merchant = merchants[random.nextInt(merchants.length)];
                PaymentMethod method = methods[random.nextInt(methods.length)];
                add(randomDate(), merchant, EXPENSE, method, category, between(random, minAmount, maxAmount));
            }
        }

        private LocalDate randomDate() {
            return start.withDayOfMonth(1 + random.nextInt(start.lengthOfMonth()));
        }

        private void add(LocalDate date, String description, TransactionType type,
                         PaymentMethod method, String category, int amount) {
            if (date.isAfter(today)) {
                return;
            }
            out.add(Transaction.builder()
                    .description(description)
                    .type(type)
                    .paymentMethod(method)
                    .category(category)
                    .amount(BigDecimal.valueOf(amount))
                    .date(date)
                    .build());
        }
    }
}
