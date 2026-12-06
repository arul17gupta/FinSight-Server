package finance_tracker.backend.modules.transaction.services;

import finance_tracker.backend.modules.transaction.dto.TransactionDTO;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** All operations act on one user's transactions only. */
public interface TransactionService {

    TransactionDTO addTransaction(UUID userId, TransactionDTO transactionDTO);
    TransactionDTO getTransactionById(UUID userId, String id);
    List<TransactionDTO> getAllTransactions(UUID userId);
    TransactionDTO updateTransaction(UUID userId, String id, TransactionDTO transactionDTO);
    void deleteTransaction(UUID userId, String id);
    List<TransactionDTO> getTransactionsByCategory(UUID userId, String category);
    List<TransactionDTO> getTransactionsByDateRange(UUID userId, LocalDate start, LocalDate end);
}
