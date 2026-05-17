package finance_tracker.backend.modules.transaction.repositories;

import finance_tracker.backend.modules.transaction.entities.Transaction;
import finance_tracker.backend.modules.transaction.entities.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    List<Transaction> findByCategory(String category);

    List<Transaction> findByDateBetween(LocalDate start, LocalDate end);

    List<Transaction> findByType(TransactionType type);

    List<Transaction> findByCategoryAndType(String category, TransactionType type);
}
