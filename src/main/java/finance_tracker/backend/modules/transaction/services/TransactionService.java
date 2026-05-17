// TransactionService.java
package finance_tracker.backend.modules.transaction.services;

import finance_tracker.backend.modules.transaction.dto.TransactionDTO;

import java.time.LocalDate;
import java.util.List;

public interface TransactionService {

    TransactionDTO addTransaction(TransactionDTO transactionDTO);
    TransactionDTO getTransactionById(String id);
    List<TransactionDTO> getAllTransactions();
    TransactionDTO updateTransaction(String id, TransactionDTO transactionDTO);
    void deleteTransaction(String id);
    List<TransactionDTO> getTransactionsByCategory(String category);
    List<TransactionDTO> getTransactionsByDateRange(LocalDate start, LocalDate end);
}
