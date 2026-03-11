package service;

import model.BankAccount;
import utils.FileManager;

import java.util.List;

public class BankService {
    private List<BankAccount> accounts;
    private FileManager fileManager;

    public BankService() {
        this.fileManager = new FileManager();
        this.accounts = fileManager.loadAccounts();
    }

    public String createAccount(String accountNumber, String name, String type, String password, double initialDeposit) {
        if (findAccount(accountNumber) != null) {
            return "{\"success\":false, \"message\":\"Account with this number already exists.\"}";
        }
        if(initialDeposit < 0) {
            return "{\"success\":false, \"message\":\"Initial deposit cannot be negative.\"}";
        }

        BankAccount newAccount = new BankAccount(accountNumber, name, type, password, initialDeposit);
        accounts.add(newAccount);
        fileManager.saveAccounts(accounts);
        fileManager.logTransaction(accountNumber, "INITIAL_DEPOSIT", initialDeposit, initialDeposit);
        return "{\"success\":true, \"message\":\"Account created successfully!\"}";
    }

    public String depositMoney(String accountNumber, double amount) {
        BankAccount account = findAccount(accountNumber);
        if (account != null) {
            if (!account.getStatus().equals("ACTIVE")) {
                return "{\"success\":false, \"message\":\"Account is " + account.getStatus() + ". Deposits are restricted.\"}";
            }
            if (amount > 0) {
                account.deposit(amount);
                fileManager.saveAccounts(accounts);
                fileManager.logTransaction(accountNumber, "DEPOSIT", amount, account.getBalance());
                return "{\"success\":true, \"message\":\"Successfully deposited $" + amount + ". New balance: $" + String.format("%.2f", account.getBalance()) + "\"}";
            } else {
                return "{\"success\":false, \"message\":\"Deposit amount must be positive.\"}";
            }
        } else {
            return "{\"success\":false, \"message\":\"Account not found.\"}";
        }
    }

    public String withdrawMoney(String accountNumber, double amount) {
        BankAccount account = findAccount(accountNumber);
        if (account != null) {
            if (!account.getStatus().equals("ACTIVE")) {
                return "{\"success\":false, \"message\":\"Account is " + account.getStatus() + ". Withdrawals are restricted.\"}";
            }
            if (amount > 0) {
                if (account.withdraw(amount)) {
                    fileManager.saveAccounts(accounts);
                    fileManager.logTransaction(accountNumber, "WITHDRAWAL", amount, account.getBalance());
                    return "{\"success\":true, \"message\":\"Successfully withdrew $" + amount + ". New balance: $" + String.format("%.2f", account.getBalance()) + "\"}";
                } else {
                    return "{\"success\":false, \"message\":\"Insufficient funds or invalid amount.\"}";
                }
            } else {
                 return "{\"success\":false, \"message\":\"Withdrawal amount must be positive.\"}";
            }
        } else {
            return "{\"success\":false, \"message\":\"Account not found.\"}";
        }
    }

    public String transferMoney(String fromAccountNum, String toAccountNum, double amount) {
        BankAccount fromAccount = findAccount(fromAccountNum);
        BankAccount toAccount = findAccount(toAccountNum);

        if (fromAccount == null) return "{\"success\":false, \"message\":\"Sender account not found.\"}";
        if (toAccount == null) return "{\"success\":false, \"message\":\"Receiver account not found.\"}";
        if (!fromAccount.getStatus().equals("ACTIVE")) return "{\"success\":false, \"message\":\"Sender account is " + fromAccount.getStatus() + ".\"}";
        if (!toAccount.getStatus().equals("ACTIVE")) return "{\"success\":false, \"message\":\"Receiver account is " + toAccount.getStatus() + ".\"}";

        if (amount > 0 && fromAccount.withdraw(amount)) {
            toAccount.deposit(amount);
            fileManager.saveAccounts(accounts);
            fileManager.logTransaction(fromAccountNum, "TRANSFER_OUT_TO_" + toAccountNum, amount, fromAccount.getBalance());
            fileManager.logTransaction(toAccountNum, "TRANSFER_IN_FROM_" + fromAccountNum, amount, toAccount.getBalance());
            return "{\"success\":true, \"message\":\"Successfully transferred $" + amount + ".\"}";
        } else {
            return "{\"success\":false, \"message\":\"Transfer failed. Check balance and amount.\"}";
        }
    }

    public String getAccountDetails(String accountNumber) {
        BankAccount account = findAccount(accountNumber);
        if (account != null) {
            return String.format("{\"success\":true, \"accountNumber\":\"%s\", \"name\":\"%s\", \"type\":\"%s\", \"balance\":%s, \"status\":\"%s\"}", 
                   account.getAccountNumber(), account.getAccountHolderName(), account.getAccountType(), account.getBalance(), account.getStatus());
        } else {
            return "{\"success\":false, \"message\":\"Account not found.\"}";
        }
    }

