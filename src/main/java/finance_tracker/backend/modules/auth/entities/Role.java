package finance_tracker.backend.modules.auth.entities;

/**
 * USER: manages their own transactions.
 * ADMIN: everything a USER can do, plus the user list.
 * DEMO: the shared recruiter account; can read its sample data but never change it.
 */
public enum Role {
    USER,
    ADMIN,
    DEMO;

    public boolean canEditTransactions() {
        return this != DEMO;
    }

    public boolean canManageUsers() {
        return this == ADMIN;
    }
}
