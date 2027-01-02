# Online Examination System (Task 4)

A timed multiple-choice examination desktop application built with **Java Swing** for the **Oasis Infobyte Java Development Internship**.

## Features

- **Login Screen:** Username + password verification with error feedback on invalid credentials.
- **Profile Update Screen:** Update your **Display Name** and **Password** (with confirmation and length validation) before beginning the exam.
- **Configurable Exam Timer:** Defaults to **30 minutes (Standard)** with optional **10 minutes** and **1 minute (Quick Demo)** presets to test auto-submission easily.
- **Exam Interface (`CardLayout`):**
  - Displays one Java MCQ at a time with 4 options (`ButtonGroup` + `JRadioButton`).
  - **Previous** and **Next** navigation buttons plus a clickable question number palette (`1–10`) highlighting current and answered questions.
  - Always-visible **`MM:SS` countdown timer** powered by `javax.swing.Timer` (shifts amber under 5 min, red under 1 min, and **auto-submits** when it hits `00:00`).
  - **Submit Exam** button with confirmation dialog (warns if any questions are unanswered).
- **Result Screen:** Displays score (`X out of Y`), percentage, correct/incorrect counts, total time taken, and a scrollable color-coded **Answer Breakdown** table.
- **Session Management:**
  - Clicking the window close (`X`) button during an active exam triggers an `"Are you sure you want to quit?"` confirmation dialog.
  - **Logout** button on the Result and Profile screens clears the session and returns cleanly to the Login screen.

## Demo Accounts

| Username | Password | Display Name |
|---|---|---|
| `student` | `pass123` | Demo Student |
| `naresh` | `java2026` | Pusa Naresh Kumar Reddy |

## Project Structure

```text
Java-Task4-OnlineExaminationSystem/
├── run.bat
├── README.md
└── src/com/oasis/exam/
    ├── Main.java
    ├── Student.java
    ├── Question.java
    ├── QuestionBank.java
    ├── ExamSession.java
    ├── UiStyle.java
    └── ExamFrame.java
```

## How to Run

```bash
cd Java-Task4-OnlineExaminationSystem
javac -d out src/com/oasis/exam/*.java
java -cp out com.oasis.exam.Main
```

On Windows, you can also double-click `run.bat`.
