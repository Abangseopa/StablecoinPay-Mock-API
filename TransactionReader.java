/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.stablecoinpay;

/**
 *
 * @author abangseopa
 */
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionReader {
    private static final String FILE_NAME = "transactions.txt";

    // Method to read and return all transactions
    public List<String> readAllTransactions() {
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

    // Method to extract only the transaction amounts
    public List<Double> getTransactionAmounts() {
        List<Double> amounts = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|"); // Splitting based on "|"
                if (parts.length >= 3) {
                    String amountStr = parts[2].trim().replace("ZAR", "").trim();
                    try {
                        amounts.add(Double.parseDouble(amountStr));
                    } catch (NumberFormatException e) {
                        System.out.println("⚠️ Skipping invalid amount: " + amountStr);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("❌ Error reading file: " + e.getMessage());
        }
        return amounts;
    }

    // Method to return the total sum of all ZAR transactions
    public double getTotalZarAmount() {
        double total = 0;
        List<Double> amounts = getTransactionAmounts();
        for (double amount : amounts) {
            total += amount;
        }
        return total;
    }
}