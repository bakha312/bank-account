package com.bank.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    private final TransactionType type;
    private final double amount;
    private final LocalDateTime timestamp;
    private final String description;

    public Transaction(TransactionType type, double amount, String description) {
        this(type, amount, LocalDateTime.now(), description);
    }

    public Transaction(TransactionType type, double amount, LocalDateTime timestamp, String description) {
        this.type = type;
        this.amount = amount;
        this.timestamp = timestamp;
        this.description = description;
    }

    public TransactionType getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        String sign = switch (type) {
            case DEPOSIT, TRANSFER_IN -> "+";
            case WITHDRAW, TRANSFER_OUT -> "-";
        };
        return String.format(
                "[%s] %s%.2f — %s",
                timestamp.format(FORMATTER),
                sign,
                amount,
                description
        );
    }
}
