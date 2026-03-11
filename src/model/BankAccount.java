package model;

import java.io.Serializable;

public class BankAccount implements Serializable {
    private static final long serialVersionUID = 1L;
    private String accountNumber;
    private String accountHolderName;
    private String accountType; // e.g., Savings, Current
    private String password;
    private double balance;
    private String status; // ACTIVE, FROZEN, DELETED
    
    public BankAccount(String accountNumber, String accountHolderName, String accountType, String password, double initialDeposit) {
        this.accountNumber = accountNumber;
        this.accountHolderName = accountHolderName;
        this.accountType = accountType;
        this.password = password;
        this.balance = initialDeposit;
        this.status = "ACTIVE"; // default status
    }
    
    public BankAccount(String accountNumber, String accountHolderName, String accountType, String password, double initialDeposit, String status) {
        this.accountNumber = accountNumber;
        this.accountHolderName = accountHolderName;
        this.accountType = accountType;
        this.password = password;
        this.balance = initialDeposit;
        this.status = status;
    }

    // Getters and Setters
    public String getAccountNumber() { return accountNumber; }
    public String getAccountHolderName() { return accountHolderName; }
    public void setAccountHolderName(String name) { this.accountHolderName = name; }
    public String getAccountType() { return accountType; }
    public void setAccountType(String type) { this.accountType = type; }
    public String getPassword() { return password; }
    public double getBalance() { return balance; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public void deposit(double amount) {
        if (amount > 0) {
            this.balance += amount;
        }
    }

    public boolean withdraw(double amount) {
        if (amount > 0 && this.balance >= amount) {
            this.balance -= amount;
            return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return "Account Number: " + accountNumber + 
               "\nName: " + accountHolderName + 
               "\nType: " + accountType + 
               "\nStatus: " + status + 
               "\nBalance: $" + String.format("%.2f", balance);
    }
}
