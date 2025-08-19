package BankingSystem;

import java.sql.*;
import java.util.Scanner;

public class AccountManager {

    private Connection connection;
    private Scanner scanner;

    public AccountManager(Connection connection, Scanner scanner) throws SQLException{

        this.connection = connection;
        this.scanner = scanner;
    }

    public void debit_money(long ac_number) throws SQLException {
        scanner.nextLine();
        System.out.println("Enter Amount : ");
        double amount = scanner.nextDouble();
        scanner.nextLine();
        System.out.println("Enter Security Pin : ");
        String security_pin = scanner.next();
        try{
            connection.setAutoCommit(false);

                if(amount!=0) {
                String query = "SELECT * FROM accounts WHERE ac_number = ? AND security_pin = ?";
                PreparedStatement preparedStatement = connection.prepareStatement(query);
                preparedStatement.setLong(1, ac_number);
                preparedStatement.setString(2, security_pin);
                ResultSet res = preparedStatement.executeQuery();

                 if(res.next()){

                double current_balance = res.getDouble("balance");
                if(amount <= current_balance) {

                    String debit_query = "UPDATE accounts SET balance = balance - ? WHERE ac_number = ?";
                    PreparedStatement preparedStatement1 = connection.prepareStatement(debit_query);
                    preparedStatement1.setDouble(1, amount);
                    preparedStatement1.setLong(2, ac_number);
                    int rowsAffected = preparedStatement1.executeUpdate();

                    if (rowsAffected > 0) {

                        System.out.println("Rs. " + amount + " Debited Successfull!");
                        connection.commit();
                        connection.setAutoCommit(true);
                        return;
                    }
                    else{
                        System.out.println("Transaction failed!");
                        connection.rollback();
                        connection.setAutoCommit(true);
                    }

                }
                else{
                    System.out.println("Insufficient Balance!");
                }

                } else {
                     System.out.println("Invalid Pin!");
                 }

            }

        }catch(SQLException e){

            System.out.println(e.getMessage());

        }
        connection.setAutoCommit(true);
    }

    public void credit_money(long ac_number) throws SQLException {
        scanner.nextLine();
        System.out.println("Enter Amount : ");
        double amount = scanner.nextDouble();
        scanner.nextLine();
        System.out.println("Enter Security Pin : ");
        String security_pin = scanner.next();
        try{
            connection.setAutoCommit(false);

            if(amount!=0) {
                String query = "SELECT * FROM accounts WHERE ac_number = ? AND security_pin = ?";
                PreparedStatement preparedStatement = connection.prepareStatement(query);
                preparedStatement.setLong(1, ac_number);
                preparedStatement.setString(2, security_pin);
                ResultSet res = preparedStatement.executeQuery();

                if(res.next()){
                        String credit_query = "UPDATE accounts SET balance = balance + ? WHERE ac_number = ?";
                        PreparedStatement preparedStatement1 = connection.prepareStatement(credit_query);
                        preparedStatement1.setDouble(1, amount);
                        preparedStatement1.setLong(2, ac_number);
                        int rowsAffected = preparedStatement1.executeUpdate();

                        if (rowsAffected > 0) {

                            System.out.println("Rs. " + amount + " Credit Successfull!");
                            connection.commit();
                            connection.setAutoCommit(true);
                            return;
                        }
                        else{
                            System.out.println("Transaction failed!");
                            connection.rollback();
                            connection.setAutoCommit(true);
                        }

                    }

                } else {
                    System.out.println("Invalid Pin!");
                }

        }catch(SQLException e){

            System.out.println(e.getMessage());

        }
        connection.setAutoCommit(true);
    }

    public void getBalance(long ac_number) throws Exception{
        scanner.nextLine();
        System.out.println("Enter Security Pin : ");
        String security_pin = scanner.next();
        try{

            PreparedStatement preparedStatement = connection.prepareStatement("SELECT balance FROM accounts WHERE ac_number = ? AND security_pin = ?");
            preparedStatement.setLong(1, ac_number);
            preparedStatement.setString(2,security_pin);
            ResultSet set = preparedStatement.executeQuery();

            if(set.next()){
                double balance = set.getDouble("balance");
                System.out.println("Balance : "+ balance);
            }
            else{
                System.out.println("Invalid Pin");
            }

        } catch(SQLException e){

            System.out.println(e.getMessage());
        }
    }

    public void transferMoney(long sender_acNumber) {

        scanner.nextLine();
        System.out.println("Enter Receiver AC Number : ");
        long receiver_acNumber = scanner.nextLong();
        System.out.println("Amount : ");
        double amount = scanner.nextDouble();
        System.out.println("Enter Security Pin : ");
        String security_pin = scanner.next();

        try {
            connection.setAutoCommit(false);
            if (receiver_acNumber != 0 && sender_acNumber != 0) {

                PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM accounts WHERE ac_number = ? AND security_pin = ?");
                preparedStatement.setLong(1,sender_acNumber);
                preparedStatement.setString(2,security_pin);
                ResultSet set = preparedStatement.executeQuery();

                if(set.next()){
                    double current_balance = set.getDouble("balance");
                    if(amount <= current_balance){

                        String debit_query = "UPDATE accounts SET balance = balance - ? WHERE ac_number = ?";
                        String credit_query = "UPDATE accounts SET balance = balance + ? WHERE ac_number = ?";

                        PreparedStatement debitPreparedStatement = connection.prepareStatement(debit_query);
                        PreparedStatement creditPreparedStatement = connection.prepareStatement(credit_query);
                        debitPreparedStatement.setDouble(1,amount);
                        debitPreparedStatement.setLong(2,sender_acNumber);
                        creditPreparedStatement.setDouble(1,amount);
                        creditPreparedStatement.setLong(2,receiver_acNumber);

                        int rowsAffected1 = debitPreparedStatement.executeUpdate();
                        int rowsAffected2 = creditPreparedStatement.executeUpdate();

                        if(rowsAffected1 > 0 && rowsAffected2 > 0){

                            System.out.println("Transaction Successful");
                            System.out.println("Rs."+amount+" Transfer Successful");
                            connection.commit();
                            connection.setAutoCommit(true);
                            return;
                        }
                        else{
                            System.out.println("Transaction Failed ");
                            connection.rollback();
                            connection.setAutoCommit(true);
                        }
                    }
                    else{
                        System.out.println("Insufficient Balance");
                    }

                }else{
                    System.out.println("Security Pin Invalid");
                }

            } else {

                System.out.println("Invalid Account Number");
            }


        } catch (SQLException e) {

            System.out.println(e.getMessage());
        }
    }
    public static void main(String[] args) {
            
    }
}
