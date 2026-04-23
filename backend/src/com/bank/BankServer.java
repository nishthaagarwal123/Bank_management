package com.bank;

import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

public class BankServer {
    private HttpServer server;
    private DataStorage storage;
    private List<Account> accounts;
    private List<Transaction> transactions;

    public BankServer() {
        try {
            storage = new DataStorage();
            accounts = storage.loadAccounts();
            transactions = storage.loadTransactions();
            server = HttpServer.create(new InetSocketAddress(8080), 0);

            setupEndpoints();
            server.setExecutor(null);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void setupEndpoints() {
        server.createContext("/api/accounts", new AccountsHandler());
        server.createContext("/api/accounts/create", new CreateAccountHandler());
        server.createContext("/api/transactions", new TransactionHandler());
        server.createContext("/api/transactions/all", new GetAllTransactionsHandler());
    }

    private class AccountsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                String response = accountsToJson();
                sendResponse(exchange, 200, response);
            } else {
                sendResponse(exchange, 405, "Method not allowed");
            }
        }
    }

    private class CreateAccountHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                String body = new BufferedReader(
                        new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))
                        .lines().collect(Collectors.joining("\n"));

                // Parse JSON manually
                String name = extractJsonValue(body, "name");
                String email = extractJsonValue(body, "email");
                String phone = extractJsonValue(body, "phone");

                int newId = accounts.size() + 1;
                String accountNumber = String.format("ACC%03d", newId);

                Account newAccount = new Account();
                newAccount.setId(newId);
                newAccount.setAccountNumber(accountNumber);
                newAccount.setName(name);
                newAccount.setEmail(email);
                newAccount.setPhone(phone);
                newAccount.setBalance(0.0);
                newAccount.setCreatedAt(getCurrentTimestamp());

                accounts.add(newAccount);
                storage.saveAccounts(accounts);

                sendResponse(exchange, 200, "{\"success\": true, \"message\": \"Account created successfully\"}");
            } else {
                sendResponse(exchange, 405, "Method not allowed");
            }
        }
    }

    private class TransactionHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                String body = new BufferedReader(
                        new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))
                        .lines().collect(Collectors.joining("\n"));

                String type = extractJsonValue(body, "type");
                double amount = Double.parseDouble(extractJsonValue(body, "amount"));
                int accountId = Integer.parseInt(extractJsonValue(body, "accountId"));
                String description = extractJsonValue(body, "description");

                // Find account
                Account account = accounts.stream()
                        .filter(a -> a.getId() == accountId)
                        .findFirst()
                        .orElse(null);

                if (account == null) {
                    sendResponse(exchange, 404, "{\"success\": false, \"message\": \"Account not found\"}");
                    return;
                }

                if ("withdraw".equals(type) && account.getBalance() < amount) {
                    sendResponse(exchange, 400, "{\"success\": false, \"message\": \"Insufficient balance\"}");
                    return;
                }

                // Update balance
                if ("deposit".equals(type)) {
                    account.setBalance(account.getBalance() + amount);
                } else {
                    account.setBalance(account.getBalance() - amount);
                }

                // Create transaction record
                int newTransactionId = transactions.size() + 1;
                String transactionId = String.format("TXN%05d", newTransactionId);

                Transaction transaction = new Transaction();
                transaction.setId(newTransactionId);
                transaction.setTransactionId(transactionId);
                transaction.setType(type);
                transaction.setAmount(amount);
                transaction.setAccountId(accountId);
                transaction.setAccountName(account.getName());
                transaction.setDescription(description);
                transaction.setDate(getCurrentTimestamp());
                transaction.setStatus("completed");

                transactions.add(0, transaction);

                // Save both
                storage.saveAccounts(accounts);
                storage.saveTransactions(transactions);

                sendResponse(exchange, 200, "{\"success\": true, \"message\": \"Transaction completed successfully\"}");
            } else {
                sendResponse(exchange, 405, "Method not allowed");
            }
        }
    }

    private class GetAllTransactionsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                String response = transactionsToJson();
                sendResponse(exchange, 200, response);
            } else {
                sendResponse(exchange, 405, "Method not allowed");
            }
        }
    }

    private String accountsToJson() {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < accounts.size(); i++) {
            Account acc = accounts.get(i);
            json.append("{")
                    .append("\"id\":").append(acc.getId()).append(",")
                    .append("\"accountNumber\":\"").append(escapeJson(acc.getAccountNumber())).append("\",")
                    .append("\"name\":\"").append(escapeJson(acc.getName())).append("\",")
                    .append("\"email\":\"").append(escapeJson(acc.getEmail())).append("\",")
                    .append("\"phone\":\"").append(escapeJson(acc.getPhone())).append("\",")
                    .append("\"balance\":").append(acc.getBalance()).append(",")
                    .append("\"createdAt\":\"").append(acc.getCreatedAt()).append("\"")
                    .append("}");
            if (i < accounts.size() - 1)
                json.append(",");
        }
        json.append("]");
        return json.toString();
    }

    private String transactionsToJson() {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < transactions.size(); i++) {
            Transaction t = transactions.get(i);
            json.append("{")
                    .append("\"id\":").append(t.getId()).append(",")
                    .append("\"transactionId\":\"").append(escapeJson(t.getTransactionId())).append("\",")
                    .append("\"type\":\"").append(escapeJson(t.getType())).append("\",")
                    .append("\"amount\":").append(t.getAmount()).append(",")
                    .append("\"accountId\":").append(t.getAccountId()).append(",")
                    .append("\"accountName\":\"").append(escapeJson(t.getAccountName())).append("\",")
                    .append("\"description\":\"").append(escapeJson(t.getDescription())).append("\",")
                    .append("\"date\":\"").append(t.getDate()).append("\",")
                    .append("\"status\":\"").append(escapeJson(t.getStatus())).append("\"")
                    .append("}");
            if (i < transactions.size() - 1)
                json.append(",");
        }
        json.append("]");
        return json.toString();
    }

    private String extractJsonValue(String json, String key) {
        String searchKey = "\"" + key + "\":";
        int startIndex = json.indexOf(searchKey);
        if (startIndex == -1)
            return "";

        startIndex += searchKey.length();
        char firstChar = json.charAt(startIndex);

        if (firstChar == '"') {
            // String value
            startIndex++;
            int endIndex = json.indexOf("\"", startIndex);
            return json.substring(startIndex, endIndex);
        } else {
            // Number value
            int endIndex = startIndex;
            while (endIndex < json.length()
                    && (Character.isDigit(json.charAt(endIndex)) || json.charAt(endIndex) == '.')) {
                endIndex++;
            }
            return json.substring(startIndex, endIndex);
        }
    }

    private String escapeJson(String str) {
        if (str == null)
            return "";
        return str.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    private String getCurrentTimestamp() {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        sdf.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
        return sdf.format(new java.util.Date());
    }

    private void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");

        if ("OPTIONS".equals(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        exchange.sendResponseHeaders(statusCode, response.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }

    public void start() {
        server.start();
        System.out.println("========================================");
        System.out.println("✓ Bank Server Started Successfully!");
        System.out.println("✓ Server running on http://localhost:8080");
        System.out.println("========================================");
        System.out.println("API Endpoints:");
        System.out.println("  GET  http://localhost:8080/api/accounts");
        System.out.println("  POST http://localhost:8080/api/accounts/create");
        System.out.println("  POST http://localhost:8080/api/transactions");
        System.out.println("  GET  http://localhost:8080/api/transactions/all");
        System.out.println("========================================");
        System.out.println("Press Ctrl+C to stop the server");
    }
}