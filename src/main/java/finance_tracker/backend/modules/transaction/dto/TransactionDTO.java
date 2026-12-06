package finance_tracker.backend.modules.transaction.dto;

import finance_tracker.backend.modules.transaction.entities.PaymentMethod;
import finance_tracker.backend.modules.transaction.entities.TransactionType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class TransactionDTO {

    private String id;

    @NotBlank(message = "Description is required")
    @Size(max = 100, message = "Description must be 100 characters or fewer")
    private String description;

    @NotNull(message = "Type is required")
    private TransactionType type;

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

    @NotBlank(message = "Category is required")
    @Size(max = 40, message = "Category must be 40 characters or fewer")
    private String category;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be greater than 0")
    @DecimalMax(value = "10000000", message = "Amount is too large")
    private BigDecimal amount;

    @NotNull(message = "Date is required")
    @PastOrPresent(message = "Date cannot be in the future")
    private LocalDate date;
}
