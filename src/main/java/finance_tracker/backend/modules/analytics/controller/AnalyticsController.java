package finance_tracker.backend.modules.analytics.controller;

import finance_tracker.backend.modules.analytics.dto.AnalyticsDTO;
import finance_tracker.backend.modules.analytics.dto.InsightsDTO;
import finance_tracker.backend.modules.analytics.dto.MonthlyAnalyticsDTO;
import finance_tracker.backend.modules.analytics.services.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping
    public ResponseEntity<AnalyticsDTO> getOverallAnalytics() {
        return ResponseEntity.ok(analyticsService.getOverallAnalytics());
    }

    @GetMapping("/monthly")
    public ResponseEntity<List<MonthlyAnalyticsDTO>> getMonthlyAnalytics(
            @RequestParam(defaultValue = "6") int months) {
        return ResponseEntity.ok(analyticsService.getMonthlyAnalytics(months));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<AnalyticsDTO> getCategoryAnalytics(@PathVariable String category) {
        return ResponseEntity.ok(analyticsService.getCategoryAnalytics(category));
    }

    @GetMapping("/insights")
    public ResponseEntity<InsightsDTO> getInsights() {
        return ResponseEntity.ok(analyticsService.getInsights());
    }

    @GetMapping("/health")
    public String healthCheck() {
        return "Analytics service is running";
    }
}
