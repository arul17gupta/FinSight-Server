package finance_tracker.backend.modules.transaction.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "transactions", indexes = @Index(name = "idx_transactions_user_id", columnList = "user_id"))
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "uuid")
    private UUID id;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type")
    private TransactionType type; // INCOME or EXPENSE

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method")
    private PaymentMethod paymentMethod; // CASH, CARD, UPI, etc.

    private String category; // e.g. Food, Travel, Rent

    private BigDecimal amount;

    private LocalDate date;

    /** Owner. Every read and write is scoped to the signed-in user's id. */
    @Column(name = "user_id", columnDefinition = "uuid")
    private UUID userId;
}
