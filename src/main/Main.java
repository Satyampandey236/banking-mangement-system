package main;

import auth.LoginSystem;
import service.BankService;

import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        LoginSystem loginSystem = new LoginSystem();
        
        System.out.println("=========================================");
        System.out.println("    Welcome to Banking Management System");
        System.out.println("=========================================");
        
        // Admin Authentication
        int attempts = 3;
        boolean isAuthenticated = false;
        while (attempts > 0) {
            if (loginSystem.authenticate(scanner)) {
                isAuthenticated = true;
                break;
            }
            attempts--;
            if (attempts > 0) {
                System.out.println("You have " + attempts + " attempts remaining.");
            }
        }
        
        if (!isAuthenticated) {
            System.out.println("Maximum login attempts reached. Exiting system.");
            scanner.close();
            return;
        }
        
        BankService bankService = new BankService();
        boolean running = true;
        
        while (running) {
            System.out.println("\n===== Main Menu =====");
            System.out.println("1. Create New Account");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Transfer Money");
            System.out.println("5. View Account Details");
            System.out.println("6. Mini Statement");
            System.out.println("7. Interest Calculation");
            System.out.println("8. View All Transaction History");
            System.out.println("9. Exit");
            System.out.print("Enter your choice: ");
            
            int choice = -1;
            try {
                choice = scanner.nextInt();
                scanner.nextLine(); // Consume newline
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.nextLine(); // Clear the invalid input
                continue;
            }

            switch (choice) {
                case 1:
                    System.out.print("Enter Account Number: ");
                    String accNum = scanner.nextLine();
                    System.out.print("Enter Account Holder Name: ");
                    String name = scanner.nextLine();
                    System.out.print("Enter Account Type (e.g., Savings/Current): ");
                    String type = scanner.nextLine();
                    double initialDeposit = -1;
                    while (initialDeposit < 0) {
                        System.out.print("Enter Initial Deposit Amount: $");
                        initialDeposit = getValidDouble(scanner);
                        if(initialDeposit < 0) {
                           System.out.println("Initial deposit cannot be negative.");
                        }
                    }
                    System.out.println(bankService.createAccount(accNum, name, type, "default123", initialDeposit));
                    break;
                case 2:
                    System.out.print("Enter Account Number: ");
                    String depAcc = scanner.nextLine();
                    System.out.print("Enter Amount to Deposit: $");
                    double depAmount = getValidDouble(scanner);
                    System.out.println(bankService.depositMoney(depAcc, depAmount));
                    break;
                case 3:
                    System.out.print("Enter Account Number: ");
                    String withAcc = scanner.nextLine();
                    System.out.print("Enter Amount to Withdraw: $");
                    double withAmount = getValidDouble(scanner);
                    System.out.println(bankService.withdrawMoney(withAcc, withAmount));
                    break;
                case 4:
                    System.out.print("Enter Sender Account Number: ");
                    String fromAcc = scanner.nextLine();
                    System.out.print("Enter Receiver Account Number: ");
                    String toAcc = scanner.nextLine();
                    System.out.print("Enter Amount to Transfer: $");
                    double transAmount = getValidDouble(scanner);
                    System.out.println(bankService.transferMoney(fromAcc, toAcc, transAmount));
                    break;
                case 5:
                    System.out.print("Enter Account Number: ");
                    String detailAcc = scanner.nextLine();
                    System.out.println(bankService.getAccountDetails(detailAcc));
                    break;
                case 6:
                    System.out.print("Enter Account Number: ");
                    String miniAcc = scanner.nextLine();
                    System.out.println(bankService.getMiniStatement(miniAcc));
                    break;
                case 7:
                    System.out.print("Enter Account Number (must be Savings): ");
                    String intAcc = scanner.nextLine();
                    System.out.print("Enter Interest Rate Percentage (e.g., 5.0): ");
                    double rate = getValidDouble(scanner);
                    System.out.print("Enter Time Period in Years: ");
                    int years = -1;
                    try {
                        years = scanner.nextInt();
                        scanner.nextLine();
                    } catch (InputMismatchException e) {
                        System.out.println("Invalid input for years.");
                        scanner.nextLine();
                    }
                    if (rate > 0 && years > 0) {
                        System.out.println(bankService.calculateInterest(intAcc, rate, years));
                    }
                    break;
                case 8:
                    System.out.println(bankService.getAllTransactionHistory());
                    break;
                case 9:
                    running = false;
                    System.out.println("Thank you for using the Banking Management System. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number between 1 and 9.");
            }
        }
        scanner.close();
    }
    
    private static double getValidDouble(Scanner scanner) {
        try {
            double value = scanner.nextDouble();
            scanner.nextLine(); // Consume newline
            return value;
        } catch (InputMismatchException e) {
            System.out.println("Invalid input. Please enter a valid number.");
            scanner.nextLine(); // Clear the invalid input
            return -1;
        }
    }
}
