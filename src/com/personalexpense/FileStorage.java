package com.personalexpense;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.Base64;

/**
 * Simple text-file persistence. One file stores transactions and monthly budgets.
 */
public class FileStorage implements TransactionRepository {
    private final Path dataFile;

    public FileStorage(Path dataFile) {
        this.dataFile = Objects.requireNonNull(dataFile);
    }

    @Override
    public List<Transaction> loadTransactions() throws IOException {
        List<Transaction> transactions = new ArrayList<>();
        if (!Files.exists(dataFile)) {
            return transactions;
        }

        for (String line : Files.readAllLines(dataFile, StandardCharsets.UTF_8)) {
            if (line.isBlank() || !line.startsWith("T|")) {
                continue;
            }
            try {
                String[] parts = line.split("\\|", -1);
                Transaction transaction = new Transaction(
                        Transaction.TransactionId.fromString(parts[2]),
                        TransactionType.valueOf(parts[1]),
                        new Money(Long.parseLong(parts[3])),
                        LocalDate.parse(parts[4]),
                        Category.valueOf(parts[5]),
                        new String(Base64.getUrlDecoder().decode(parts[6]), StandardCharsets.UTF_8)
                );
                transactions.add(transaction);
            } catch (RuntimeException ex) {
                throw new IOException("Invalid transaction data in " + dataFile
                        + ". Check the data file. Details: " + ex.getMessage(), ex);
            }
        }
        return transactions;
    }

    @Override
    public void saveTransactions(List<Transaction> transactions) throws IOException {
        saveAll(transactions, loadBudgets());
    }

    @Override
    public Map<YearMonth, Money> loadBudgets() throws IOException {
        Map<YearMonth, Money> budgets = new TreeMap<>();
        if (!Files.exists(dataFile)) {
            return budgets;
        }

        for (String line : Files.readAllLines(dataFile, StandardCharsets.UTF_8)) {
            if (line.isBlank() || !line.startsWith("B|")) {
                continue;
            }
            try {
                String[] parts = line.split("\\|", -1);
                budgets.put(YearMonth.parse(parts[1]), new Money(Long.parseLong(parts[2])));
            } catch (RuntimeException ex) {
                throw new IOException("Invalid budget data in " + dataFile
                        + ". Details: " + ex.getMessage(), ex);
            }
        }
        return budgets;
    }

    @Override
    public void saveBudgets(Map<YearMonth, Money> budgets) throws IOException {
        saveAll(loadTransactions(), budgets);
    }

    private void saveAll(List<Transaction> transactions, Map<YearMonth, Money> budgets)
            throws IOException {
        Path parent = dataFile.toAbsolutePath().getParent();
        Files.createDirectories(parent);

        List<String> lines = new ArrayList<>();
        for (Transaction t : transactions) {
            String description = Base64.getUrlEncoder().encodeToString(
                    t.description().getBytes(StandardCharsets.UTF_8));
            lines.add(String.join("|", "T", t.type().name(), t.id().toString(),
                    Long.toString(t.amount().paise()), t.date().toString(),
                    t.category().name(), description));
        }
        for (Map.Entry<YearMonth, Money> entry : new TreeMap<>(budgets).entrySet()) {
            lines.add("B|" + entry.getKey() + "|" + entry.getValue().paise());
        }

        Path tempFile = dataFile.resolveSibling(dataFile.getFileName() + ".tmp");
        Files.write(tempFile, lines, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        try {
            Files.move(tempFile, dataFile, StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException ex) {
            Files.move(tempFile, dataFile, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
