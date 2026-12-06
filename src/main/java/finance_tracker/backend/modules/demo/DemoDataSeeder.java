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
import java.util.UUID;

/**
 * Gives the demo account a fresh year of sample data on every startup and again each night,
 * so the charts always cover the last 12 months up to today. Only the demo account's rows
 * (and rows from before accounts existed) are replaced; real users' data is never touched.
 */
@Slf4j
@Component
public class DemoDataSeeder {

    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");
    private static final int MONTHS = 12;
    private static final long SEED = 2026L;

    private final TransactionRepository repository;
    private final DemoAccount demoAccount;
    private final TransactionTemplate transactionTemplate;
    private final boolean enabled;

    public DemoDataSeeder(TransactionRepository repository,
                          DemoAccount demoAccount,
                          TransactionTemplate transactionTemplate,
                          @Value("${finsight.demo.seed:true}") boolean enabled) {
        this.repository = repository;
        this.demoAccount = demoAccount;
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
        UUID demoUserId = demoAccount.ensureExists();
        List<Transaction> data = DemoDataGenerator.generate(LocalDate.now(ZONE), MONTHS, SEED);
        data.forEach(t -> t.setUserId(demoUserId));
        Integer removed = transactionTemplate.execute(status -> {
            int deleted = repository.deleteByUserIdOrUnowned(demoUserId);
            repository.saveAll(data);
            return deleted;
        });
        log.info("Demo data loaded: {} transactions (replaced {})", data.size(), removed);
    }
}
