package com.personalexpense;

import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

/**
 * Application rules for income, expenses, budgets and reports.
 */
public class ExpenseTrackerService {
    private final TransactionRepository repository;
    private final List<Transaction> transactions;
    private final Map<YearMonth, Money> budgets;

    public ExpenseTrackerService(TransactionRepository repository) throws IOException {
        this.repository = Objects.requireNonNull(repository);
        this.transactions = new ArrayList<>(repository.loadTransactions());
        this.budgets = new TreeMap<>(repository.loadBudgets());
    }

    public List<Transaction> getAllTransactions() {
        return transactions.stream()
                .sorted(Comparator.comparing(Transaction::date).reversed())
                .toList();
    }

    public Transaction add(TransactionType type, Money amount, LocalDate date,
                           Category category, String description) throws IOException {
        Transaction transaction = Transaction.create(type, amount, date, category, description);
        transactions.add(transaction);
        repository.saveTransactions(transactions);
        return transaction;
    }

    public boolean delete(UUID id) throws IOException {
        boolean removed = transactions.removeIf(t -> t.id().value().equals(id));
        if (removed) {
            repository.saveTransactions(transactions);
        }
        return removed;
    }

    public boolean update(UUID id, TransactionType type, Money amount, LocalDate date,
                          Category category, String description) throws IOException {
        for (int i = 0; i < transactions.size(); i++) {
            if (transactions.get(i).id().value().equals(id)) {
                transactions.set(i, new Transaction(transactions.get(i).id(),
                        type, amount, date, category, description));
                repository.saveTransactions(transactions);
                return true;
            }
        }
        return false;
    }

    public void setMonthlyBudget(YearMonth month, Money budget) throws IOException {
        budgets.put(month, budget);
        repository.saveBudgets(budgets);
    }

    public Optional<Money> getBudget(YearMonth month) {
        return Optional.ofNullable(budgets.get(month));
    }

    public List<Transaction> searchByCategory(Category category) {
        return getAllTransactions().stream()
                .filter(t -> t.category() == category)
                .toList();
    }

    public List<Transaction> transactionsFor(YearMonth month) {
        return getAllTransactions().stream()
                .filter(t -> YearMonth.from(t.date()).equals(month))
                .toList();
    }

    public Money totalFor(YearMonth month, TransactionType type) {
        long total = transactionsFor(month).stream()
                .filter(t -> t.type() == type)
                .mapToLong(t -> t.amount().paise())
                .sum();
        return new Money(total);
    }

    public Money balanceFor(YearMonth month) {
        return totalFor(month, TransactionType.INCOME)
                .minusOrZero(totalFor(month, TransactionType.EXPENSE));
    }

    public Money totalByCategory(YearMonth month, Category category) {
        long total = transactionsFor(month).stream()
                .filter(t -> t.type() == TransactionType.EXPENSE && t.category() == category)
                .mapToLong(t -> t.amount().paise())
                .sum();
        return new Money(total);
    }

    public Optional<String> budgetStatus(YearMonth month) {
        Money budget = budgets.get(month);
        if (budget == null) {
            return Optional.empty();
        }
        Money spent = totalFor(month, TransactionType.EXPENSE);
        if (spent.paise() > budget.paise()) {
            return Optional.of("OVER BUDGET by " + new Money(spent.paise() - budget.paise()));
        }
        if (spent.paise() == budget.paise()) {
            return Optional.of("You have reached your monthly budget.");
        }
        return Optional.of("Remaining budget: " + new Money(budget.paise() - spent.paise()));
    }
}
