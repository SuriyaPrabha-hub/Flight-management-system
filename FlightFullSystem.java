import javax.swing.*;
import java.awt.GridLayout;
import java.sql.*;
import java.util.*;

// =======================
// SINGLETON (DB CONNECTION)
// =======================
class DBConnection {
    private static Connection con;

    public static Connection getInstance() {
        try {
            if (con == null) {
                Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");

                con = DriverManager.getConnection(
                        "jdbc:sqlserver://103.207.1.91:1433;"
                                + "databaseName=CSE9401;"
                                + "encrypt=true;"
                                + "trustServerCertificate=true;",
                        "MZCET",
                        "MZCET@1234");

                System.out.println("DB Connected ✅");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return con;
    }
}

// =======================
// USER (ABSTRACT)
// =======================
abstract class User {
    String name;

    public abstract void role();
}

// =======================
// PASSENGER
// =======================
class Passenger extends User {
    public Passenger(String name) {
        this.name = name;
    }

    public void role() {
        System.out.println(name + " is Passenger");
    }
}

// =======================
// ADMIN
// =======================
class Admin extends User {
    public Admin(String name) {
        this.name = name;
    }

    public void role() {
        System.out.println(name + " is Admin");
    }
}

// =======================
// FACTORY PATTERN
// =======================
class UserFactory {
    public static User getUser(String type, String name) {
        if (type.equalsIgnoreCase("passenger"))
            return new Passenger(name);
        else if (type.equalsIgnoreCase("admin"))
            return new Admin(name);
        return null;
    }
}

// =======================
// OBSERVER
// =======================
interface Observer {
    void update(String msg);
}

class PassengerObserver implements Observer {
    String name;

    public PassengerObserver(String name) {
        this.name = name;
    }

    public void update(String msg) {
        System.out.println("Notification to " + name + ": " + msg);
    }
}

// =======================
// FLIGHT (SUBJECT)
// =======================
class Flight {
    java.util.List<Observer> observers = new ArrayList<>();

    public void addObserver(Observer o) {
        observers.add(o);
    }

    public void notifyObservers(String msg) {
        for (Observer o : observers) {
            o.update(msg);
        }
    }
}

// =======================
// MAIN GUI CLASS
// =======================
public class FlightFullSystem extends JFrame {

    Connection con;
    JTextArea output;

    public FlightFullSystem() {

        con = DBConnection.getInstance();

        setTitle("Flight Delay & Cancellation System");
        setSize(600, 500);
        setLayout(new GridLayout(7, 1, 10, 10));

        JButton addPassenger = new JButton("Add Passenger");
        JButton addFlight = new JButton("Add Flight");
        JButton bookFlight = new JButton("Book Flight");
        JButton delayFlight = new JButton("Delay Flight");
        JButton viewFlights = new JButton("View Flights");
        JButton viewNotifications = new JButton("View Notifications");

        output = new JTextArea();
        JScrollPane scroll = new JScrollPane(output);

        add(addPassenger);
        add(addFlight);
        add(bookFlight);
        add(delayFlight);
        add(viewFlights);
        add(viewNotifications);
        add(scroll);

        // ================= ADD PASSENGER =================
        addPassenger.addActionListener(e -> {
            try {
                int id = (int) (Math.random() * 1000);

                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO Passenger VALUES (?,?,?)");

                ps.setInt(1, id);
                ps.setString(2, "Suriya");
                ps.setString(3, "suriya@gmail.com");

                ps.executeUpdate();

                output.setText("Passenger Added ID: " + id);

            } catch (Exception ex) {
                output.setText(ex.toString());
            }
        });

        // ================= ADD FLIGHT =================
        addFlight.addActionListener(e -> {
            try {
                int id = (int) (Math.random() * 1000);

                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO Flight VALUES (?,?,?,?,?)");

                ps.setInt(1, id);
                ps.setString(2, "AI" + id);
                ps.setString(3, "Chennai");
                ps.setString(4, "Delhi");
                ps.setString(5, "On Time");

                ps.executeUpdate();

                output.setText("Flight Added ID: " + id);

            } catch (Exception ex) {
                output.setText(ex.toString());
            }
        });

        // ================= BOOK FLIGHT =================
        bookFlight.addActionListener(e -> {
            try {
                int bid = (int) (Math.random() * 1000);

                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO Booking VALUES (?,?,?)");

                ps.setInt(1, bid);
                ps.setInt(2, 1);
                ps.setInt(3, 101);

                ps.executeUpdate();

                output.setText("Flight Booked");

            } catch (Exception ex) {
                output.setText(ex.toString());
            }
        });

        // ================= DELAY FLIGHT =================
        delayFlight.addActionListener(e -> {
            try {
                int flightId = 101;

                PreparedStatement ps = con.prepareStatement(
                        "UPDATE Flight SET status='Delayed' WHERE flightId=?");
                ps.setInt(1, flightId);
                ps.executeUpdate();

                // Observer Pattern Trigger
                Flight flight = new Flight();
                flight.addObserver(new PassengerObserver("Suriya"));
                flight.addObserver(new PassengerObserver("Arun"));
                flight.notifyObservers("Flight " + flightId + " Delayed");

                // Insert notification in DB
                PreparedStatement ps2 = con.prepareStatement(
                        "INSERT INTO Notification(passengerId,message) VALUES (?,?)");
                ps2.setInt(1, 1);
                ps2.setString(2, "Flight Delayed");
                ps2.executeUpdate();

                output.setText("Flight Delayed + Notification Sent");

            } catch (Exception ex) {
                output.setText(ex.toString());
            }
        });

        // ================= VIEW FLIGHTS =================
        viewFlights.addActionListener(e -> {
            try {
                ResultSet rs = con.createStatement().executeQuery("SELECT * FROM Flight");

                String data = "";
                while (rs.next()) {
                    data += rs.getInt(1) + " | "
                            + rs.getString(2) + " | "
                            + rs.getString(3) + " -> "
                            + rs.getString(4) + " | "
                            + rs.getString(5) + "\n";
                }

                output.setText(data);

            } catch (Exception ex) {
                output.setText(ex.toString());
            }
        });

        // ================= VIEW NOTIFICATIONS =================
        viewNotifications.addActionListener(e -> {
            try {
                ResultSet rs = con.createStatement().executeQuery("SELECT * FROM Notification");

                String data = "";
                while (rs.next()) {
                    data += "Passenger: " + rs.getInt(2)
                            + " | " + rs.getString(3) + "\n";
                }

                output.setText(data);

            } catch (Exception ex) {
                output.setText(ex.toString());
            }
        });

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    // ================= MAIN =================
    public static void main(String[] args) {

        // Factory Demo
        User u1 = UserFactory.getUser("passenger", "Suriya");
        User u2 = UserFactory.getUser("admin", "Manager");

        u1.role();
        u2.role();

        new FlightFullSystem();
    }
}