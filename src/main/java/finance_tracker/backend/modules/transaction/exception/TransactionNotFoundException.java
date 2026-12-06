package finance_tracker.backend.modules.transaction.exception;

public class TransactionNotFoundException extends RuntimeException {

    public TransactionNotFoundException(String id) {
        super("Transaction not found with id: " + id);
    }
}
