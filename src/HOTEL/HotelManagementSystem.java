package HOTEL;

import java.io.Console;
import java.sql.*;
import java.util.Scanner;


public class HotelManagementSystem {

    public static final String url = "jdbc:mysql://localhost:3306/hotel_db";

    public static final String username = "root";

    public static final String password = "password";


    public static void main(String[] args) throws ClassNotFoundException, SQLException{

        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch(ClassNotFoundException e){

            System.out.println(e.getMessage());
        }

        try{

            Connection connection = DriverManager.getConnection(url,username,password);

            Statement statement = connection.createStatement();

            // login
            if(!login(connection,new Scanner(System.in))){
                exitFromProgram();
                return;
            }

            while(true) {
                System.out.println();
                System.out.println("HOTEL MANAGEMENT SYSTEM");
                Scanner scanner = new Scanner(System.in);
                System.out.println("1. Reserve a Room");
                System.out.println("2. View Reservations");
                System.out.println("3. Get Room Number");
                System.out.println("4. Update Reservation");
                System.out.println("5. Delete Reservation");
                System.out.println("6. Exit");
                System.out.println("Choose an Option : ");
                int choice = scanner.nextInt();
                switch (choice) {

                    case 1:
                        reserveRoom(connection, scanner, statement);
                        break;

                    case 2:
                        viewReservation(connection, statement);
                        break;

                    case 3:
                        getRoomNumber(connection, scanner);
                        break;

                    case 4:
                        updateReservation(connection, scanner);
                        break;

                    case 5:
                        deleteReservation(connection, scanner);
                        break;

                    case 6:
                        exitFromProgram();
                        scanner.close();
                        return;

                    default:

                        System.out.println("Please Enter Valid Option!");
                }
            }
        } catch(SQLException e){

            System.out.println(e.getMessage());

        } catch (InterruptedException e){

            throw new RuntimeException(e);
        }
    }


    private static void reserveRoom(Connection connection, Scanner scanner, Statement statement) throws SQLException{

        System.out.println("Enter Guest Name : ");
        String guestName = scanner.next();

        System.out.println("Enter Room Number : ");
        int roomNumber = scanner.nextInt();

        System.out.println("Enter Contact Number : ");
        String contactNumber = scanner.next();

        String query = "INSERT INTO reservation(guest_name, room_number, contact_number) VALUES('" + guestName + "'," + roomNumber + ",'" + contactNumber +"');";

        try{
            int affectRows = statement.executeUpdate(query);

            if(affectRows > 0){
                System.out.println("Reservation Successfull!");
            }
            else {
                System.out.println("Reservation Failed!");
            }
        } catch(SQLException e){
            System.out.println(e.getMessage());
        }
    }


    private static void viewReservation(Connection connection, Statement statement) throws SQLException{

        try{
            String query = "SELECT reservation_id, guest_name, room_number, contact_number, reservation_date FROM reservation;";
            ResultSet result = statement.executeQuery(query);

            System.out.println("Currrent Reservations : ");
            System.out.println("+-----------------+-----------------+----------------+----------------------+------------------------+");
            System.out.println("| RESERVATION ID | GUEST            | ROOM NUMBER    |  CONTACT NUMBER     |  RESERVATION DATE       |");
            System.out.println("+-----------------+-----------------+----------------+----------------------+------------------------+");

            while(result.next()){

                int reservationID = result.getInt("reservation_id");
                String name = result.getString("guest_name");
                int roomNumber = result.getInt("room_number");
                String contactNumber = result.getString("contact_number");
                String date = result.getTimestamp("reservation_date").toString();

                // to format and display the data in a table-like format
                System.out.printf("|  %-14d |  %-15s  | %-13d  | %-20s  | %-19s    |\n",reservationID, name, roomNumber, contactNumber, date);

            }
            System.out.println("+-----------------+-----------------+----------------+----------------------+------------------------+");
        } catch(SQLException e){

            System.out.println(e.getMessage());
        }
    }

