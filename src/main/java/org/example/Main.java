package org.example;

import java.time.format.DateTimeFormatter;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Scanner;

public class Main {
    static Scanner scanner = new Scanner(System.in); // take in user input
    static DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

    public static void main(String[] args) {
        boolean running = true;
        while (running) { // keeps program running until exit
            System.out.println("Account Ledger App!");
            System.out.println("\nPlease enter a letter: ");
            System.out.println("D) Add Deposit");
            System.out.println("P) Make Payment (Debit)");
            System.out.println("L) Ledger");
            System.out.println("X) Exit App");
            String userChoice = scanner.nextLine().toUpperCase(); //in case of lowercase

            switch (userChoice) {
                case "D":
                    addTransaction(true);
                    break;
                case "P":
                    addTransaction(false); // user chooses debit
                    break;
                case "L":
                    showLedger();
                    break;
                case "X":
                    running = false;
                    System.out.println("Thank you. Have a great day.");
                    break;
                default:
                    System.out.println("Please enter an option."); // choosing outside of D, P, L, X
            }
        }

    }

    private static void addTransaction(boolean isDeposit) { // user deposits
        System.out.println("Please enter description: ");
        String description = scanner.nextLine();

        System.out.println("Please enter vendor: ");
        String vendor = scanner.nextLine();

        System.out.println("Please enter amount: ");
        double amount = Double.parseDouble(scanner.nextLine());

        if (!isDeposit) { // user debits
            amount = -Math.abs(amount); // creates a negative amount
        }

        Transaction transaction = new Transaction( // takes in user transaction
                LocalDate.now(),
                LocalTime.now(),
                description,
                vendor,
                amount
        );

        FileManager.saveTransaction(transaction);

        System.out.println("Your transaction was saved.");
    }

    private static void showLedger() {
        boolean inLedger = true;
        while (inLedger) {
            System.out.println("Ledger Menu");
            System.out.println("\nPlease enter a letter: ");
            System.out.println("A) All");
            System.out.println("D) Deposits");
            System.out.println("P) Payments");
            System.out.println("R) Reports");
            System.out.println("H) Home Screen");
            String userChoice = scanner.nextLine().toUpperCase();

            switch (userChoice) {
                case "A":
                    showAllTransactions();
                    break;
                case "D":
                    showSpecificTransactions(true);
                    break;
                case "P":
                    showSpecificTransactions(false);
                    break;
                case "R":
                    showReportsMenu();
                    break;
                case "H":
                    inLedger = false;
                    break;
                default:
                    System.out.println("Please enter an option.");
            }
        }

    }

    private static void showAllTransactions() {
        List<Transaction> transactions = FileManager.readTransaction();

        if (transactions.isEmpty()){
            System.out.println("No transactions found.");
            return;
        }

        System.out.println("All Transaction Entries");
        for (int i = transactions.size() - 1; i >= 0; i--) {
            Transaction transaction = transactions.get(i);
            printTransaction(transaction);
        }

    }

    private static void showSpecificTransactions(boolean isDeposit) {
        List<Transaction> transactions = FileManager.readTransaction();

        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        String type;
        if (isDeposit) {
            type = "Deposits";
            System.out.println(type);
        } else {
            type = "Payments";
            System.out.println(type);
        }

        for (int i = transactions.size() - 1; i >= 0; i--) {
            Transaction transaction = transactions.get(i);
            if (isDeposit && transaction.getAmount() > 0) {
                printTransaction(transaction);
            } else if (!isDeposit && transaction.getAmount() < 0) {
                printTransaction(transaction);
            }


        }
    }

    private static void printTransaction(Transaction transaction) {
        System.out.println(String.format("%s | %s | %s | %s | %.2f",
                transaction.getDate(),
                transaction.getTime().format(timeFormatter),
                transaction.getDescription(),
                transaction.getVendor(),
                transaction.getAmount()));
    }

    private static void showReportsMenu() {
        boolean inReports = true;
        while (inReports) {
            System.out.println("Reports Menu");
            System.out.println("\nPlease enter a number: ");
            System.out.println("1) Month To Date");
            System.out.println("2) Previous Month");
            System.out.println("3) Year To Date");
            System.out.println("4) Previous Year");
            System.out.println("5) Search by Vendor");
            System.out.println("0) Back");
            String userChoice = scanner.nextLine();

            switch (userChoice) {
                case "1":
                    sortByMonth(LocalDate.now().getYear(), LocalDate.now().getMonthValue());
                    break;
                case "2":
                    LocalDate now = LocalDate.now();
                    LocalDate previousMonth = now.minusMonths(1);
                    sortByMonth(previousMonth.getYear(), previousMonth.getMonthValue());
                    break;
                case "3":
                    sortByYear(LocalDate.now().getYear());
                    break;
                case "4":
                    sortByYear(LocalDate.now().getYear() - 1);
                    break;
                case "5":
                    searchByVendor();
                    break;
                case "0":
                    inReports = false;
                    break;
                default:
                    System.out.println("Please enter an option.");
            }
        }
    }

    private static void sortByMonth(int year, int month) {
        List<Transaction> transactions = FileManager.readTransaction();
        System.out.printf("\nTransactions for %d-%02d\n", year, month);

        for (Transaction transaction : transactions) {
            if (transaction.getDate().getYear() == year && transaction.getDate().getMonthValue() == month) {
                printTransaction(transaction);
            }
        }
    }

    private static void sortByYear(int year) {
        List<Transaction> transactions = FileManager.readTransaction();
        System.out.printf("\nTransactions for %d\n", year);

        for (Transaction transaction : transactions) {
            if (transaction.getDate().getYear() == year) {
                printTransaction(transaction);
            }
        }
    }

    private static void searchByVendor() {
        System.out.println("Please enter vendor name: ");
        String userVendor = scanner.nextLine().toLowerCase();

        List<Transaction> transactions = FileManager.readTransaction();
        System.out.println("\nVendor results: " + userVendor);

        for (Transaction transaction : transactions) {
            if (transaction.getVendor().toLowerCase().contains(userVendor)) {
                printTransaction(transaction);
            }
        }
    }
}
