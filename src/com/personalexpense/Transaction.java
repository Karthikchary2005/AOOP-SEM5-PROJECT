package com.personalexpense;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * An immutable income or expense transaction.
 */
public record Transaction(
        TransactionId id,
        TransactionType type,
        Money amount,
        LocalDate date,
        Category category,
        String description) {

    public Transaction {
        Objects.requireNonNull(id, "Transaction ID is required.");
        Objects.requireNonNull(type, "Transaction type is required.");
        Objects.requireNonNull(amount, "Amount is required.");
        Objects.requireNonNull(date, "Date is required.");
        Objects.requireNonNull(category, "Category is required.");

        description = Objects.requireNonNull(description, "Description is required.").trim();
        if (description.isBlank()) {
            throw new IllegalArgumentException("Description cannot be empty.");
        }
    }

    public static Transaction create(TransactionType type, Money amount,
                                     LocalDate date, Category category, String description) {
        return new Transaction(new TransactionId(UUID.randomUUID()), type,
                amount, date, category, description);
    }

    public record TransactionId(UUID value) {
        public TransactionId {
            Objects.requireNonNull(value, "ID value is required.");
        }

        public static TransactionId fromString(String value) {
            return new TransactionId(UUID.fromString(value));
        }

        @Override
        public String toString() {
            return value.toString();
        }
    }
}
