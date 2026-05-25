import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class InvoiceDB {
    private static String url = "jdbc:mysql://localhost:3306/invoice";
    private static String user = "root";
    private static String password = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public static String getTableName(String name) {
        return name;
    }

    public static void CTINE(Connection connection, String TableName) throws SQLException {
        String query = "CREATE TABLE IF NOT EXISTS " + TableName +
                "(id INT AUTO_INCREMENT PRIMARY KEY, " +
                "invno VARCHAR(20) NOT NULL UNIQUE, " +
                "amount INT NOT NULL, " +
                "paid INT NOT NULL, " +
                "balance INT NOT NULL)";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.executeUpdate();
        }
    }

    public static void AddInvoice(Connection connection, String name, String invno, int amount) throws SQLException {
        String TableName = getTableName(name);
        CTINE(connection, TableName);
        String query = "INSERT INTO " + TableName + " (invno, amount, paid, balance) VALUES (?,?,0,?)";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, invno);
            pst.setInt(2, amount);
            pst.setInt(3, amount);
            pst.executeUpdate();
        }
    }

    public static void displayInvoices(Connection connection, String name) throws SQLException {
        String TableName = getTableName(name);
        String query = "SELECT * FROM " + TableName + " WHERE balance > 0 ORDER BY invno";
        try (PreparedStatement pst = connection.prepareStatement(query);
             ResultSet rs = pst.executeQuery()) {
            System.out.println();
            System.out.println("--- Invoices with Balance ---");
            while (rs.next()) {
                String invno = rs.getString("invno");
                int amount = rs.getInt("amount");
                int paid = rs.getInt("paid");
                int balance = rs.getInt("balance");
                System.out.println("Invoice: " + invno +" | Customer: " + name + " | Amount: " + amount +
                        " | Paid: " + paid + " | Balance: " + balance);
            }
        }
    }

    public static void PayInvoice(Connection connection, String name, int payment) throws SQLException {
        String TableName = getTableName(name);
        String query = "SELECT * FROM " + TableName + " WHERE balance > 0 ORDER BY invno";
        try (PreparedStatement pst = connection.prepareStatement(query);
             ResultSet rs = pst.executeQuery()) {
            int remaining = payment;
            while (rs.next() && remaining > 0) {
                String invno = rs.getString("invno");
                int balance = rs.getInt("balance");
                int pay = Math.min(remaining, balance);
                int newbal = balance - pay;
                remaining -= pay;

                String squery = "UPDATE " + TableName + " SET paid = paid + ?, balance = ? WHERE invno = ?";
                try (PreparedStatement ppt = connection.prepareStatement(squery)) {
                    ppt.setInt(1, pay);
                    ppt.setInt(2, newbal);
                    ppt.setString(3, invno);
                    ppt.executeUpdate();
                }
            }
        }
    }

    public static int getTotalbal(Connection connection, String name) throws SQLException {
        String TableName = getTableName(name);
        String query = "SELECT balance FROM " + TableName;
        int TotalBal = 0;
        try (PreparedStatement pst = connection.prepareStatement(query);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                TotalBal += rs.getInt("balance");
            }
        }
        return TotalBal;
    }
}
