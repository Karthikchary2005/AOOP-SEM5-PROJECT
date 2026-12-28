package com.personalexpense;

import java.io.IOException;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

/**
 * Storage boundary. The service depends on this contract, not on file details.
 */
public interface TransactionRepository {
    List<Transaction> loadTransactions() throws IOException;
    void saveTransactions(List<Transaction> transactions) throws IOException;
    Map<YearMonth, Money> loadBudgets() throws IOException;
    void saveBudgets(Map<YearMonth, Money> budgets) throws IOException;
}
