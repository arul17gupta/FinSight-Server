package finance_tracker.backend.modules.analytics.services;

import finance_tracker.backend.modules.analytics.dto.AnalyticsDTO;
import finance_tracker.backend.modules.analytics.dto.InsightsDTO;
import finance_tracker.backend.modules.analytics.dto.MonthlyAnalyticsDTO;
import finance_tracker.backend.modules.transaction.entities.Transaction;
import finance_tracker.backend.modules.transaction.entities.TransactionType;
import finance_tracker.backend.modules.transaction.repositories.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final TransactionRepository transactionRepository;

    public AnalyticsDTO getOverallAnalytics(UUID userId) {
        List<Transaction> allTransactions = transactionRepository.findByUserId(userId);
        
        if (allTransactions.isEmpty()) {
            return AnalyticsDTO.builder()
                    .totalIncome(BigDecimal.ZERO)
                    .totalExpense(BigDecimal.ZERO)
                    .netBalance(BigDecimal.ZERO)
                    .monthlySpending(BigDecimal.ZERO)
                    .monthlyIncome(BigDecimal.ZERO)
                    .categoryBreakdown(new HashMap<>())
                    .transactionCountByCategory(new HashMap<>())
                    .monthlyTrends(new HashMap<>())
                    .paymentMethodBreakdown(new HashMap<>())
                    .analysisDate(LocalDate.now())
                    .totalTransactions(0)
                    .build();
        }

        // Calculate totals
        BigDecimal totalIncome = calculateTotalByType(allTransactions, TransactionType.INCOME);
        BigDecimal totalExpense = calculateTotalByType(allTransactions, TransactionType.EXPENSE);
        BigDecimal netBalance = totalIncome.subtract(totalExpense);

        // Calculate monthly spending (current month)
        LocalDate currentDate = LocalDate.now();
        BigDecimal monthlySpending = calculateMonthlySpending(allTransactions, currentDate, TransactionType.EXPENSE);
        BigDecimal monthlyIncome = calculateMonthlySpending(allTransactions, currentDate, TransactionType.INCOME);

        // Category breakdown
        Map<String, BigDecimal> categoryBreakdown = calculateCategoryBreakdown(allTransactions);
        Map<String, Integer> transactionCountByCategory = calculateTransactionCountByCategory(allTransactions);

        // Monthly trends (last 6 months)
        Map<String, BigDecimal> monthlyTrends = calculateMonthlyTrends(allTransactions);

        // Payment method breakdown
        Map<String, BigDecimal> paymentMethodBreakdown = calculatePaymentMethodBreakdown(allTransactions);

        return AnalyticsDTO.builder()
                .totalIncome(totalIncome)
                .totalExpense(totalExpense)
                .netBalance(netBalance)
                .monthlySpending(monthlySpending)
                .monthlyIncome(monthlyIncome)
                .categoryBreakdown(categoryBreakdown)
                .transactionCountByCategory(transactionCountByCategory)
                .monthlyTrends(monthlyTrends)
                .paymentMethodBreakdown(paymentMethodBreakdown)
                .analysisDate(LocalDate.now())
                .totalTransactions(allTransactions.size())
                .build();
    }

    public List<MonthlyAnalyticsDTO> getMonthlyAnalytics(UUID userId, int months) {
        List<Transaction> allTransactions = transactionRepository.findByUserId(userId);
        List<MonthlyAnalyticsDTO> monthlyAnalytics = new ArrayList<>();

        LocalDate currentDate = LocalDate.now();
        
        for (int i = 0; i < months; i++) {
            LocalDate monthDate = currentDate.minusMonths(i);
            String monthKey = monthDate.format(DateTimeFormatter.ofPattern("yyyy-MM"));
            
            List<Transaction> monthTransactions = allTransactions.stream()
                    .filter(t -> t.getDate().getYear() == monthDate.getYear() 
                            && t.getDate().getMonth() == monthDate.getMonth())
                    .collect(Collectors.toList());

            BigDecimal monthIncome = calculateTotalByType(monthTransactions, TransactionType.INCOME);
            BigDecimal monthExpense = calculateTotalByType(monthTransactions, TransactionType.EXPENSE);
            BigDecimal monthNetBalance = monthIncome.subtract(monthExpense);
            
            Map<String, BigDecimal> monthCategoryBreakdown = calculateCategoryBreakdown(monthTransactions);

            monthlyAnalytics.add(MonthlyAnalyticsDTO.builder()
                    .month(monthKey)
                    .totalIncome(monthIncome)
                    .totalExpense(monthExpense)
                    .netBalance(monthNetBalance)
                    .categoryBreakdown(monthCategoryBreakdown)
                    .transactionCount(monthTransactions.size())
                    .analysisDate(LocalDate.now())
                    .build());
        }

        return monthlyAnalytics;
    }

    public AnalyticsDTO getCategoryAnalytics(UUID userId, String category) {
        List<Transaction> categoryTransactions = transactionRepository.findByUserId(userId).stream()
                .filter(t -> category.equalsIgnoreCase(t.getCategory()))
                .collect(Collectors.toList());

        if (categoryTransactions.isEmpty()) {
            return AnalyticsDTO.builder()
                    .totalIncome(BigDecimal.ZERO)
                    .totalExpense(BigDecimal.ZERO)
                    .netBalance(BigDecimal.ZERO)
                    .monthlySpending(BigDecimal.ZERO)
                    .monthlyIncome(BigDecimal.ZERO)
                    .categoryBreakdown(new HashMap<>())
                    .transactionCountByCategory(new HashMap<>())
                    .monthlyTrends(new HashMap<>())
                    .paymentMethodBreakdown(new HashMap<>())
                    .analysisDate(LocalDate.now())
                    .totalTransactions(0)
                    .build();
        }

        BigDecimal totalIncome = calculateTotalByType(categoryTransactions, TransactionType.INCOME);
        BigDecimal totalExpense = calculateTotalByType(categoryTransactions, TransactionType.EXPENSE);
        BigDecimal netBalance = totalIncome.subtract(totalExpense);

        LocalDate currentDate = LocalDate.now();
        BigDecimal monthlySpending = calculateMonthlySpending(categoryTransactions, currentDate, TransactionType.EXPENSE);
        BigDecimal monthlyIncome = calculateMonthlySpending(categoryTransactions, currentDate, TransactionType.INCOME);

        Map<String, BigDecimal> categoryBreakdown = calculateCategoryBreakdown(categoryTransactions);
        Map<String, Integer> transactionCountByCategory = calculateTransactionCountByCategory(categoryTransactions);
        Map<String, BigDecimal> monthlyTrends = calculateMonthlyTrends(categoryTransactions);
        Map<String, BigDecimal> paymentMethodBreakdown = calculatePaymentMethodBreakdown(categoryTransactions);

        return AnalyticsDTO.builder()
                .totalIncome(totalIncome)
                .totalExpense(totalExpense)
                .netBalance(netBalance)
                .monthlySpending(monthlySpending)
                .monthlyIncome(monthlyIncome)
                .categoryBreakdown(categoryBreakdown)
                .transactionCountByCategory(transactionCountByCategory)
                .monthlyTrends(monthlyTrends)
                .paymentMethodBreakdown(paymentMethodBreakdown)
                .analysisDate(LocalDate.now())
                .totalTransactions(categoryTransactions.size())
                .build();
    }

    private BigDecimal calculateTotalByType(List<Transaction> transactions, TransactionType type) {
        return transactions.stream()
                .filter(t -> t.getType() == type)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateMonthlySpending(List<Transaction> transactions, LocalDate date, TransactionType type) {
        return transactions.stream()
                .filter(t -> t.getType() == type)
                .filter(t -> t.getDate().getYear() == date.getYear() && t.getDate().getMonth() == date.getMonth())
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    // Spending only: income must not be added into category totals
    private Map<String, BigDecimal> calculateCategoryBreakdown(List<Transaction> transactions) {
        return transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(
                        t -> t.getCategory() != null ? t.getCategory() : "Unknown",
                        Collectors.reducing(BigDecimal.ZERO,
                                Transaction::getAmount,
                                BigDecimal::add)
                ))
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().setScale(2, RoundingMode.HALF_UP)
                ));
    }

    private Map<String, Integer> calculateTransactionCountByCategory(List<Transaction> transactions) {
        return transactions.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getCategory() != null ? t.getCategory() : "Unknown",
                        Collectors.collectingAndThen(Collectors.counting(), Math::toIntExact)
                ));
    }

    private Map<String, BigDecimal> calculateMonthlyTrends(List<Transaction> transactions) {
        return transactions.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getDate().format(DateTimeFormatter.ofPattern("yyyy-MM")),
                        Collectors.reducing(BigDecimal.ZERO,
                                Transaction::getAmount,
                                BigDecimal::add)
                ))
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().setScale(2, RoundingMode.HALF_UP)
                ));
    }

    // Spending only, like the category breakdown
    private Map<String, BigDecimal> calculatePaymentMethodBreakdown(List<Transaction> transactions) {
        return transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(
                        t -> t.getPaymentMethod() != null ? t.getPaymentMethod().toString() : "Unknown",
                        Collectors.reducing(BigDecimal.ZERO,
                                Transaction::getAmount,
                                BigDecimal::add)
                ))
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().setScale(2, RoundingMode.HALF_UP)
                ));
    }

    public InsightsDTO getInsights(UUID userId) {
        List<Transaction> allTransactions = transactionRepository.findByUserId(userId);

        if (allTransactions.isEmpty()) {
            return InsightsDTO.builder()
                    .financialHealthScore(0)
                    .healthStatus("No Data")
                    .topSpendingCategory("N/A")
                    .topCategoryAmount(BigDecimal.ZERO)
                    .savingsRate(BigDecimal.ZERO)
                    .averageMonthlyExpense(BigDecimal.ZERO)
                    .averageMonthlyIncome(BigDecimal.ZERO)
                    .spendingTips(List.of("Start adding transactions to get personalized insights!"))
                    .build();
        }

        BigDecimal totalIncome = calculateTotalByType(allTransactions, TransactionType.INCOME);
        BigDecimal totalExpense = calculateTotalByType(allTransactions, TransactionType.EXPENSE);

        // Savings rate
        BigDecimal savingsRate = BigDecimal.ZERO;
        if (totalIncome.compareTo(BigDecimal.ZERO) > 0) {
            savingsRate = totalIncome.subtract(totalExpense)
                    .divide(totalIncome, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP);
        }

        // Top spending category (expenses only)
        Map<String, BigDecimal> expenseCategoryBreakdown = allTransactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(
                        t -> t.getCategory() != null ? t.getCategory() : "Unknown",
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));

        String topCategory = expenseCategoryBreakdown.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("N/A");

        BigDecimal topCategoryAmount = expenseCategoryBreakdown.getOrDefault(topCategory, BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);

        // Monthly averages (distinct months in data)
        long distinctMonths = allTransactions.stream()
                .map(t -> t.getDate().getYear() * 12 + t.getDate().getMonthValue())
                .distinct().count();

        BigDecimal divisor = BigDecimal.valueOf(Math.max(distinctMonths, 1));
        BigDecimal avgMonthlyExpense = totalExpense.divide(divisor, 2, RoundingMode.HALF_UP);
        BigDecimal avgMonthlyIncome = totalIncome.divide(divisor, 2, RoundingMode.HALF_UP);

        // Health score (0-100)
        int healthScore = 50; // baseline
        double savingsDouble = savingsRate.doubleValue();
        if (savingsDouble >= 30) healthScore = 90;
        else if (savingsDouble >= 20) healthScore = 75;
        else if (savingsDouble >= 10) healthScore = 60;
        else if (savingsDouble >= 0) healthScore = 45;
        else healthScore = Math.max(0, 30 + (int) savingsDouble); // negative savings

        String healthStatus;
        if (healthScore >= 80) healthStatus = "Excellent";
        else if (healthScore >= 60) healthStatus = "Good";
        else if (healthScore >= 40) healthStatus = "Fair";
        else healthStatus = "Poor";

        // Tips
        List<String> tips = new ArrayList<>();
        if (savingsDouble < 10) {
            tips.add("Try to save at least 10% of your income every month.");
        }
        if (savingsDouble < 0) {
            tips.add("You are spending more than you earn. Review your expenses immediately.");
        }
        if (!topCategory.equals("N/A")) {
            tips.add("Your highest spend is on '" + topCategory + "' (₹" + topCategoryAmount + "). Consider setting a budget for this category.");
        }
        if (savingsDouble >= 20) {
            tips.add("Great savings rate! Consider investing your surplus in SIP or FD.");
        }
        tips.add("Review UPI and digital wallet transactions — small spends add up quickly.");
        if (tips.size() < 2) {
            tips.add("Keep tracking your expenses regularly for better financial health.");
        }

        return InsightsDTO.builder()
                .financialHealthScore(healthScore)
                .healthStatus(healthStatus)
                .topSpendingCategory(topCategory)
                .topCategoryAmount(topCategoryAmount)
                .savingsRate(savingsRate)
                .averageMonthlyExpense(avgMonthlyExpense)
                .averageMonthlyIncome(avgMonthlyIncome)
                .spendingTips(tips)
                .build();
    }
}

