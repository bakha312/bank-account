package com.bank;

import com.bank.model.Account;
import com.bank.service.BankService;

import java.util.Locale;
import java.util.Scanner;

public class BankApp {
    public static void main(String[] args) {
        BankService bank = new BankService();
        bank.createAccount("1001", "Анна", 5000);
        bank.createAccount("1002", "Иван", 1200);

        Scanner scanner = new Scanner(System.in);
        printHelp();
        System.out.println("Bank Account готов. Демо-счета: 1001 (Анна), 1002 (Иван).");

        while (true) {
            System.out.print("> ");
            if (!scanner.hasNextLine()) {
                break;
            }

            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                continue;
            }

            String[] parts = input.split("\\s+");
            String command = parts[0].toLowerCase(Locale.ROOT);

            try {
                switch (command) {
                    case "accounts" -> handleAccounts(bank);
                    case "balance" -> handleBalance(bank, parts);
                    case "deposit" -> handleDeposit(bank, parts);
                    case "withdraw" -> handleWithdraw(bank, parts);
                    case "transfer" -> handleTransfer(bank, parts);
                    case "history" -> handleHistory(bank, parts);
                    case "create" -> handleCreate(bank, parts, input);
                    case "help" -> printHelp();
                    case "exit", "quit" -> {
                        System.out.println("До встречи!");
                        return;
                    }
                    default -> System.out.println("Неизвестная команда. Введите help.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Сумма должна быть числом, например: 150.50");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private static void handleAccounts(BankService bank) {
        bank.getAllAccounts().forEach(System.out::println);
    }

    private static void handleBalance(BankService bank, String[] parts) {
        if (parts.length != 2) {
            System.out.println("Использование: balance <номер счёта>");
            return;
        }
        bank.findAccount(parts[1]).ifPresentOrElse(
                account -> System.out.printf("Баланс: %.2f%n", account.getBalance()),
                () -> System.out.println("Счёт не найден.")
        );
    }

    private static void handleDeposit(BankService bank, String[] parts) {
        if (parts.length != 3) {
            System.out.println("Использование: deposit <номер> <сумма>");
            return;
        }
        double amount = Double.parseDouble(parts[2]);
        bank.deposit(parts[1], amount);
        printUpdatedBalance(bank, parts[1], "Пополнение выполнено.");
    }

    private static void handleWithdraw(BankService bank, String[] parts) {
        if (parts.length != 3) {
            System.out.println("Использование: withdraw <номер> <сумма>");
            return;
        }
        double amount = Double.parseDouble(parts[2]);
        bank.withdraw(parts[1], amount);
        printUpdatedBalance(bank, parts[1], "Снятие выполнено.");
    }

    private static void handleTransfer(BankService bank, String[] parts) {
        if (parts.length != 4) {
            System.out.println("Использование: transfer <откуда> <куда> <сумма>");
            return;
        }
        double amount = Double.parseDouble(parts[3]);
        bank.transfer(parts[1], parts[2], amount);
        System.out.println("Перевод выполнен.");
        printUpdatedBalance(bank, parts[1], null);
        printUpdatedBalance(bank, parts[2], null);
    }

    private static void handleHistory(BankService bank, String[] parts) {
        if (parts.length != 2) {
            System.out.println("Использование: history <номер счёта>");
            return;
        }
        bank.findAccount(parts[1]).ifPresentOrElse(
                account -> {
                    System.out.println("История счёта " + account.getNumber() + ":");
                    account.getHistory().forEach(System.out::println);
                },
                () -> System.out.println("Счёт не найден.")
        );
    }

    private static void handleCreate(BankService bank, String[] parts, String input) {
        if (parts.length < 4) {
            System.out.println("Использование: create <номер> <владелец> <начальный баланс>");
            return;
        }
        String number = parts[1];
        double initialBalance = Double.parseDouble(parts[parts.length - 1]);
        String owner = input.substring(input.indexOf(number) + number.length(), input.lastIndexOf(parts[parts.length - 1])).trim();
        if (owner.isEmpty()) {
            System.out.println("Укажите имя владельца.");
            return;
        }
        Account account = bank.createAccount(number, owner, initialBalance);
        System.out.println("Создан: " + account);
    }

    private static void printUpdatedBalance(BankService bank, String number, String message) {
        bank.findAccount(number).ifPresent(account -> {
            if (message != null) {
                System.out.println(message);
            }
            System.out.printf("Счёт %s: баланс %.2f%n", number, account.getBalance());
        });
    }

    private static void printHelp() {
        System.out.println("""
                Команды:
                  accounts                         — список всех счетов
                  balance <номер>                  — показать баланс
                  deposit <номер> <сумма>          — пополнить счёт
                  withdraw <номер> <сумма>         — снять деньги
                  transfer <откуда> <куда> <сумма> — перевод между счетами
                  history <номер>                  — история операций
                  create <номер> <владелец> <сумма> — создать новый счёт
                  help                             — справка
                  exit                             — выйти
                """);
    }
}
