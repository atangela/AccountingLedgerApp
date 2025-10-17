package org.example;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class FileManager {
    private static String transactionFile = "src/main/resources/transactions.csv";
        // transactions are saved to .csv file
    public static void saveTransaction(Transaction transaction) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(transactionFile, true))) {
                writer.write(transaction.getCSVLine());
                writer.newLine();
            } catch (IOException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
        // transactions are listed
        public static List<Transaction> readTransaction() {
        List<Transaction> transactions = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(transactionFile))) {
            String line;

            reader.readLine();

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");

                if (parts.length == 5) {
                    LocalDate date = LocalDate.parse(parts[0]);
                    LocalTime time = LocalTime.parse(parts[1]);
                    String description = parts[2];
                    String vendor = parts[3];
                    double amount = Double.parseDouble(parts[4]);

                    Transaction transaction = new Transaction(date, time, description, vendor, amount);
                    transactions.add(transaction);
                }
            }
        } catch (FileNotFoundException ex) {
            System.out.println("Error: File not found.");
        } catch (IOException ex) {
            System.out.println("Error: " + ex.getMessage());
        }

        return transactions;
    }
}
