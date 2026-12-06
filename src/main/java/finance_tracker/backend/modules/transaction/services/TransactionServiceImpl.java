package finance_tracker.backend.modules.transaction.services;

import finance_tracker.backend.modules.transaction.dto.TransactionDTO;
import finance_tracker.backend.modules.transaction.entities.Transaction;
import finance_tracker.backend.modules.transaction.exception.TransactionNotFoundException;
import finance_tracker.backend.modules.transaction.repositories.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;

    private TransactionDTO convertToDTO(Transaction transaction) {
        return TransactionDTO.builder()
                .id(transaction.getId() != null ? transaction.getId().toString() : null)
                .description(transaction.getDescription())
                .type(transaction.getType())
                .paymentMethod(transaction.getPaymentMethod())
                .category(transaction.getCategory())
                .amount(transaction.getAmount())
                .date(transaction.getDate())
                .build();
    }

    private Transaction convertToEntity(UUID userId, TransactionDTO dto) {
        return Transaction.builder()
                .description(dto.getDescription().trim())
                .type(dto.getType())
                .paymentMethod(dto.getPaymentMethod())
                .category(normalizeCategory(dto.getCategory()))
                .amount(dto.getAmount())
                .date(dto.getDate())
                .userId(userId)
                .build();
    }

    // The Android app and SMS simulator send "Other"; the web app uses "Others".
    private String normalizeCategory(String category) {
        return "Other".equalsIgnoreCase(category) ? "Others" : category;
    }

    // Another user's transaction looks exactly like a missing one: 404, never 403
    private Transaction findOwned(UUID userId, String id) {
        return transactionRepository.findByIdAndUserId(UUID.fromString(id), userId)
                .orElseThrow(() -> new TransactionNotFoundException(id));
    }

    @Override
    public TransactionDTO addTransaction(UUID userId, TransactionDTO transactionDTO) {
        return convertToDTO(transactionRepository.save(convertToEntity(userId, transactionDTO)));
    }

    @Override
    public TransactionDTO getTransactionById(UUID userId, String id) {
        return convertToDTO(findOwned(userId, id));
    }

    @Override
    public List<TransactionDTO> getAllTransactions(UUID userId) {
        return transactionRepository.findByUserId(userId).stream().map(this::convertToDTO).toList();
    }

    @Override
    public TransactionDTO updateTransaction(UUID userId, String id, TransactionDTO transactionDTO) {
        Transaction existing = findOwned(userId, id);
        existing.setDescription(transactionDTO.getDescription().trim());
        existing.setType(transactionDTO.getType());
        existing.setPaymentMethod(transactionDTO.getPaymentMethod());
        existing.setCategory(normalizeCategory(transactionDTO.getCategory()));
        existing.setAmount(transactionDTO.getAmount());
        existing.setDate(transactionDTO.getDate());
        return convertToDTO(transactionRepository.save(existing));
    }

    @Override
    public void deleteTransaction(UUID userId, String id) {
        transactionRepository.delete(findOwned(userId, id));
    }

    @Override
    public List<TransactionDTO> getTransactionsByCategory(UUID userId, String category) {
        return transactionRepository.findByUserIdAndCategory(userId, category).stream()
                .map(this::convertToDTO).toList();
    }

    @Override
    public List<TransactionDTO> getTransactionsByDateRange(UUID userId, LocalDate start, LocalDate end) {
        return transactionRepository.findByUserIdAndDateBetween(userId, start, end).stream()
                .map(this::convertToDTO).toList();
    }
}
