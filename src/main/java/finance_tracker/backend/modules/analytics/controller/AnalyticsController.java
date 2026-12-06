package finance_tracker.backend.modules.analytics.controller;

import finance_tracker.backend.modules.analytics.dto.AnalyticsDTO;
import finance_tracker.backend.modules.analytics.dto.InsightsDTO;
import finance_tracker.backend.modules.analytics.dto.MonthlyAnalyticsDTO;
import finance_tracker.backend.modules.analytics.services.AnalyticsService;
import finance_tracker.backend.modules.auth.security.AuthUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Analytics over the signed-in user's own transactions. */
@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private static final int MAX_MONTHS = 24;

    private final AnalyticsService analyticsService;

    @GetMapping
    public AnalyticsDTO getOverallAnalytics(@AuthenticationPrincipal AuthUser user) {
        return analyticsService.getOverallAnalytics(user.id());
    }

    @GetMapping("/monthly")
    public List<MonthlyAnalyticsDTO> getMonthlyAnalytics(@AuthenticationPrincipal AuthUser user,
                                                         @RequestParam(defaultValue = "6") int months) {
        return analyticsService.getMonthlyAnalytics(user.id(), Math.max(1, Math.min(months, MAX_MONTHS)));
    }

    @GetMapping("/category/{category}")
    public AnalyticsDTO getCategoryAnalytics(@AuthenticationPrincipal AuthUser user,
                                             @PathVariable String category) {
        return analyticsService.getCategoryAnalytics(user.id(), category);
    }

    @GetMapping("/insights")
    public InsightsDTO getInsights(@AuthenticationPrincipal AuthUser user) {
        return analyticsService.getInsights(user.id());
    }
}
