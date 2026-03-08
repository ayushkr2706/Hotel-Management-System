import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;
import java.util.ArrayList;


public class Main {
    private static final String url = "jdbc:mysql://localhost:3306/hotel_db";

    private static final String username = "root";

    private static final String password = "ayushkr1901#";

    public static void main(String[] args)  {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println(e.getMessage());
        }
        try {
            Connection con = DriverManager.getConnection(url, username, password);
            Scanner sc = new Scanner(System.in);
            while(true) {
                System.out.println();
                System.out.println("*** WELCOME TO TravelGo ***");

                System.out.println();
                System.out.println("1. RESERVE A ROOM");
                System.out.println("2. VIEW RESERVATIONS");
                System.out.println("3. GET ROOM NUMBER");
                System.out.println("4. UPDATE RESERVATIONS");
                System.out.println("5. DELETE RESERVATIONS");
                System.out.println("6. EXIT");
                System.out.println("Enter your choice: ");
                int choice = sc.nextInt();
                sc.nextLine();
                switch (choice) {
                    case 1:
                        reserveRoom(con, sc);
                        break;

                    case 2:
                        viewReservations(con);
                        break;

                    case 3:
                        getRoom(con, sc);
                        break;

                    case 4:
                        updateReservations(con, sc);
                        break;

                    case 5:
                        deleteReservation(con, sc);
                        break;

                    case 6:
                        exit();
                        sc.close();
                        return;

                    default:
                        System.out.println("Wrong choice");
                }

            }
        } catch(SQLException e){
            System.out.println(e.getMessage());
        } catch(InterruptedException e){
            throw new RuntimeException(e);
        }
    }

    private static void reserveRoom(Connection con, Scanner sc) throws SQLException{
        try{
            System.out.println("ENTER GUEST NAME: ");
            String guestName = sc.nextLine();
            System.out.println("ENTER ROOM NUMBER: ");
            int roomNumber = sc.nextInt();
            sc.nextLine();
            System.out.println("ENTER CONTACT NUMBER: ");
            String contactNumber = sc.nextLine();

            String query = "INSERT INTO reservations(guest_name, room_number, contact_number)" + " VALUES('" + guestName + "'," + roomNumber + " , '" + contactNumber + "')";

            try(Statement st = con.createStatement()){
                int affectedRows = st.executeUpdate(query);

                if(affectedRows > 0){
                    System.out.println("RESERVATION SUCCEEDED");
                }
                else{
                    System.out.println("RESERVATION FAILED");
                }
            }
        }
        catch(SQLException e){
            System.out.println(e.getMessage());
        }
    }

    private static void viewReservations(Connection con) throws SQLException{
        String query = "SELECT * FROM reservations";
        try(Statement st = con.createStatement()){
            try(ResultSet rs = st.executeQuery(query)){

                boolean found = false;
                while(rs.next()){
                    found = true;
                    System.out.println();
                    System.out.println(rs.getInt("reservation_id"));
                    System.out.println(rs.getString("guest_name"));
                    System.out.println(rs.getInt("room_number"));
                    System.out.println(rs.getString("contact_number"));
                    System.out.println(rs.getTimestamp("reservation_date").toString());
                }
                if(!found){
                    System.out.println("RESERVATION NOT FOUND");
                }

            }
        } catch(SQLException e){
            System.out.println(e.getMessage());
        }
    }

    private static void getRoom(Connection con, Scanner sc) throws SQLException{
        System.out.println("ENTER GUEST ID: ");
        int guestId = sc.nextInt();
        sc.nextLine();
        System.out.println("ENTER GUEST NAME: ");
        String guestName = sc.nextLine();
        String query = "SELECT room_number FROM reservations WHERE guest_name = '" + guestName + "' and reservation_id = " + guestId;
        try{
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(query);
           if(rs.next()){
               int roomNumber = rs.getInt("room_number");
               System.out.println("The room number is " + roomNumber);
           }
           else {
               System.out.println("Reservation not found for the given reservation id and guest name");
           }
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }
    }

    private static void updateReservations(Connection con, Scanner sc) throws SQLException{
        System.out.println("ENTER RESERVATION ID: ");
        int reservationId = sc.nextInt();
        sc.nextLine();
        if(!reservationExists(con, reservationId)){
            System.out.println("RESERVATION NOT FOUND");
            return;
        }
        System.out.println("ENTER NEW GUEST NAME: ");
        String newGuestName = sc.nextLine();
        System.out.println("ENTER NEW ROOM NUMBER: ");
        int newRoomNumber = sc.nextInt();
        sc.nextLine();
        System.out.println("ENTER NEW CONTACT NUMBER: ");
        String newContactNumber = sc.nextLine();
        String query = "UPDATE reservations SET guest_name = '" + newGuestName + "' , " + "room_number = " + newRoomNumber + ", " + "contact_number = '" + newContactNumber + "' " + "WHERE reservation_id = " + reservationId;
        try{
            Statement st = con.createStatement();
            int affectedRows = st.executeUpdate(query);
            if(affectedRows > 0){
                System.out.println("RESERVATION SUCCEEDED");
            }
            else{
                System.out.println("RESERVATION FAILED");
            }
        }
        catch(SQLException e){
            System.out.println(e.getMessage());
        }
    }
    private static void deleteReservation(Connection con, Scanner sc) throws SQLException{
        System.out.println("ENTER RESERVATION ID TO DELETE: ");
        int reservationId = sc.nextInt();

        try{
            if(!reservationExists(con, reservationId)){
                System.out.println("RESERVATION NOT FOUND");
                return;
            }
            String query = "DELETE FROM reservations WHERE reservation_id = " + reservationId;
           try(Statement st = con.createStatement()){
               int affectedRows = st.executeUpdate(query);
               if(affectedRows > 0){
                   System.out.println("RESERVATION DELETION SUCCEEDED");
               }
               else{
                   System.out.println("RESERVATION DELETION FAILED");
               }
           }
        } catch(SQLException e){
            System.out.println(e.getMessage());
        }
    }

    private static boolean reservationExists(Connection con, int reservationId) {
        try {
            String query = "SELECT reservation_id FROM reservations WHERE reservation_id = " + reservationId;
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(query)) {
                return rs.next();
            }
        }
        catch(SQLException e){
            System.out.println(e.getMessage());
            return false;
        }
    }
    public static void exit() throws InterruptedException{
        System.out.print("EXITING SYSTEM ");
        int i = 0;
        while(i<5){
            System.out.print(".");
            Thread.sleep(500);
            i++;
        }
        System.out.println();
        System.out.println("*** THANK YOU FOR USING TravelGo ***");
    }
}