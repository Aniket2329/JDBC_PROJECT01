package BankingSystem;

import java.sql.*;
import java.util.Scanner;

public class Accounts {
    private Connection connection;

    private Scanner scanner;

    public Accounts(Connection connection, Scanner scanner) {

        this.connection = connection;
        this.scanner = scanner;
    }

    public static void main(String[] args) {


    }

    public boolean acExists(String email) {

        String query = "SELECT ac_number FROM accounts WHERE email = ?";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, email);
            ResultSet set = preparedStatement.executeQuery();

            if (set.next()) {
                return true;
            } else return false;
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return false;
    }


    private long generateAccountNumber() {
        String query = "SELECT ac_number FROM accounts ORDER BY ac_number DESC LIMIT 1";
        try {
            Statement statement = connection.createStatement();
            ResultSet set = statement.executeQuery(query);

            if (set.next()) {
                long last_acNumber = set.getLong("ac_number");
                return last_acNumber + 1;
            } else {
                return 1000100;
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return 10000100;
    }

    public long getAcNumber(String email) {

        String query = "SELECT ac_number FROM accounts WHERE email = ?";

        try {
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, email);
            ResultSet set = preparedStatement.executeQuery();

            if (set.next()) {

                return set.getLong("ac_number");
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        throw new RuntimeException("Account Number Doesn't Exists!");
    }

    public long openAccount(String email) {

        if (!acExists(email)) {

            System.out.println("Enter Full Name : ");
            String full_name = scanner.nextLine();

            System.out.println("Enter Initial Amount : ");
            long balance = scanner.nextLong();
            scanner.nextLine();

            System.out.println("Enter Security Pin : ");
            int security_pin = scanner.nextInt();
            scanner.nextLine();

            String query = "INSERT INTO accounts(ac_number, full_name, email, balance, security_pin) VALUES (?,?,?,?,?)";
            try {
                long ac_number = generateAccountNumber();
                PreparedStatement preparedStatement = connection.prepareStatement(query);
                preparedStatement.setLong(1, ac_number);
                preparedStatement.setString(2, full_name);
                preparedStatement.setString(3, email);
                preparedStatement.setLong(4, balance);
                preparedStatement.setInt(5, security_pin);

                int affectedRows = preparedStatement.executeUpdate();

                if (affectedRows > 0) {
                    return ac_number;
                } else {
                    throw new RuntimeException("Account Creation Failed!");
                }

            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }

        }
        throw new RuntimeException("Account Already Exists!");
    }
}
