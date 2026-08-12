import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Random;

public class Database {

    private static final String URL = "jdbc:sqlite:reservations.db";

    private final Connection connection;
    private final Random random = new Random();

    public Database() {
        try {
            connection = DriverManager.getConnection(URL);
            initSchema();
            seedData();
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    private void initSchema() throws SQLException {
        execute("CREATE TABLE IF NOT EXISTS users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT UNIQUE NOT NULL, " +
                "password TEXT NOT NULL)");
        execute("CREATE TABLE IF NOT EXISTS trains (" +
                "train_no TEXT PRIMARY KEY, " +
                "train_name TEXT NOT NULL)");
        execute("CREATE TABLE IF NOT EXISTS reservations (" +
                "pnr TEXT PRIMARY KEY, " +
                "passenger_name TEXT NOT NULL, " +
                "train_no TEXT NOT NULL, " +
                "train_name TEXT NOT NULL, " +
                "class_type TEXT NOT NULL, " +
                "date_of_journey TEXT NOT NULL, " +
                "source_station TEXT NOT NULL, " +
                "destination_station TEXT NOT NULL)");
    }

    private void execute(String sql) throws SQLException {
        try (PreparedStatement st = connection.prepareStatement(sql)) {
            st.executeUpdate();
        }
    }

    private void seedData() throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT OR IGNORE INTO users (username, password) VALUES (?, ?)")) {
            ps.setString(1, "admin");
            ps.setString(2, "admin123");
            ps.executeUpdate();
        }

        String[][] trains = {
                {"101", "Rajdhani Express"},
                {"102", "Shatabdi Express"},
                {"103", "Vande Bharat"},
                {"104", "Intercity Express"},
                {"105", "Duronto Express"}
        };
        for (String[] train : trains) {
            try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT OR IGNORE INTO trains (train_no, train_name) VALUES (?, ?)")) {
                ps.setString(1, train[0]);
                ps.setString(2, train[1]);
                ps.executeUpdate();
            }
        }
    }

    public boolean authenticate(String username, String password) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT 1 FROM users WHERE username = ? AND password = ?")) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public String findTrainName(String trainNo) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT train_name FROM trains WHERE train_no = ?")) {
            ps.setString(1, trainNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    public String saveReservation(String passengerName, String trainNo, String trainName,
                                  String classType, String dateOfJourney,
                                  String source, String destination) throws SQLException {
        String pnr = generateUniquePnr();
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO reservations (pnr, passenger_name, train_no, train_name, class_type, date_of_journey, source_station, destination_station) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, pnr);
            ps.setString(2, passengerName);
            ps.setString(3, trainNo);
            ps.setString(4, trainName);
            ps.setString(5, classType);
            ps.setString(6, dateOfJourney);
            ps.setString(7, source);
            ps.setString(8, destination);
            ps.executeUpdate();
        }
        return pnr;
    }

    private String generateUniquePnr() throws SQLException {
        for (int attempt = 0; attempt < 100; attempt++) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 10; i++) {
                sb.append(random.nextInt(10));
            }
            String pnr = sb.toString();
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT 1 FROM reservations WHERE pnr = ?")) {
                ps.setString(1, pnr);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return pnr;
                    }
                }
            }
        }
        throw new SQLException("Could not generate a unique PNR.");
    }

    public Reservation findReservation(String pnr) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT pnr, passenger_name, train_no, train_name, class_type, date_of_journey, source_station, destination_station " +
                        "FROM reservations WHERE pnr = ?")) {
            ps.setString(1, pnr);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Reservation(
                            rs.getString("pnr"),
                            rs.getString("passenger_name"),
                            rs.getString("train_no"),
                            rs.getString("train_name"),
                            rs.getString("class_type"),
                            rs.getString("date_of_journey"),
                            rs.getString("source_station"),
                            rs.getString("destination_station"));
                }
                return null;
            }
        }
    }

    public boolean cancelReservation(String pnr) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "DELETE FROM reservations WHERE pnr = ?")) {
            ps.setString(1, pnr);
            return ps.executeUpdate() > 0;
        }
    }

    public void close() {
        try {
            connection.close();
        } catch (SQLException ignored) {
        }
    }
}