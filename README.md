# Personal Expense Tracker (Java 21)

A menu-driven console application for tracking income, expenses and monthly budgets.
It uses a plain text data file, so no database installation is required.

## Features
- Add income and expenses
- View, update and delete transactions
- Search transactions by category
- Set a monthly budget and receive budget status alerts
- Monthly income, expense, balance and category report
- Saves data between runs in `data/expenses.txt`

## Requirements
- JDK 21
- Terminal / Command Prompt

## Run on Windows
1. Extract the ZIP file.
2. Open the extracted `PersonalExpenseTracker` folder.
3. Double-click `run.bat`, or open Command Prompt in this folder and run:
   `run.bat`

## Run on macOS / Linux
From this folder:
```bash
chmod +x run.sh
./run.sh
```

## Compile and run manually
```bash
javac -d out src/com/personalexpense/*.java
java -cp out com.personalexpense.Main
```

## Project structure
```text
PersonalExpenseTracker/
├── src/
│   └── com/personalexpense/
│       ├── Main.java
│       ├── Money.java
│       ├── Transaction.java
│       ├── TransactionType.java
│       ├── Category.java
│       ├── TransactionRepository.java
│       ├── FileStorage.java
│       └── ExpenseTrackerService.java
├── data/                  (created automatically)
├── run.bat
├── run.sh
└── README.md
```

## OOP concepts demonstrated
- **Encapsulation and invariants:** `Money` and `Transaction` validate their state.
- **Immutability:** `Money` and `Transaction` are Java records; updates create a replacement transaction.
- **Value modelling:** `Money` stores paise in a `long`, avoiding floating-point currency errors.
- **Typed identity:** `TransactionId` wraps a UUID instead of passing an unlabelled string around the model.
- **Enums:** transaction types and categories are restricted to known values.
- **Design by contract:** constructors reject invalid values; service operations preserve valid transaction state.
- **Dependency inversion:** `ExpenseTrackerService` depends on `TransactionRepository`, not directly on file-handling code.
- **Separation of responsibilities:** console interaction, business rules, domain model and file persistence are separated.

## Data file
The application creates `data/expenses.txt` automatically on first save.
Keep this file if you want to retain your records. Back it up before manually editing it.
