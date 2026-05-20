import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class FlightGUI extends JFrame {

    static Connection con;
    JTextArea output;

    // DATABASE CONNECTION
    public static void connectDB() {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");

            String url = "jdbc:sqlserver://103.207.1.91:1433;"
                    + "databaseName=CSE9401;"
                    + "encrypt=true;"
                    + "trustServerCertificate=true;";

            String user = "MZCET";
            String password = "MZCET@1234";

            con = DriverManager.getConnection(url, user, password);
            System.out.println("Connected to SQL Server ✅");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // GUI
    public FlightGUI() {

        setTitle("Flight Delay Management System");
        setSize(600, 500);
        setLayout(new GridLayout(7, 1, 10, 10));

        JButton addPassenger = new JButton("Add Passenger");
        JButton addFlight = new JButton("Add Flight");
        JButton bookFlight = new JButton("Book Flight");
        JButton viewFlights = new JButton("View Flights");
        JButton delayFlight = new JButton("Delay Flight");
        JButton viewNotifications = new JButton("Notifications");

        output = new JTextArea();
        JScrollPane scroll = new JScrollPane(output);

        add(addPassenger);
        add(addFlight);
        add(bookFlight);
        add(viewFlights);
        add(delayFlight);
        add(viewNotifications);
        add(scroll);

        // ADD PASSENGER
        addPassenger.addActionListener(e -> {
            try {
                if (con == null)
                    return;

                int id = (int) (Math.random() * 1000);
                String name = JOptionPane.showInputDialog("Enter Name:");
                String email = JOptionPane.showInputDialog("Enter Email:");

                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO Passenger VALUES (?,?,?)");
                ps.setInt(1, id);
                ps.setString(2, name);
                ps.setString(3, email);
                ps.executeUpdate();

                output.setText("Passenger Added ID: " + id);

            } catch (Exception ex) {
                ex.printStackTrace();
                output.setText(ex.getMessage());
            }
        });

        // ADD FLIGHT
        addFlight.addActionListener(e -> {
            try {
                if (con == null)
                    return;

                int id = (int) (Math.random() * 1000);
                String source = JOptionPane.showInputDialog("Enter Source:");
                String dest = JOptionPane.showInputDialog("Enter Destination:");

                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO Flight VALUES (?,?,?,?,?)");
                ps.setInt(1, id);
                ps.setString(2, "AI" + id);
                ps.setString(3, source);
                ps.setString(4, dest);
                ps.setString(5, "On Time");
                ps.executeUpdate();

                output.setText("Flight Added ID: " + id);

            } catch (Exception ex) {
                ex.printStackTrace();
                output.setText(ex.getMessage());
            }
        });

        // BOOK FLIGHT
        bookFlight.addActionListener(e -> {
            try {
                if (con == null)
                    return;

                int bookingId = (int) (Math.random() * 1000);

                int pid = Integer.parseInt(
                        JOptionPane.showInputDialog("Enter Passenger ID:"));

                int fid = Integer.parseInt(
                        JOptionPane.showInputDialog("Enter Flight ID:"));

                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO Booking VALUES (?,?,?)");
                ps.setInt(1, bookingId);
                ps.setInt(2, pid);
                ps.setInt(3, fid);
                ps.executeUpdate();

                output.setText("Flight Booked Successfully");

            } catch (Exception ex) {
                ex.printStackTrace();
                output.setText(ex.getMessage());
            }
        });

        // VIEW FLIGHTS
        viewFlights.addActionListener(e -> {
            try {
                ResultSet rs = con.createStatement().executeQuery("SELECT * FROM Flight");
                StringBuilder data = new StringBuilder();

                while (rs.next()) {
                    data.append(rs.getInt(1)).append(" | ")
                            .append(rs.getString(2)).append(" | ")
                            .append(rs.getString(3)).append(" -> ")
                            .append(rs.getString(4)).append(" | ")
                            .append(rs.getString(5)).append("\n");
                }

                output.setText(data.toString());

            } catch (Exception ex) {
                ex.printStackTrace();
                output.setText(ex.getMessage());
            }
        });

        // DELAY FLIGHT
        delayFlight.addActionListener(e -> {
            try {
                int fid = Integer.parseInt(
                        JOptionPane.showInputDialog("Enter Flight ID to Delay:"));

                PreparedStatement ps = con.prepareStatement(
                        "UPDATE Flight SET status=? WHERE flightId=?");
                ps.setString(1, "Delayed");
                ps.setInt(2, fid);
                ps.executeUpdate();

                PreparedStatement ps2 = con.prepareStatement(
                        "SELECT passengerId FROM Booking WHERE flightId=?");
                ps2.setInt(1, fid);
                ResultSet rs = ps2.executeQuery();

                while (rs.next()) {
                    int pid = rs.getInt(1);

                    PreparedStatement ps3 = con.prepareStatement(
                            "INSERT INTO Notification(passengerId,message) VALUES (?,?)");
                    ps3.setInt(1, pid);
                    ps3.setString(2, "Flight " + fid + " is Delayed");
                    ps3.executeUpdate();
                }

                output.setText("Flight Delayed & Notifications Sent");

            } catch (Exception ex) {
                ex.printStackTrace();
                output.setText(ex.getMessage());
            }
        });

        // VIEW NOTIFICATIONS
        viewNotifications.addActionListener(e -> {
            try {
                ResultSet rs = con.createStatement().executeQuery("SELECT * FROM Notification");
                StringBuilder data = new StringBuilder();

                while (rs.next()) {
                    data.append("Passenger: ")
                            .append(rs.getInt(2))
                            .append(" | ")
                            .append(rs.getString(3))
                            .append("\n");
                }

                output.setText(data.toString());

            } catch (Exception ex) {
                ex.printStackTrace();
                output.setText(ex.getMessage());
            }
        });

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    public static void main(String[] args) {
        connectDB();
        new FlightGUI();
    }
}