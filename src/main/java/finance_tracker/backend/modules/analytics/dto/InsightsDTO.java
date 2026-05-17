package finance_tracker.backend.modules.analytics.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class InsightsDTO {

    private int financialHealthScore;          // 0–100
    private String healthStatus;               // "Excellent" / "Good" / "Fair" / "Poor"
    private String topSpendingCategory;        // Category with highest spend
    private BigDecimal topCategoryAmount;
    private BigDecimal savingsRate;            // (income - expense) / income * 100
    private BigDecimal averageMonthlyExpense;
    private BigDecimal averageMonthlyIncome;
    private List<String> spendingTips;         // Actionable advice
}
