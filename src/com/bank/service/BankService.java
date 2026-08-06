package com.bank.service;

import com.bank.model.Account;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BankService {
    private final Map<String, Account> accounts = new LinkedHashMap<>();

    public Account createAccount(String number, String owner, double initialBalance) {
        if (accounts.containsKey(number)) {
            throw new IllegalArgumentException("Счёт " + number + " уже существует");
        }
        Account account = new Account(number, owner, initialBalance);
        accounts.put(number, account);
        return account;
    }

    public Optional<Account> findAccount(String number) {
        return Optional.ofNullable(accounts.get(number));
    }

    public List<Account> getAllAccounts() {
        return List.copyOf(accounts.values());
    }

    public void deposit(String number, double amount) {
        Account account = requireAccount(number);
        account.deposit(amount, "Пополнение счёта");
    }

    public void withdraw(String number, double amount) {
        Account account = requireAccount(number);
        account.withdraw(amount, "Снятие со счёта");
    }

    public void transfer(String fromNumber, String toNumber, double amount) {
        if (fromNumber.equals(toNumber)) {
            throw new IllegalArgumentException("Нельзя переводить на тот же счёт");
        }
        Account from = requireAccount(fromNumber);
        Account to = requireAccount(toNumber);
        from.sendTransfer(amount, "Перевод на счёт " + toNumber);
        to.receiveTransfer(amount, "Перевод со счёта " + fromNumber);
    }

    private Account requireAccount(String number) {
        return findAccount(number)
                .orElseThrow(() -> new IllegalArgumentException("Счёт " + number + " не найден"));
    }
}
