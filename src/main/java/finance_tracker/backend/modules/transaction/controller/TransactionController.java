package finance_tracker.backend.modules.transaction.controller;

import finance_tracker.backend.modules.auth.security.AuthUser;
import finance_tracker.backend.modules.transaction.dto.TransactionDTO;
import finance_tracker.backend.modules.transaction.services.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/** The signed-in user's transactions. Writes need the USER or ADMIN role (see SecurityConfig). */
@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService service;

    @GetMapping
    public List<TransactionDTO> getAll(@AuthenticationPrincipal AuthUser user) {
        return service.getAllTransactions(user.id());
    }

    @GetMapping("/{id}")
    public TransactionDTO getById(@AuthenticationPrincipal AuthUser user, @PathVariable String id) {
        return service.getTransactionById(user.id(), id);
    }

    @PostMapping
    public ResponseEntity<TransactionDTO> add(@AuthenticationPrincipal AuthUser user,
                                              @Valid @RequestBody TransactionDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addTransaction(user.id(), dto));
    }

    @PutMapping("/{id}")
    public TransactionDTO update(@AuthenticationPrincipal AuthUser user,
                                 @PathVariable String id,
                                 @Valid @RequestBody TransactionDTO dto) {
        return service.updateTransaction(user.id(), id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal AuthUser user, @PathVariable String id) {
        service.deleteTransaction(user.id(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/category/{category}")
    public List<TransactionDTO> getByCategory(@AuthenticationPrincipal AuthUser user,
                                              @PathVariable String category) {
        return service.getTransactionsByCategory(user.id(), category);
    }

    @GetMapping("/date-range")
    public List<TransactionDTO> getByDateRange(
            @AuthenticationPrincipal AuthUser user,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return service.getTransactionsByDateRange(user.id(), startDate, endDate);
    }
}
