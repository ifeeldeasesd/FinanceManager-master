package finance.model;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class Wallet {
    private double balance;
    private List<Transaction> transactions;
    private Map<String, Category> categories;
    private Map<String, Budget> budgets;

    public Wallet() {
        this.balance = 0.0;
        this.transactions = new ArrayList<>();
        this.categories = new HashMap<>();
        this.budgets = new HashMap<>();
        initializeDefaultCategories();
    }

    private void initializeDefaultCategories() {
        // Доходы
        categories.put("Зарплата", new Category("Зарплата", CategoryType.INCOME));
        categories.put("Бонус", new Category("Бонус", CategoryType.INCOME));
        categories.put("Инвестиции", new Category("Инвестиции", CategoryType.INCOME));

        // Расходы
        categories.put("Еда", new Category("Еда", CategoryType.EXPENSE));
        categories.put("Развлечения", new Category("Развлечения", CategoryType.EXPENSE));
        categories.put("Коммунальные услуги", new Category("Коммунальные услуги", CategoryType.EXPENSE));
        categories.put("Транспорт", new Category("Транспорт", CategoryType.EXPENSE));
        categories.put("Такси", new Category("Такси", CategoryType.EXPENSE));
    }

    public double getBalance() { return balance; }
    public List<Transaction> getTransactions() { return transactions; }
    public Map<String, Category> getCategories() { return categories; }
    public Map<String, Budget> getBudgets() { return budgets; }

    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
        if (transaction.getType() == TransactionType.INCOME) {
            balance += transaction.getAmount();
        } else {
            balance -= transaction.getAmount();
        }
    }

    public void setBudget(String categoryName, double amount) {
        budgets.put(categoryName, new Budget(categoryName, amount));
    }

    public void addCategory(String name, CategoryType type) {
        categories.put(name, new Category(name, type));
    }
}