/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.mycompany.stablecoinpay;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class StableCoinPay {
    private static final String FILE_NAME = "transactions.txt";
    private static final String BALANCE_FILE = "recipient_balances.txt";
    private static final double ZAR_TO_USDC_RATE = 0.056; // Fixed exchange rate for MVP

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            // Ask user if they want to record, view, or send USDC
            System.out.println("\n📌 Choose an option:");
            System.out.println("1️⃣ Record a new transaction");
            System.out.println("2️⃣ View transaction history");
            System.out.println("3️⃣ Send USDC to another account");
            System.out.println("4️⃣ View recipient balances");
            System.out.println("5️⃣ Exit");
            System.out.print("Enter choice (1-5): ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            if (choice == 1) {
                recordTransaction(scanner);
            } else if (choice == 2) {
                viewTransactionHistory();
            } else if (choice == 3) {
                sendUsdc(scanner);
            } else if (choice == 4) {
                viewRecipientBalances();
            } else if (choice == 5) {
                System.out.println("\n👋 Exiting... Thank you for using StableCoinPay!");
                break;
            } else {
                System.out.println("❌ Invalid choice. Please try again.");
            }
        }

        scanner.close();
    }

    // ✅ Method to record a new transaction
    private static void recordTransaction(Scanner scanner) {
        // Get account number
        System.out.print("Enter your bank account number: ");
        String accountNumber = scanner.nextLine();

        // Validate account number
        while (accountNumber.trim().isEmpty() || accountNumber.length() < 8) {
            System.out.println("❌ Invalid account number. Please enter at least 8 digits:");
            accountNumber = scanner.nextLine();
        }

        // Get transaction amount in ZAR
        System.out.print("Enter transaction amount in ZAR: ");
        double amountZar;
        while (true) {
            try {
                amountZar = Double.parseDouble(scanner.nextLine());
                if (amountZar > 0) break;
                System.out.println("❌ Amount must be greater than zero. Try again:");
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid input. Please enter a numeric value:");
            }
        }

        // ✅ Convert ZAR to USDC using fixed exchange rate
        double amountUsdc = convertZarToUsdc(amountZar);

        // Get current timestamp
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String timestamp = now.format(formatter);

        // Format transaction record with ZAR and converted USDC
        String record = timestamp + " | " + accountNumber + " | ZAR " + amountZar + " | USDC " + amountUsdc;

        // Save transaction to file
        writeToFile(record);

        // Print transaction details
        System.out.println("\n✅ Transaction Recorded:");
        System.out.println("📅 Timestamp: " + timestamp);
        System.out.println("🏦 Bank Account: " + accountNumber);
        System.out.println("💰 Transaction Amount: ZAR " + amountZar);
        System.out.println("🔄 Converted to: USDC " + amountUsdc + " (Rate: " + ZAR_TO_USDC_RATE + ")");
    }

    // ✅ Method to send total USDC balance to another account
    private static void sendUsdc(Scanner scanner) {
        double totalUsdc = getTotalUsdcAmount();

        // Check if there is any USDC to send
        if (totalUsdc <= 0) {
            System.out.println("\n⚠️ No USDC available to send.");
            return;
        }

        // Get recipient account number
        System.out.print("\n📨 Enter recipient's bank account number: ");
        String recipientAccount = scanner.nextLine();

        // Validate recipient account number
        while (recipientAccount.trim().isEmpty() || recipientAccount.length() < 8) {
            System.out.println("❌ Invalid account number. Please enter at least 8 digits:");
            recipientAccount = scanner.nextLine();
        }

        // ✅ Process transfer
        System.out.println("\n🚀 Sending USDC...");
        System.out.println("💸 Transferring USDC " + totalUsdc + " to account " + recipientAccount + "... ✅");

        // Update recipient balance
        updateRecipientBalance(recipientAccount, totalUsdc);

        // ✅ Clear the transactions file (since USDC has been sent)
        clearTransactions();
    }

    // ✅ Method to update recipient balance
    private static void updateRecipientBalance(String accountNumber, double amount) {
        Map<String, Double> balances = readRecipientBalances();
        
        // Update or add new balance
        double currentBalance = balances.getOrDefault(accountNumber, 0.0);
        balances.put(accountNumber, currentBalance + amount);
        
        // Write updated balances back to file
        try (PrintWriter writer = new PrintWriter(new FileWriter(BALANCE_FILE))) {
            for (Map.Entry<String, Double> entry : balances.entrySet()) {
                writer.println(entry.getKey() + "|" + String.format("%.2f", entry.getValue()));
            }
            System.out.println("💰 Recipient balance updated successfully!");
            System.out.println("💳 New balance for account " + accountNumber + ": USDC " + String.format("%.2f", balances.get(accountNumber)));
        } catch (IOException e) {
            System.out.println("❌ Error updating recipient balance: " + e.getMessage());
        }
    }

    // ✅ Method to read recipient balances
    private static Map<String, Double> readRecipientBalances() {
        Map<String, Double> balances = new HashMap<>();
        File file = new File(BALANCE_FILE);
        
        if (!file.exists()) {
            return balances;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 2) {
                    try {
                        String account = parts[0];
                        double balance = Double.parseDouble(parts[1]);
                        balances.put(account, balance);
                    } catch (NumberFormatException e) {
                        System.out.println("⚠️ Skipping invalid balance entry: " + line);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("❌ Error reading recipient balances: " + e.getMessage());
        }
        return balances;
    }

    // Add new method to view recipient balances
    private static void viewRecipientBalances() {
        Map<String, Double> balances = readRecipientBalances();
        
        System.out.println("\n💰 Recipient Balances:");
        if (balances.isEmpty()) {
            System.out.println("⚠️ No recipient balances found.");
        } else {
            for (Map.Entry<String, Double> entry : balances.entrySet()) {
                System.out.println("Account: " + entry.getKey() + " | Balance: USDC " + String.format("%.2f", entry.getValue()));
            }
        }
    }

    // ✅ Method to clear transaction history after sending USDC
    private static void clearTransactions() {
        try (FileWriter fileWriter = new FileWriter(FILE_NAME, false)) {
            fileWriter.write(""); // Overwrite the file with an empty string
        } catch (IOException e) {
            System.out.println("❌ Error clearing transaction file: " + e.getMessage());
        }
    }

    // ✅ Method to view transaction history
    private static void viewTransactionHistory() {
        List<String> transactions = readAllTransactions();

        System.out.println("\n📜 Transaction History:");
        if (transactions.isEmpty()) {
            System.out.println("⚠️ No transactions found.");
        } else {
            for (String transaction : transactions) {
                System.out.println(transaction);
            }
        }

        // ✅ Display total ZAR and converted USDC amount
        double totalZar = getTotalZarAmount();
        double totalUsdc = getTotalUsdcAmount();

        System.out.println("\n💰 Total ZAR Sent: ZAR " + totalZar);
        System.out.println("💲 Total USDC Received: USDC " + totalUsdc);
    }

    // ✅ Method to write transaction to a file
    private static void writeToFile(String record) {
        try (FileWriter fileWriter = new FileWriter(FILE_NAME, true);
             PrintWriter printWriter = new PrintWriter(fileWriter)) {
            printWriter.println(record);
        } catch (IOException e) {
            System.out.println("❌ Error writing to file: " + e.getMessage());
        }
    }

    // ✅ Method to read all transactions from the file
    private static List<String> readAllTransactions() {
        List<String> transactions = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                transactions.add(line);
            }
        } catch (IOException e) {
            System.out.println("❌ Error reading file: " + e.getMessage());
        }
        return transactions;
    }

    // ✅ Method to extract and sum ZAR amounts
    private static double getTotalZarAmount() {
        double total = 0;
        List<String> transactions = readAllTransactions();
        
        for (String transaction : transactions) {
            String[] parts = transaction.split("\\|");

            if (parts.length >= 3) {
                String amountStr = parts[2].replaceAll("[^0-9.]", "").trim();
                
                try {
                    double amount = Double.parseDouble(amountStr);
                    total += amount;
                } catch (NumberFormatException e) {
                    System.out.println("⚠️ Skipping invalid ZAR amount: " + amountStr);
                }
            }
        }
        return total;
    }

    // ✅ Method to extract and sum USDC amounts from file
    private static double getTotalUsdcAmount() {
        double total = 0;
        List<String> transactions = readAllTransactions();
        
        for (String transaction : transactions) {
            String[] parts = transaction.split("\\|");

            if (parts.length >= 4) {
                String amountStr = parts[3].replaceAll("[^0-9.]", "").trim();
                
                try {
                    double amount = Double.parseDouble(amountStr);
                    total += amount;
                } catch (NumberFormatException e) {
                    System.out.println("⚠️ Skipping invalid USDC amount: " + amountStr);
                }
            }
        }
        return total;
    }

    // ✅ Method to convert total ZAR to USDC
    private static double convertZarToUsdc(double amountZar) {
        return amountZar * ZAR_TO_USDC_RATE;
    }
} 