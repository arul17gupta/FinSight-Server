package finance_tracker.backend.modules.analytics.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class AnalyticsDTO {
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal netBalance;
    private BigDecimal monthlySpending;
    private BigDecimal monthlyIncome;
    private Map<String, BigDecimal> categoryBreakdown;
    private Map<String, Integer> transactionCountByCategory;
    private Map<String, BigDecimal> monthlyTrends;
    private Map<String, BigDecimal> paymentMethodBreakdown;
    private LocalDate analysisDate;
    private int totalTransactions;
}

