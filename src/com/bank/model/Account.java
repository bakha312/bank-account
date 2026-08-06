package com.bank.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Account {
    private final String number;
    private final String owner;
    private double balance;
    private final List<Transaction> history = new ArrayList<>();

    public Account(String number, String owner, double initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Начальный баланс не может быть отрицательным");
        }
        this.number = number;
        this.owner = owner;
        this.balance = initialBalance;
        if (initialBalance > 0) {
            history.add(new Transaction(TransactionType.DEPOSIT, initialBalance, "Начальный депозит"));
        }
    }

    public String getNumber() {
        return number;
    }

    public String getOwner() {
        return owner;
    }

    public double getBalance() {
        return balance;
    }

    public List<Transaction> getHistory() {
        return Collections.unmodifiableList(history);
    }

    public void deposit(double amount, String description) {
        validateAmount(amount);
        balance += amount;
        history.add(new Transaction(TransactionType.DEPOSIT, amount, description));
    }

    public void withdraw(double amount, String description) {
        validateAmount(amount);
        if (amount > balance) {
            throw new IllegalStateException("Недостаточно средств. Баланс: " + balance);
        }
        balance -= amount;
        history.add(new Transaction(TransactionType.WITHDRAW, amount, description));
    }

    public void receiveTransfer(double amount, String description) {
        validateAmount(amount);
        balance += amount;
        history.add(new Transaction(TransactionType.TRANSFER_IN, amount, description));
    }

    public void sendTransfer(double amount, String description) {
        validateAmount(amount);
        if (amount > balance) {
            throw new IllegalStateException("Недостаточно средств для перевода. Баланс: " + balance);
        }
        balance -= amount;
        history.add(new Transaction(TransactionType.TRANSFER_OUT, amount, description));
    }

    private void validateAmount(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма должна быть больше нуля");
        }
    }

    @Override
    public String toString() {
        return String.format("Счёт %s (%s) — баланс: %.2f", number, owner, balance);
    }
}