    private static void getRoomNumber( Connection connection,Scanner scanner) throws SQLException{

        try {
            System.out.println("Enter Reservation ID : ");
            int id = scanner.nextInt();
            System.out.println("Enter Guest Name : ");
            String name = scanner.next();

            String query = "SELECT room_number FROM reservation " +
                    "WHERE reservation_id = " + id +
                    " AND guest_name = '" + name + "'";

            try (Statement statement = connection.createStatement()){
                ResultSet set = statement.executeQuery(query);

                if (set.next()) {

                    int room_number = set.getInt("room_number");
                    System.out.println("Room no for Reservation ID " + id +
                            "and guest " + name + "is : " + room_number);
                } else {
                    System.out.println("Reservation not found for given Reservation ID and Name..");
                }
            }
        }
            catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void updateReservation(Connection connection, Scanner scanner) throws SQLException{

        try {
            System.out.println("Enter the Reservation ID to Update : ");
            int reservationId = scanner.nextInt();

            if (!reservationExists(connection, reservationId)) {
                System.out.println("The ID you entered was not Reserved!");
                return;
            }

            System.out.println("Enter new Guest name : ");
            String newGuestName = scanner.next();

            System.out.println("Enter new Guest room no :");
            int newRoomNumber = scanner.nextInt();

            System.out.println("Enter new Contact no : ");
            String newContactNumber = scanner.next();

            String query = "UPDATE reservation SET guest_name = '" + newGuestName + "', " +
                    "room_number = " + newRoomNumber + ", " + "contact_number = '" + newContactNumber + "' " +
                    "WHERE reservation_id = " + reservationId;

            try (Statement statement = connection.createStatement()) {

                int affectedRows = statement.executeUpdate(query);

                if (affectedRows > 0) {
                    System.out.println("Update Successfully!");
                } else System.out.println("Update Failed !");
            }

        } catch (SQLException e) {

            System.out.println(e.getMessage());
        }
    }

    private static void deleteReservation(Connection connection, Scanner scanner) throws SQLException{

        try{

            System.out.println("Enter Reservation ID to Delete : ");
            int reservationID = scanner.nextInt();

            if(!reservationExists(connection,reservationID)){
                System.out.println("Sorry! this reservation does not Exists for given ID");
                return;
            }

            String query = "DELETE from reservation WHERE reservation_id = " + reservationID;

            try(Statement statement = connection.createStatement()){

                int rowsAffected = statement.executeUpdate(query);

                if(rowsAffected > 0){
                    System.out.println("Deleted Successfully!");
                }
                else System.out.println("Sorry! Try Again");

            }

        } catch(SQLException e){
            System.out.println(e.getMessage());
        }
    }

    private static boolean reservationExists(Connection connection, int reservationId){

        try{
                String query = "SELECT reservation_id FROM reservation WHERE reservation_id ="+reservationId;

                try(Statement statement = connection.createStatement()){

                    ResultSet set = statement.executeQuery(query);
                    return set.next();
                }
        } catch (SQLException e){
            System.out.println(e.getMessage());
            return false;
        }


    }

    private static void exitFromProgram() throws InterruptedException{

        System.out.print("Exiting System");
        int i =5;
        while(i>0){
            System.out.print(".");
            Thread.sleep(1000);
            i--;
        }
        System.out.println();
        System.out.println("Thank You For Using Our System!");
    }

    private static boolean login(Connection connection, Scanner scanner) throws SQLException{

        Console con = System.console();

        System.out.println("--------------LOGIN---------------\n");
        System.out.println("Enter Username : ");
        String userName = scanner.next();
        String passWord;

        if(con != null){

            char[]  pwArr = con.readPassword("Enter Password : ");
            passWord = new String(pwArr);
        }
        else {
            System.out.println("Enter Password (not hidden)");
            passWord = scanner.next();
        }

        String query = "SELECT * FROM users WHERE username = ? AND password = ?";

        try{PreparedStatement pst = connection.prepareStatement(query);
            pst.setString(1,userName);
            pst.setString(2,passWord);

            ResultSet set = pst.executeQuery();

            if(set.next()){

                System.out.println("Login Successfull\n");
                return true;
            }
            else{
                System.out.println("Invalid Credentials, try again!");
                return false;
            }
        } catch (SQLException e){
            System.out.println(e.getMessage());
        }
        return false;
    }

}
