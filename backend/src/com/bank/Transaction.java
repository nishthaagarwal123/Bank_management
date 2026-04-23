package com.bank;

public class Transaction {
    private int id;
    private String transactionId;
    private String type;
    private double amount;
    private int accountId;
    private String accountName;
    private String description;
    private String date;
    private String status;

    public Transaction() {}

    public Transaction(int id, String transactionId, String type, double amount, 
                       int accountId, String accountName, String description, 
                       String date, String status) {
        this.id = id;
        this.transactionId = transactionId;
        this.type = type;
        this.amount = amount;
        this.accountId = accountId;
        this.accountName = accountName;
        this.description = description;
        this.date = date;
        this.status = status;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    
    public int getAccountId() { return accountId; }
    public void setAccountId(int accountId) { this.accountId = accountId; }
    
    public String getAccountName() { return accountName; }
    public void setAccountName(String accountName) { this.accountName = accountName; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}