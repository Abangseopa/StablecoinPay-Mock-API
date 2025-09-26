/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.stablecoinpay;
import java.io.IOException; 
import java.io.FileInputStream; 
import java.io.InputStreamReader; 
import java.io.InputStreamReader; 
import java.io.*; 
import java.util.UUID; 
import java.util.Scanner;
/**
 *
 * @author abangseopa
 */
public class BankTransactionPRO {



public class BankTransactionProcessor {
    private static final String FILE_NAME = "transactions.txt";

    // Method to prompt user for ZAR transaction and save to file
    public void recordZarTransaction() {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter sender's FNB account number: ");
        String senderAccount = scanner.nextLine();

        System.out.print("Enter amount in ZAR: ");
        double amountZar = scanner.nextDouble();
        scanner.nextLine(); // Consume newline character

        String transactionId = UUID.randomUUID().toString(); // Generate unique transaction ID
        String record = transactionId + " | ZAR Deposit | " + senderAccount + " | ZAR " + amountZar;

        writeToFile(record);
        System.out.println("✅ Transaction Recorded: " + transactionId);
    }

    // Write transaction to a file (Appending mode)
    private void writeToFile(String record) {
        try (FileWriter fw = new FileWriter(FILE_NAME, true);
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter out = new PrintWriter(bw)) {

            out.println(record);
            out.flush();
        } catch (IOException e) {
            System.out.println("❌ Error writing to file: " + e.getMessage());
        }
    }
}

    
}
