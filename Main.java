import java.util.Scanner;
import java.sql.*;

public class Main {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        try (Connection connection = InvoiceDB.getConnection()) {
            while (true) {
                System.out.println("\n--- Invoice Menu ---");
                System.out.println("1. Add Invoice");
                System.out.println("2. Pay Invoice");
                System.out.println("3. Exit");
                System.out.print("Choose an option: ");
                int choice = input.nextInt();
                input.nextLine(); 
                switch (choice) {
                    case 1 -> {
                        System.out.print("Enter Invoice Number: ");
                        String invno = input.nextLine();
                        System.out.print("Enter Customer Name: ");
                        String name = input.nextLine();
                        System.out.print("Enter Invoice Amount: ");
                        int amount = input.nextInt();
                        input.nextLine(); 
                        InvoiceDB.AddInvoice(connection, name, invno, amount);
                        System.out.println("Invoice added successfully.");
                    }
                    case 2 -> {
                        System.out.print("Enter Customer Name: ");
                        String name = input.nextLine();
                        InvoiceDB.displayInvoices(connection, name);
                        System.out.print("Enter total payment amount: ");
                        int payment = input.nextInt();
                        input.nextLine(); 
                        InvoiceDB.PayInvoice(connection, name, payment);
                        System.out.println("Payment distributed successfully.");
                        System.out.println("Updated Total Balance for " + name + ": " + InvoiceDB.getTotalbal(connection, name));
                    }
                    case 3 -> {
                        System.out.println("Exiting program...");
                        return;
                    }
                    default -> System.out.println("Invalid choice. Try again.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
