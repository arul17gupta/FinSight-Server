// TransactionController.java
package finance_tracker.backend.modules.transaction.controller;

import finance_tracker.backend.modules.transaction.dto.TransactionDTO;
import finance_tracker.backend.modules.transaction.services.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TransactionController {

    private final TransactionService service;

    // GET all transactions
    @GetMapping
    public ResponseEntity<List<TransactionDTO>> getAll() {
        return ResponseEntity.ok(service.getAllTransactions());
    }

    // GET transaction by ID
    @GetMapping("/{id}")
    public ResponseEntity<TransactionDTO> getById(@PathVariable String id) {
        return ResponseEntity.ok(service.getTransactionById(id));
    }

    // POST create new transaction
    @PostMapping
    public ResponseEntity<TransactionDTO> add(@RequestBody TransactionDTO dto) {
        return ResponseEntity.ok(service.addTransaction(dto));
    }

    // PUT update existing transaction
    @PutMapping("/{id}")
    public ResponseEntity<TransactionDTO> update(@PathVariable String id, @RequestBody TransactionDTO dto) {
        return ResponseEntity.ok(service.updateTransaction(id, dto));
    }

    // DELETE transaction
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.deleteTransaction(id);
        return ResponseEntity.noContent().build();
    }

    // GET transactions by category
    @GetMapping("/category/{category}")
    public ResponseEntity<List<TransactionDTO>> getByCategory(@PathVariable String category) {
        return ResponseEntity.ok(service.getTransactionsByCategory(category));
    }

    // GET transactions by date range
    @GetMapping("/date-range")
    public ResponseEntity<List<TransactionDTO>> getByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(service.getTransactionsByDateRange(startDate, endDate));
    }
}
