// TransactionDTO.java
package finance_tracker.backend.modules.transaction.dto;

import finance_tracker.backend.modules.transaction.entities.TransactionType;
import finance_tracker.backend.modules.transaction.entities.PaymentMethod;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class TransactionDTO {

    private String id;
    private String description;
    private TransactionType type;
    private PaymentMethod paymentMethod;
    private String category;
    private BigDecimal amount;
    private LocalDate date;

}

