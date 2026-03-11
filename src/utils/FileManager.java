package utils;

import model.BankAccount;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileManager {
    private static final String DATA_DIR = "data";
    private static final String ACCOUNTS_FILE = DATA_DIR + "/accounts.txt";
    private static final String TRANSACTIONS_FILE = DATA_DIR + "/transactions.txt";
    private static final String ADMIN_LOGS_FILE = DATA_DIR + "/admin_activity.txt";

    public FileManager() {
        createDirectory();
    }

    private void createDirectory() {
        File dataDir = new File(DATA_DIR);
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
    }

    public void saveAccounts(List<BankAccount> accounts) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ACCOUNTS_FILE))) {
            for (BankAccount account : accounts) {
                writer.println(account.getAccountNumber() + "," + 
                               account.getAccountHolderName() + "," + 
                               account.getAccountType() + "," + 
                               account.getPassword() + "," + 
                               account.getBalance() + "," + 
                               account.getStatus());
            }
        } catch (IOException e) {
            System.out.println("Error saving accounts: " + e.getMessage());
        }
    }

    public List<BankAccount> loadAccounts() {
        List<BankAccount> accounts = new ArrayList<>();
        File file = new File(ACCOUNTS_FILE);
        if (!file.exists()) return accounts;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 6) {
                    BankAccount account = new BankAccount(parts[0], parts[1], parts[2], parts[3], Double.parseDouble(parts[4]), parts[5]);
                    accounts.add(account);
                } else if (parts.length == 5) {
                    BankAccount account = new BankAccount(parts[0], parts[1], parts[2], parts[3], Double.parseDouble(parts[4]));
                    accounts.add(account);
                } else if (parts.length == 4) {
                    BankAccount account = new BankAccount(parts[0], parts[1], parts[2], "default123", Double.parseDouble(parts[3]));
                    accounts.add(account);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading accounts: " + e.getMessage());
        }
        return accounts;
    }

    public void logTransaction(String accountNumber, String type, double amount, double balanceAfter) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(TRANSACTIONS_FILE, true))) {
            String timestamp = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());
            String txnId = "TXN-" + System.currentTimeMillis() + "-" + (int)(Math.random() * 1000);
            writer.println(timestamp + "," + accountNumber + "," + type + "," + amount + "," + txnId + "," + balanceAfter);
        } catch (IOException e) {
            System.out.println("Error logging transaction: " + e.getMessage());
        }
    }

    public void logAdminActivity(String adminId, String action, String targetAccount) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ADMIN_LOGS_FILE, true))) {
            String timestamp = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());
            writer.println(timestamp + "," + adminId + "," + action + "," + targetAccount);
        } catch (IOException e) {
            System.out.println("Error logging admin activity: " + e.getMessage());
        }
    }
    
    public String getMiniStatement(String accountNumber) {
        File file = new File(TRANSACTIONS_FILE);
        if (!file.exists()) {
            return "[]";
        }

        StringBuilder json = new StringBuilder("[");
        boolean hasTransactions = false;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            List<String> accountTransactions = new ArrayList<>();
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4 && parts[1].equals(accountNumber)) {
                    String txnId = parts.length >= 6 ? parts[4] : "OLD-TXN";
                    String balanceAfter = parts.length >= 6 ? parts[5] : "0.0";
                    // Create simple JSON object manually
                    String tObj = String.format("{\"txnId\":\"%s\", \"date\":\"%s\", \"type\":\"%s\", \"amount\":%s, \"balanceAfter\":%s}", txnId, parts[0], parts[2], parts[3], balanceAfter);
                    accountTransactions.add(tObj);
                }
            }
            
            int start = Math.max(0, accountTransactions.size() - 5);
            for (int i = start; i < accountTransactions.size(); i++) {
                if(hasTransactions) json.append(",");
                json.append(accountTransactions.get(i));
                hasTransactions = true;
            }
        } catch (IOException e) {
            return "{\"error\":\"Error reading transactions\"}";
        }
        json.append("]");
        return json.toString();
    }
    
    public String getAccountTransactions(String accountNumber) {
        File file = new File(TRANSACTIONS_FILE);
        if (!file.exists()) {
            return "[]";
        }

        StringBuilder json = new StringBuilder("[");
        boolean hasTransactions = false;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4 && parts[1].equals(accountNumber)) {
                    String txnId = parts.length >= 6 ? parts[4] : "OLD-TXN";
                    String balanceAfter = parts.length >= 6 ? parts[5] : "0.0";
                    String tObj = String.format("{\"txnId\":\"%s\", \"date\":\"%s\", \"type\":\"%s\", \"amount\":%s, \"balanceAfter\":%s}", txnId, parts[0], parts[2], parts[3], balanceAfter);
                    
                    if(hasTransactions) json.append(",");
                    json.append(tObj);
                    hasTransactions = true;
                }
            }
        } catch (IOException e) {
            return "{\"error\":\"Error reading transactions\"}";
        }
        json.append("]");
        return json.toString();
    }
    
    public String getAllTransactionHistory() {
        File file = new File(TRANSACTIONS_FILE);
        if (!file.exists()) {
             return "[]";
        }

        StringBuilder json = new StringBuilder("[");
        boolean hasTransactions = false;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4) {
                    if(hasTransactions) json.append(",");
                    String txnId = parts.length >= 6 ? parts[4] : "OLD-TXN";
                    String balanceAfter = parts.length >= 6 ? parts[5] : "0.0";
                    String tObj = String.format("{\"txnId\":\"%s\", \"date\":\"%s\", \"account\":\"%s\", \"type\":\"%s\", \"amount\":%s, \"balanceAfter\":%s}", txnId, parts[0], parts[1], parts[2], parts[3], balanceAfter);
                    json.append(tObj);
                    hasTransactions = true;
                }
            }
        } catch (IOException e) {
             return "{\"error\":\"Error reading transactions\"}";
        }
        json.append("]");
        return json.toString();
    }

    public String getAdminActivityLog() {
        File file = new File(ADMIN_LOGS_FILE);
        if (!file.exists()) {
             return "[]";
        }

        StringBuilder json = new StringBuilder("[");
        boolean hasLogs = false;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4) {
                    if(hasLogs) json.append(",");
                    String logObj = String.format("{\"timestamp\":\"%s\", \"adminId\":\"%s\", \"action\":\"%s\", \"targetAccount\":\"%s\"}", parts[0], parts[1], parts[2], parts[3]);
                    json.append(logObj);
                    hasLogs = true;
                }
            }
        } catch (IOException e) {
             return "{\"error\":\"Error reading admin logs\"}";
        }
        json.append("]");
        return json.toString();
    }
}
