package com.bank;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class DataStorage {
    private static final String DATA_DIR = "data";
    private static final String ACCOUNTS_FILE = DATA_DIR + "/accounts.json";
    private static final String TRANSACTIONS_FILE = DATA_DIR + "/transactions.json";

    public DataStorage() {
        createDataDirectory();
        initializeDataFiles();
    }

    private void createDataDirectory() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void initializeDataFiles() {
        try {
            if (!Files.exists(Paths.get(ACCOUNTS_FILE))) {
                createDefaultAccounts();
            }
            if (!Files.exists(Paths.get(TRANSACTIONS_FILE))) {
                Files.write(Paths.get(TRANSACTIONS_FILE), "[]".getBytes());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void createDefaultAccounts() throws IOException {
        String defaultAccounts = "[\n" +
            "  {\n" +
            "    \"id\": 1,\n" +
            "    \"accountNumber\": \"ACC001\",\n" +
            "    \"name\": \"John Doe\",\n" +
            "    \"email\": \"john@example.com\",\n" +
            "    \"phone\": \"+1234567890\",\n" +
            "    \"balance\": 5000.0,\n" +
            "    \"createdAt\": \"2024-01-01T00:00:00.000Z\"\n" +
            "  },\n" +
            "  {\n" +
            "    \"id\": 2,\n" +
            "    \"accountNumber\": \"ACC002\",\n" +
            "    \"name\": \"Jane Smith\",\n" +
            "    \"email\": \"jane@example.com\",\n" +
            "    \"phone\": \"+1234567891\",\n" +
            "    \"balance\": 3500.0,\n" +
            "    \"createdAt\": \"2024-01-02T00:00:00.000Z\"\n" +
            "  }\n" +
            "]";
        Files.write(Paths.get(ACCOUNTS_FILE), defaultAccounts.getBytes());
    }

    public List<Account> loadAccounts() {
        List<Account> accounts = new ArrayList<>();
        try {
            String content = new String(Files.readAllBytes(Paths.get(ACCOUNTS_FILE)));
            if (content.trim().isEmpty() || content.equals("[]")) {
                return accounts;
            }
            
            // Parse JSON manually
            String[] accountStrings = content.split("\\},\\s*\\{");
            for (String accountStr : accountStrings) {
                accountStr = accountStr.replaceAll("[\\[\\]{}]", "");
                if (accountStr.trim().isEmpty()) continue;
                
                Account account = new Account();
                String[] fields = accountStr.split(",");
                for (String field : fields) {
                    String[] keyValue = field.split(":", 2);
                    if (keyValue.length == 2) {
                        String key = keyValue[0].trim().replaceAll("\"", "");
                        String value = keyValue[1].trim().replaceAll("\"", "");
                        
                        switch (key) {
                            case "id": account.setId(Integer.parseInt(value)); break;
                            case "accountNumber": account.setAccountNumber(value); break;
                            case "name": account.setName(value); break;
                            case "email": account.setEmail(value); break;
                            case "phone": account.setPhone(value); break;
                            case "balance": account.setBalance(Double.parseDouble(value)); break;
                            case "createdAt": account.setCreatedAt(value); break;
                        }
                    }
                }
                accounts.add(account);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return accounts;
    }

    public void saveAccounts(List<Account> accounts) {
        try {
            StringBuilder json = new StringBuilder("[");
            for (int i = 0; i < accounts.size(); i++) {
                Account acc = accounts.get(i);
                json.append("{")
                    .append("\"id\":").append(acc.getId()).append(",")
                    .append("\"accountNumber\":\"").append(acc.getAccountNumber()).append("\",")
                    .append("\"name\":\"").append(acc.getName()).append("\",")
                    .append("\"email\":\"").append(acc.getEmail()).append("\",")
                    .append("\"phone\":\"").append(acc.getPhone()).append("\",")
                    .append("\"balance\":").append(acc.getBalance()).append(",")
                    .append("\"createdAt\":\"").append(acc.getCreatedAt()).append("\"")
                    .append("}");
                if (i < accounts.size() - 1) json.append(",");
            }
            json.append("]");
            Files.write(Paths.get(ACCOUNTS_FILE), json.toString().getBytes());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public List<Transaction> loadTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        try {
            String content = new String(Files.readAllBytes(Paths.get(TRANSACTIONS_FILE)));
            if (content.trim().isEmpty() || content.equals("[]")) {
                return transactions;
            }
            
            String[] transactionStrings = content.split("\\},\\s*\\{");
            for (String transStr : transactionStrings) {
                transStr = transStr.replaceAll("[\\[\\]{}]", "");
                if (transStr.trim().isEmpty()) continue;
                
                Transaction transaction = new Transaction();
                String[] fields = transStr.split(",");
                for (String field : fields) {
                    String[] keyValue = field.split(":", 2);
                    if (keyValue.length == 2) {
                        String key = keyValue[0].trim().replaceAll("\"", "");
                        String value = keyValue[1].trim().replaceAll("\"", "");
                        
                        switch (key) {
                            case "id": transaction.setId(Integer.parseInt(value)); break;
                            case "transactionId": transaction.setTransactionId(value); break;
                            case "type": transaction.setType(value); break;
                            case "amount": transaction.setAmount(Double.parseDouble(value)); break;
                            case "accountId": transaction.setAccountId(Integer.parseInt(value)); break;
                            case "accountName": transaction.setAccountName(value); break;
                            case "description": transaction.setDescription(value); break;
                            case "date": transaction.setDate(value); break;
                            case "status": transaction.setStatus(value); break;
                        }
                    }
                }
                transactions.add(transaction);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return transactions;
    }

    public void saveTransactions(List<Transaction> transactions) {
        try {
            StringBuilder json = new StringBuilder("[");
            for (int i = 0; i < transactions.size(); i++) {
                Transaction t = transactions.get(i);
                json.append("{")
                    .append("\"id\":").append(t.getId()).append(",")
                    .append("\"transactionId\":\"").append(t.getTransactionId()).append("\",")
                    .append("\"type\":\"").append(t.getType()).append("\",")
                    .append("\"amount\":").append(t.getAmount()).append(",")
                    .append("\"accountId\":").append(t.getAccountId()).append(",")
                    .append("\"accountName\":\"").append(t.getAccountName()).append("\",")
                    .append("\"description\":\"").append(t.getDescription()).append("\",")
                    .append("\"date\":\"").append(t.getDate()).append("\",")
                    .append("\"status\":\"").append(t.getStatus()).append("\"")
                    .append("}");
                if (i < transactions.size() - 1) json.append(",");
            }
            json.append("]");
            Files.write(Paths.get(TRANSACTIONS_FILE), json.toString().getBytes());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}