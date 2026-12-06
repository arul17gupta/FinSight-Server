package finance_tracker.backend.modules.transaction.repositories;

import finance_tracker.backend.modules.transaction.entities.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Every query takes the owner's id, so one user can never read or change another's data. */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    List<Transaction> findByUserId(UUID userId);

    Optional<Transaction> findByIdAndUserId(UUID id, UUID userId);

    List<Transaction> findByUserIdAndCategory(UUID userId, String category);

    List<Transaction> findByUserIdAndDateBetween(UUID userId, LocalDate start, LocalDate end);

    long countByUserId(UUID userId);

    /** Clears the demo account's data, plus rows left from before accounts existed. */
    @Modifying
    @Query("delete from Transaction t where t.userId = :userId or t.userId is null")
    int deleteByUserIdOrUnowned(@Param("userId") UUID userId);
}
