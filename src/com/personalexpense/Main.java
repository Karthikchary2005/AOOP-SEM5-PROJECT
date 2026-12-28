package com.personalexpense;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public class Main {
    private static final Scanner INPUT = new Scanner(System.in);
    private static ExpenseTrackerService tracker;

    public static void main(String[] args) {
        try {
            tracker = new ExpenseTrackerService(new FileStorage(Path.of("data", "expenses.txt")));
            System.out.println("\n========================================");
            System.out.println("       PERSONAL EXPENSE TRACKER");
            System.out.println("========================================");
            runMenu();
        } catch (IOException ex) {
            System.out.println("Could not load application data: " + ex.getMessage());
        }
    }

    private static void runMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n--------------- MAIN MENU ---------------");
            System.out.println("1. Add income");
            System.out.println("2. Add expense");
            System.out.println("3. View all transactions");
            System.out.println("4. Update a transaction");
            System.out.println("5. Delete a transaction");
            System.out.println("6. Set monthly budget");
            System.out.println("7. View monthly report");
            System.out.println("8. Search expenses by category");
            System.out.println("9. Exit");
            int choice = readInt("Choose an option: ");

            try {
                switch (choice) {
                    case 1 -> addTransaction(TransactionType.INCOME);
                    case 2 -> addTransaction(TransactionType.EXPENSE);
                    case 3 -> showTransactions(tracker.getAllTransactions());
                    case 4 -> updateTransaction();
                    case 5 -> deleteTransaction();
                    case 6 -> setBudget();
                    case 7 -> monthlyReport();
                    case 8 -> searchCategory();
                    case 9 -> {
                        running = false;
                        System.out.println("Your data is saved. Goodbye!");
                    }
                    default -> System.out.println("Please choose a number from 1 to 9.");
                }
            } catch (IOException | IllegalArgumentException ex) {
                System.out.println("Operation failed: " + ex.getMessage());
            }
        }
    }

    private static void addTransaction(TransactionType type) throws IOException {
        System.out.println("\n--- ADD " + type + " ---");
        Money amount = readMoney("Amount in rupees: ");
        LocalDate date = readDate("Date (YYYY-MM-DD): ");
        Category category = readCategory();
        String description = readNonEmpty("Description: ");
        Transaction saved = tracker.add(type, amount, date, category, description);
        System.out.println("Saved successfully. Transaction ID: " + saved.id());
        showBudgetAlert(YearMonth.from(date));
    }

    private static void updateTransaction() throws IOException {
        System.out.println("\n--- UPDATE TRANSACTION ---");
        showTransactions(tracker.getAllTransactions());
        UUID id = readUuid("Enter transaction ID: ");
        TransactionType type = readType();
        Money amount = readMoney("New amount in rupees: ");
        LocalDate date = readDate("New date (YYYY-MM-DD): ");
        Category category = readCategory();
        String description = readNonEmpty("New description: ");
        boolean updated = tracker.update(id, type, amount, date, category, description);
        System.out.println(updated ? "Transaction updated." : "Transaction ID not found.");
    }

    private static void deleteTransaction() throws IOException {
        System.out.println("\n--- DELETE TRANSACTION ---");
        showTransactions(tracker.getAllTransactions());
        UUID id = readUuid("Enter transaction ID: ");
        System.out.println(tracker.delete(id) ? "Transaction deleted." : "Transaction ID not found.");
    }

    private static void setBudget() throws IOException {
        System.out.println("\n--- SET MONTHLY BUDGET ---");
        YearMonth month = readMonth("Month (YYYY-MM): ");
        Money budget = readMoney("Budget in rupees: ");
        tracker.setMonthlyBudget(month, budget);
        System.out.println("Budget saved for " + month + ": " + budget);
        showBudgetAlert(month);
    }

    private static void monthlyReport() {
        System.out.println("\n--- MONTHLY REPORT ---");
        YearMonth month = readMonth("Month (YYYY-MM): ");
        Money income = tracker.totalFor(month, TransactionType.INCOME);
        Money expenses = tracker.totalFor(month, TransactionType.EXPENSE);
        System.out.println("\nReport for " + month);
        System.out.println("-----------------------------------------");
        System.out.println("Total income   : " + income);
        System.out.println("Total expenses : " + expenses);
        System.out.println("Net balance    : " + (income.paise() >= expenses.paise()
                ? new Money(income.paise() - expenses.paise())
                : "-" + new Money(expenses.paise() - income.paise())));
        tracker.getBudget(month).ifPresent(b -> System.out.println("Monthly budget : " + b));
        showBudgetAlert(month);
        System.out.println("\nExpenses by category:");
        for (Category category : Category.values()) {
            Money total = tracker.totalByCategory(month, category);
            if (total.paise() > 0) {
                System.out.println("  " + category + " : " + total);
            }
        }
    }

    private static void searchCategory() {
        System.out.println("\n--- SEARCH BY CATEGORY ---");
        Category category = readCategory();
        showTransactions(tracker.searchByCategory(category));
    }

    private static void showTransactions(List<Transaction> transactions) {
        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }
        System.out.println("\n------------------------------------------------------------------------------------------------");
        System.out.printf("%-12s %-9s %-12s %-15s %-36s %s%n",
                "DATE", "TYPE", "AMOUNT", "CATEGORY", "TRANSACTION ID", "DESCRIPTION");
        System.out.println("--------------------------------------------------------------------------------------------------------------------------------");
        for (Transaction t : transactions) {
            System.out.printf("%-12s %-9s %-12s %-15s %-36s %s%n",
                    t.date(), t.type(), t.amount(), t.category(),
                    t.id().toString(), t.description());
        }
        System.out.println("--------------------------------------------------------------------------------------------------------------------------------");
    }

    private static void showBudgetAlert(YearMonth month) {
        tracker.budgetStatus(month).ifPresent(status -> {
            System.out.println("\n[BUDGET STATUS] " + status);
        });
    }

    private static Money readMoney(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String value = INPUT.nextLine().trim();
                if (!value.matches("\\d+(\\.\\d{1,2})?")) {
                    throw new IllegalArgumentException("Enter a valid amount, e.g. 250 or 250.50.");
                }
                String[] parts = value.split("\\.", -1);
                long rupees = Long.parseLong(parts[0]);
                long paise = parts.length == 2
                        ? Long.parseLong((parts[1] + "00").substring(0, 2)) : 0;
                return new Money(Math.addExact(Math.multiplyExact(rupees, 100), paise));
            } catch (RuntimeException ex) {
                System.out.println("Invalid amount. " + ex.getMessage());
            }
        }
    }

    private static LocalDate readDate(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return LocalDate.parse(INPUT.nextLine().trim());
            } catch (DateTimeParseException ex) {
                System.out.println("Invalid date. Use YYYY-MM-DD.");
            }
        }
    }

    private static YearMonth readMonth(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return YearMonth.parse(INPUT.nextLine().trim());
            } catch (DateTimeParseException ex) {
                System.out.println("Invalid month. Use YYYY-MM.");
            }
        }
    }

    private static Category readCategory() {
        while (true) {
            System.out.println("Categories: " + String.join(", ",
                    java.util.Arrays.stream(Category.values()).map(Enum::name).toList()));
            System.out.print("Choose category: ");
            try {
                return Category.valueOf(INPUT.nextLine().trim().toUpperCase());
            } catch (IllegalArgumentException ex) {
                System.out.println("Unknown category. Please choose one from the list.");
            }
        }
    }

    private static TransactionType readType() {
        while (true) {
            System.out.print("Type (INCOME/EXPENSE): ");
            try {
                return TransactionType.valueOf(INPUT.nextLine().trim().toUpperCase());
            } catch (IllegalArgumentException ex) {
                System.out.println("Enter INCOME or EXPENSE.");
            }
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(INPUT.nextLine().trim());
            } catch (NumberFormatException ex) {
                System.out.println("Enter a valid whole number.");
            }
        }
    }

    private static UUID readUuid(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return UUID.fromString(INPUT.nextLine().trim());
            } catch (IllegalArgumentException ex) {
                System.out.println("Enter the full transaction ID printed when it was added.");
            }
        }
    }

    private static String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = INPUT.nextLine().trim();
            if (!value.isBlank()) {
                return value;
            }
            System.out.println("This field cannot be empty.");
        }
    }
}
