package finance.model;

import java.time.LocalDateTime;

public class Transaction {
    private String id;
    private double amount;
    private String category;
    private String description;
    private LocalDateTime date;
    private TransactionType type;

    public Transaction(double amount, String category, String description, TransactionType type) {
        this.id = java.util.UUID.randomUUID().toString();
        this.amount = amount;
        this.category = category;
        this.description = description;
        this.date = LocalDateTime.now();
        this.type = type;
    }

    public String getId() { return id; }
    public double getAmount() { return amount; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public LocalDateTime getDate() { return date; }
    public TransactionType getType() { return type; }
}