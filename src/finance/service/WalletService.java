package finance.service;

import finance.model.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

public class WalletService {
    private User currentUser;

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public void addIncome(double amount, String category, String description) {
        if (currentUser == null) throw new IllegalStateException("User not authenticated");

        Transaction transaction = new Transaction(amount, category, description, TransactionType.INCOME);
        currentUser.getWallet().addTransaction(transaction);
    }

    public void addExpense(double amount, String category, String description) {
        if (currentUser == null) throw new IllegalStateException("User not authenticated");

        Transaction transaction = new Transaction(amount, category, description, TransactionType.EXPENSE);
        currentUser.getWallet().addTransaction(transaction);
    }

    public void setBudget(String category, double amount) {
        if (currentUser == null) throw new IllegalStateException("User not authenticated");

        currentUser.getWallet().setBudget(category, amount);
    }

    public void addCategory(String name, CategoryType type) {
        if (currentUser == null) throw new IllegalStateException("User not authenticated");

        currentUser.getWallet().addCategory(name, type);
    }

    public double getTotalIncome() {
        return currentUser.getWallet().getTransactions().stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double getTotalExpense() {
        return currentUser.getWallet().getTransactions().stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public Map<String, Double> getIncomeByCategory() {
        Map<String, Double> result = new HashMap<>();
        for (Transaction t : currentUser.getWallet().getTransactions()) {
            if (t.getType() == TransactionType.INCOME) {
                result.merge(t.getCategory(), t.getAmount(), Double::sum);
            }
        }
        return result;
    }

    public Map<String, Double> getExpenseByCategory() {
        Map<String, Double> result = new HashMap<>();
        for (Transaction t : currentUser.getWallet().getTransactions()) {
            if (t.getType() == TransactionType.EXPENSE) {
                result.merge(t.getCategory(), t.getAmount(), Double::sum);
            }
        }
        return result;
    }

    public List<String> checkBudgetAlerts() {
        List<String> alerts = new ArrayList<>();
        Map<String, Double> expensesByCategory = getExpenseByCategory();
        Map<String, Budget> budgets = currentUser.getWallet().getBudgets();

        for (Map.Entry<String, Budget> entry : budgets.entrySet()) {
            String category = entry.getKey();
            Budget budget = entry.getValue();
            double spent = expensesByCategory.getOrDefault(category, 0.0);
            double remaining = budget.getAmount() - spent;

            if (remaining < 0) {
                alerts.add(String.format("ПРЕВЫШЕНИЕ БЮДЖЕТА! Категория '%s': превышено на %.2f",
                        category, Math.abs(remaining)));
            } else if (remaining < budget.getAmount() * 0.2) {
                alerts.add(String.format("ВНИМАНИЕ! Категория '%s': осталось %.2f (менее 20%)",
                        category, remaining));
            }
        }

        if (getTotalExpense() > getTotalIncome()) {
            alerts.add("ВНИМАНИЕ! Расходы превышают доходы!");
        }

        return alerts;
    }

    public double calculateSpentByCategories(List<String> categories) {
        return currentUser.getWallet().getTransactions().stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE && categories.contains(t.getCategory()))
                .mapToDouble(Transaction::getAmount)
                .sum();
    }
}