# ATM Interface (Task 3)

A console-based ATM simulation built using **Object-Oriented Programming (OOP)** principles in **Java** for the **Oasis Infobyte Java Development Internship**.

## Features

- **User ID & PIN Authentication**
  - Prompts for User ID and PIN on startup.
  - Locks out / denies access after **3 incorrect attempts**.
- **Banking Menu**
  1. **Transaction History:** Displays every transaction recorded in the current session using an `ArrayList<Transaction>` (timestamp, type, amount, updated balance, details).
  2. **Withdraw:** Validates positive input and available balance, prints `"Insufficient Funds"` if balance is too low, updates balance, and logs the withdrawal.
  3. **Deposit:** Validates positive input, updates balance, and logs the deposit.
  4. **Transfer:** Prompts for recipient Account ID and amount, checks recipient existence and prevents self-transfers, checks balance (`"Insufficient Funds"` if too low), updates both accounts, and logs `TRANSFER OUT` / `TRANSFER IN` entries.
  5. **Quit:** Displays a goodbye message and exits cleanly.
- **OOP Design (5 Classes)**
  - `Main` — Entry point initializing `Bank` and `ATM`
  - `ATM` — Console UI, login attempt tracking, `switch-case` menu, input validation
  - `Bank` — Holds seeded accounts, handles authentication and inter-account transfers
  - `Account` — Encapsulates private fields, balance checks, and `ArrayList<Transaction>` history
  - `Transaction` — Immutable record of each transaction with timestamp and formatted output

## Demo Accounts

| User ID | PIN | Account Holder | Starting Balance |
|---|---|---|---|
| `1001` | `1234` | Naresh Reddy | Rs. 25,000.00 |
| `1002` | `5678` | Ananya Verma | Rs. 18,500.00 |
| `1003` | `4321` | Rohan Mehta | Rs. 12,000.00 |

## Project Structure

```text
Java-Task3-ATMInterface/
├── run.bat
├── README.md
└── src/com/oasis/atm/
    ├── ATM.java
    ├── Account.java
    ├── Bank.java
    ├── Main.java
    └── Transaction.java
```

## How to Run

```bash
cd Java-Task3-ATMInterface
javac -d out src/com/oasis/atm/*.java
java -cp out com.oasis.atm.Main
```

On Windows, you can also run `run.bat`.
