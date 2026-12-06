package finance_tracker.backend.modules.transaction.services;

import finance_tracker.backend.modules.transaction.dto.TransactionDTO;
import finance_tracker.backend.modules.transaction.entities.Transaction;
import finance_tracker.backend.modules.transaction.exception.TransactionNotFoundException;
import finance_tracker.backend.modules.transaction.repositories.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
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

    private Transaction convertToEntity(TransactionDTO dto) {
        return Transaction.builder()
                .description(dto.getDescription())
                .type(dto.getType())
                .paymentMethod(dto.getPaymentMethod())
                .category(normalizeCategory(dto.getCategory()))
                .amount(dto.getAmount())
                .date(dto.getDate())
                .build();
    }

    // The Android app and SMS simulator send "Other"; the web app uses "Others".
    private String normalizeCategory(String category) {
        return "Other".equalsIgnoreCase(category) ? "Others" : category;
    }

    @Override
    public TransactionDTO addTransaction(TransactionDTO transactionDTO) {
        Transaction saved = transactionRepository.save(convertToEntity(transactionDTO));
        return convertToDTO(saved);
    }

    @Override
    public TransactionDTO getTransactionById(String id) {
        return transactionRepository.findById(UUID.fromString(id))
                .map(this::convertToDTO)
                .orElseThrow(() -> new TransactionNotFoundException(id));
    }

    @Override
    public List<TransactionDTO> getAllTransactions() {
        return transactionRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public TransactionDTO updateTransaction(String id, TransactionDTO transactionDTO) {
        Transaction existing = transactionRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new TransactionNotFoundException(id));

        existing.setDescription(transactionDTO.getDescription());
        existing.setType(transactionDTO.getType());
        existing.setPaymentMethod(transactionDTO.getPaymentMethod());
        existing.setCategory(normalizeCategory(transactionDTO.getCategory()));
        existing.setAmount(transactionDTO.getAmount());
        existing.setDate(transactionDTO.getDate());

        return convertToDTO(transactionRepository.save(existing));
    }

    @Override
    public void deleteTransaction(String id) {
        UUID uuid = UUID.fromString(id);
        if (!transactionRepository.existsById(uuid)) {
            throw new TransactionNotFoundException(id);
        }
        transactionRepository.deleteById(uuid);
    }

    @Override
    public List<TransactionDTO> getTransactionsByCategory(String category) {
        return transactionRepository.findByCategory(category)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<TransactionDTO> getTransactionsByDateRange(LocalDate start, LocalDate end) {
        return transactionRepository.findByDateBetween(start, end)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
}

