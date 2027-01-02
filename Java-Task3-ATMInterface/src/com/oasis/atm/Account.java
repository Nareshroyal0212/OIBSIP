package com.oasis.atm;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Account {
    private final String userId;
    private String pin;
    private final String holderName;
    private double balance;
    private final ArrayList<Transaction> transactions;

    public Account(String userId, String pin, String holderName, double initialBalance) {
        this.userId = userId;
        this.pin = pin;
        this.holderName = holderName;
        this.balance = initialBalance;
        this.transactions = new ArrayList<>();
    }

    public String getUserId() {
        return userId;
    }

    public String getHolderName() {
        return holderName;
    }

    public double getBalance() {
        return balance;
    }

    public boolean verifyPin(String enteredPin) {
        return enteredPin != null && pin.equals(enteredPin.trim());
    }

    public void setPin(String newPin) {
        this.pin = newPin;
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive.");
        }
        balance += amount;
        transactions.add(new Transaction("DEPOSIT", amount, balance, "Cash deposit"));
    }

    public boolean withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive.");
        }
        if (amount > balance) {
            return false;
        }
        balance -= amount;
        transactions.add(new Transaction("WITHDRAW", amount, balance, "ATM cash withdrawal"));
        return true;
    }

    public boolean debitForTransfer(double amount, String recipientId) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive.");
        }
        if (amount > balance) {
            return false;
        }
        balance -= amount;
        transactions.add(new Transaction("TRANSFER OUT", amount, balance, "To account " + recipientId));
        return true;
    }

    public void creditFromTransfer(double amount, String senderId) {
        balance += amount;
        transactions.add(new Transaction("TRANSFER IN", amount, balance, "From account " + senderId));
    }

    public List<Transaction> getTransactionHistory() {
        return Collections.unmodifiableList(transactions);
    }
}
