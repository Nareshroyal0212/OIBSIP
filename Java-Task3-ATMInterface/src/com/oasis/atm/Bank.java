package com.oasis.atm;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class Bank {
    public enum TransferResult {
        SUCCESS,
        RECIPIENT_NOT_FOUND,
        SAME_ACCOUNT,
        INSUFFICIENT_FUNDS,
        INVALID_AMOUNT
    }

    private final Map<String, Account> accounts = new LinkedHashMap<>();

    public Bank() {
        seedAccounts();
    }

    private void seedAccounts() {
        addAccount(new Account("1001", "1234", "Naresh Reddy", 25000.00));
        addAccount(new Account("1002", "5678", "Ananya Verma", 18500.00));
        addAccount(new Account("1003", "4321", "Rohan Mehta", 12000.00));
    }

    public void addAccount(Account account) {
        accounts.put(account.getUserId(), account);
    }

    public Account findAccount(String userId) {
        if (userId == null) {
            return null;
        }
        return accounts.get(userId.trim());
    }

    public Account authenticate(String userId, String pin) {
        Account account = findAccount(userId);
        if (account != null && account.verifyPin(pin)) {
            return account;
        }
        return null;
    }

    public TransferResult transfer(Account sender, String recipientId, double amount) {
        if (amount <= 0) {
            return TransferResult.INVALID_AMOUNT;
        }
        if (recipientId == null || recipientId.trim().isEmpty()) {
            return TransferResult.RECIPIENT_NOT_FOUND;
        }
        String trimmedRecipient = recipientId.trim();
        if (sender.getUserId().equals(trimmedRecipient)) {
            return TransferResult.SAME_ACCOUNT;
        }
        Account recipient = findAccount(trimmedRecipient);
        if (recipient == null) {
            return TransferResult.RECIPIENT_NOT_FOUND;
        }
        if (!sender.debitForTransfer(amount, recipient.getUserId())) {
            return TransferResult.INSUFFICIENT_FUNDS;
        }
        recipient.creditFromTransfer(amount, sender.getUserId());
        return TransferResult.SUCCESS;
    }

    public Collection<Account> getAllAccounts() {
        return accounts.values();
    }
}