    public String updateAccount(String accountNumber, String newName, String newType) {
        BankAccount account = findAccount(accountNumber);
        if (account != null) {
            account.setAccountHolderName(newName);
            account.setAccountType(newType);
            fileManager.saveAccounts(accounts);
            return "{\"success\":true, \"message\":\"Account details updated successfully!\"}";
        } else {
            return "{\"success\":false, \"message\":\"Account not found.\"}";
        }
    }

    public String deleteAccount(String accountNumber, String adminId) {
        BankAccount account = findAccount(accountNumber);
        if (account != null) {
            accounts.remove(account);
            account.setStatus("DELETED"); // Just ensure it logically is tracked if anywhere else accesses it before gc
            fileManager.saveAccounts(accounts);
            fileManager.logAdminActivity(adminId, "Deleted", accountNumber);
            return "{\"success\":true, \"message\":\"Account " + accountNumber + " has been deleted.\"}";
        } else {
            return "{\"success\":false, \"message\":\"Account not found.\"}";
        }
    }
    
    public String freezeAccount(String accountNumber, String adminId) {
        BankAccount account = findAccount(accountNumber);
        if (account != null) {
            if (account.getStatus().equals("FROZEN")) {
                account.setStatus("ACTIVE");
                fileManager.saveAccounts(accounts);
                fileManager.logAdminActivity(adminId, "Unfroze", accountNumber);
                return "{\"success\":true, \"message\":\"Account " + accountNumber + " is now ACTIVE.\"}";
            } else {
                account.setStatus("FROZEN");
                fileManager.saveAccounts(accounts);
                fileManager.logAdminActivity(adminId, "Froze", accountNumber);
                return "{\"success\":true, \"message\":\"Account " + accountNumber + " has been FROZEN.\"}";
            }
        } else {
            return "{\"success\":false, \"message\":\"Account not found.\"}";
        }
    }
    
    public String getAllAccounts() {
        StringBuilder json = new StringBuilder("[");
        boolean hasAcc = false;
        for(BankAccount acc : accounts) {
            if(hasAcc) json.append(",");
            json.append(String.format("{\"accountNumber\":\"%s\", \"name\":\"%s\", \"type\":\"%s\", \"balance\":%s, \"status\":\"%s\"}", 
                   acc.getAccountNumber(), acc.getAccountHolderName(), acc.getAccountType(), acc.getBalance(), acc.getStatus()));
            hasAcc = true;
        }
        json.append("]");
        return json.toString();
    }

    public String getMiniStatement(String accountNumber) {
         if (findAccount(accountNumber) != null) {
            return "{\"success\":true, \"data\":" + fileManager.getMiniStatement(accountNumber) + "}";
        } else {
            return "{\"success\":false, \"message\":\"Account not found.\"}";
        }
    }

    public String getAccountTransactions(String accountNumber) {
         if (findAccount(accountNumber) != null) {
            return "{\"success\":true, \"data\":" + fileManager.getAccountTransactions(accountNumber) + "}";
        } else {
            return "{\"success\":false, \"message\":\"Account not found.\"}";
        }
    }
    
    public String getAllTransactionHistory() {
        return "{\"success\":true, \"data\":" + fileManager.getAllTransactionHistory() + "}";
    }
    
    public String getAdminLogs() {
        return "{\"success\":true, \"data\":" + fileManager.getAdminActivityLog() + "}";
    }
    
    public String calculateInterest(String accountNumber, double ratePercentage, int years) {
        BankAccount account = findAccount(accountNumber);
        if (account != null) {
            if (account.getAccountType().equalsIgnoreCase("Savings")) {
                double interest = (account.getBalance() * ratePercentage * years) / 100;
                return "{\"success\":true, \"message\":\"Estimated Simple Interest for " + years + " years at " + ratePercentage + "% is: $" + String.format("%.2f", interest) + "\"}";
            } else {
                return "{\"success\":false, \"message\":\"Interest calculation is only applicable for Savings accounts.\"}";
            }
        } else {
            return "{\"success\":false, \"message\":\"Account not found.\"}";
        }
    }

    private BankAccount findAccount(String accountNumber) {
        for (BankAccount acc : accounts) {
            if (acc.getAccountNumber().equals(accountNumber)) {
                return acc;
            }
        }
        return null;
    }

    public String authenticateUser(String loginId, String password) {
        BankAccount account = findAccount(loginId);
        
        // If not found by Account Number, try matching by Full Name
        if (account == null) {
            for (BankAccount acc : accounts) {
                if (acc.getAccountHolderName().trim().equalsIgnoreCase(loginId.trim())) {
                    account = acc;
                    break;
                }
            }
        }
        
        if (account != null && account.getPassword().equals(password)) {
            return "{\"success\":true, \"token\":\"user_" + account.getAccountNumber() + "\"}";
        }
        return "{\"success\":false, \"message\":\"Invalid credentials.\"}";
    }
}
