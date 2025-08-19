package BankingSystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class User {

    private Connection connection;

    private Scanner scanner;

    public User(Connection connection, Scanner scanner){

        this.connection = connection;
        this.scanner = scanner;
    }
    public static void main(String[] args) {



    }

    public void register(){
        scanner.nextLine();
        System.out.println("Enter Full Name : ");
        String full_name = scanner.nextLine();
        System.out.println("Enter Email Address : ");
        String email = scanner.nextLine();
        System.out.println("Enter Password : ");
        String password = scanner.nextLine();

        if(user_exists(email)){
            System.out.println("This has already been used, Try different email!");
            return;
        }
        String query = "INSERT into user(full_name,email,password) VALUES(?,?,?)";
        try{
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1,full_name);
            preparedStatement.setString(2,email);
            preparedStatement.setString(3,password);
            int rowsAffected = preparedStatement.executeUpdate();

            if(rowsAffected > 0){
                System.out.println("Registered Successfull!");
            }
            else{
                System.out.println("Registered Failed!");
            }

        }catch (SQLException e){
            System.out.println(e.getMessage());
        }
    }

    public String email(){

        scanner.nextLine();
        System.out.println("Enter Email : ");
        String email = scanner.next();
        System.out.println("Enter Password : ");
        String password = scanner.next();

        String query = "SELECT * FROM user WHERE email = ? AND password = ?";
        try{
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1,email);
            preparedStatement.setString(2,password);
            ResultSet set = preparedStatement.executeQuery();

            if(set.next()){
                return email;
            }
            else{
                return null;
            }
        }catch (SQLException e){

            System.out.println(e.getMessage());
        }
        return null;
    }

    public boolean user_exists(String email){

        String query = "SELECT * FROM user WHERE email = ?";
        try{
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1,email);
            ResultSet set = preparedStatement.executeQuery();

            if(set.next()){
                return true;
            }
            else return false;
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }
        return false;
    }

    public String login(){
        scanner.nextLine();
        System.out.println("Email :");
        String email = scanner.next();
        System.out.println("Password :");
        String password = scanner.next();

        String query = "SELECT * FROM user WHERE email = ? AND password = ?";

        try{
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1,email);
            preparedStatement.setString(2,password);
            ResultSet set = preparedStatement.executeQuery();

            if(set.next()){
                return email;
            }
            else{
                return null;
            }
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }
        return null;
    }

}
