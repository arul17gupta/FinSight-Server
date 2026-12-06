package finance_tracker.backend.modules.demo;

import finance_tracker.backend.modules.transaction.entities.Transaction;
import finance_tracker.backend.modules.transaction.repositories.TransactionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

/**
 * Loads the demo dataset when finsight.demo.seed=true: on every startup and again
 * each night, so the charts always cover the last 12 months up to today.
 * Never enable this against a database with real data: it deletes all transactions first.
 */
@Slf4j
@Component
public class DemoDataSeeder {

    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");
    private static final int MONTHS = 12;
    private static final long SEED = 2026L;

    private final TransactionRepository repository;
    private final TransactionTemplate transactionTemplate;
    private final boolean enabled;

    public DemoDataSeeder(TransactionRepository repository,
                          TransactionTemplate transactionTemplate,
                          @Value("${finsight.demo.seed:false}") boolean enabled) {
        this.repository = repository;
        this.transactionTemplate = transactionTemplate;
        this.enabled = enabled;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void seedOnStartup() {
        if (enabled) {
            reseed();
        }
    }

    @Scheduled(cron = "0 0 3 * * *", zone = "Asia/Kolkata")
    public void nightlyReset() {
        if (enabled) {
            reseed();
        }
    }

    synchronized void reseed() {
        List<Transaction> data = DemoDataGenerator.generate(LocalDate.now(ZONE), MONTHS, SEED);
        transactionTemplate.executeWithoutResult(status -> {
            repository.deleteAllInBatch();
            repository.saveAll(data);
        });
        log.info("Demo data loaded: {} transactions", data.size());
    }
}
