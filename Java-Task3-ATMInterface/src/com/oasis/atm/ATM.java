package com.oasis.atm;

import java.util.List;
import java.util.Scanner;

public class ATM {
    private static final int MAX_LOGIN_ATTEMPTS = 3;

    private final Bank bank;
    private final Scanner scanner;

    public ATM(Bank bank, Scanner scanner) {
        this.bank = bank;
        this.scanner = scanner;
    }

    public void start() {
        printBanner();
        Account activeAccount = promptLogin();
        if (activeAccount == null) {
            System.out.println("\nAccess denied: maximum of " + MAX_LOGIN_ATTEMPTS
                    + " incorrect attempts reached.");
            System.out.println("Card ejected for security. Please contact your bank.");
            return;
        }

        System.out.printf("%nWelcome, %s! (Account ID: %s)%n",
                activeAccount.getHolderName(), activeAccount.getUserId());
        runMenu(activeAccount);
    }

    private void printBanner() {
        System.out.println("====================================================");
        System.out.println("              WELCOME TO OASIS BANK ATM             ");
        System.out.println("====================================================");
        System.out.println("Demo Accounts (ID / PIN): 1001/1234 | 1002/5678 | 1003/4321");
        System.out.println();
    }

    private Account promptLogin() {
        for (int attempt = 1; attempt <= MAX_LOGIN_ATTEMPTS; attempt++) {
            System.out.print("Enter User ID: ");
            String userId = readLineSafe();
            if (userId == null) {
                return null;
            }
            System.out.print("Enter PIN: ");
            String pin = readLineSafe();
            if (pin == null) {
                return null;
            }

            Account account = bank.authenticate(userId, pin);
            if (account != null) {
                return account;
            }

            int remaining = MAX_LOGIN_ATTEMPTS - attempt;
            if (remaining > 0) {
                System.out.println("Invalid User ID or PIN. Attempts remaining: " + remaining + "\n");
            }
        }
        return null;
    }

    private void runMenu(Account account) {
        boolean running = true;
        while (running) {
            System.out.println("\n----------------------------------------------------");
            System.out.printf("Account: %s (%s) | Balance: Rs. %.2f%n",
                    account.getHolderName(), account.getUserId(), account.getBalance());
            System.out.println("----------------------------------------------------");
            System.out.println("1. Transaction History");
            System.out.println("2. Withdraw");
            System.out.println("3. Deposit");
            System.out.println("4. Transfer");
            System.out.println("5. Quit");
            System.out.print("Select an option (1-5): ");

            String choice = readLineSafe();
            if (choice == null) {
                System.out.println("\nSession ended. Goodbye!");
                return;
            }

            switch (choice.trim()) {
                case "1" -> showHistory(account);
                case "2" -> handleWithdraw(account);
                case "3" -> handleDeposit(account);
                case "4" -> handleTransfer(account);
                case "5" -> {
                    System.out.println("\nThank you for banking with Oasis Bank ATM. Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid choice. Please enter a number from 1 to 5.");
            }
        }
    }

    private void showHistory(Account account) {
        List<Transaction> history = account.getTransactionHistory();
        System.out.println("\n--- Transaction History ---");
        if (history.isEmpty()) {
            System.out.println("No transactions recorded in this session yet.");
            return;
        }
        System.out.println(String.format("%-19s | %-13s | %10s | %12s | %s",
                "Timestamp", "Type", "Amount", "Balance", "Details"));
        System.out.println("------------------------------------------------------------------------------------");
        for (Transaction tx : history) {
            System.out.println(tx.formatRow());
        }
    }

    private void handleWithdraw(Account account) {
        Double amount = promptPositiveAmount("Enter withdrawal amount: Rs. ");
        if (amount == null) {
            return;
        }
        if (account.withdraw(amount)) {
            System.out.printf("Withdrawal successful! Dispensed Rs. %.2f | New balance: Rs. %.2f%n",
                    amount, account.getBalance());
        } else {
            System.out.printf("Insufficient Funds. Available balance: Rs. %.2f%n",
                    account.getBalance());
        }
    }

    private void handleDeposit(Account account) {
        Double amount = promptPositiveAmount("Enter deposit amount: Rs. ");
        if (amount == null) {
            return;
        }
        account.deposit(amount);
        System.out.printf("Deposit successful! Added Rs. %.2f | New balance: Rs. %.2f%n",
                amount, account.getBalance());
    }

    private void handleTransfer(Account account) {
        System.out.print("Enter recipient Account ID: ");
        String recipientId = readLineSafe();
        if (recipientId == null || recipientId.trim().isEmpty()) {
            System.out.println("Transfer cancelled: recipient Account ID cannot be empty.");
            return;
        }
        recipientId = recipientId.trim();

        if (account.getUserId().equals(recipientId)) {
            System.out.println("You cannot transfer funds to your own account.");
            return;
        }
        Account recipient = bank.findAccount(recipientId);
        if (recipient == null) {
            System.out.println("Recipient account '" + recipientId + "' was not found.");
            return;
        }

        Double amount = promptPositiveAmount("Enter transfer amount: Rs. ");
        if (amount == null) {
            return;
        }

        Bank.TransferResult result = bank.transfer(account, recipientId, amount);
        switch (result) {
            case SUCCESS -> System.out.printf(
                    "Transfer successful! Sent Rs. %.2f to %s (%s). New balance: Rs. %.2f%n",
                    amount, recipient.getHolderName(), recipient.getUserId(), account.getBalance());
            case INSUFFICIENT_FUNDS -> System.out.printf(
                    "Insufficient Funds. Available balance: Rs. %.2f%n", account.getBalance());
            case RECIPIENT_NOT_FOUND -> System.out.println("Recipient account was not found.");
            case SAME_ACCOUNT -> System.out.println("You cannot transfer funds to your own account.");
            case INVALID_AMOUNT -> System.out.println("Amount must be greater than zero.");
        }
    }

    private Double promptPositiveAmount(String prompt) {
        System.out.print(prompt);
        String raw = readLineSafe();
        if (raw == null || raw.trim().isEmpty()) {
            System.out.println("Cancelled: no amount entered.");
            return null;
        }
        try {
            double value = Double.parseDouble(raw.trim());
            if (Double.isNaN(value) || Double.isInfinite(value) || value <= 0) {
                System.out.println("Please enter an amount greater than 0.");
                return null;
            }
            // Round to 2 decimal places for currency consistency
            return Math.round(value * 100.0) / 100.0;
        } catch (NumberFormatException ex) {
            System.out.println("Invalid amount. Please enter a numeric value.");
            return null;
        }
    }

    private String readLineSafe() {
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine();
    }
}
