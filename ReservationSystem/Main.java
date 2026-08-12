import javax.swing.*;
import java.awt.*;

public class Main {

    private static Database database;

    private final JFrame loginFrame = new JFrame("Online Reservation System - Login");
    private final JTextField usernameField = new JTextField(14);
    private final JPasswordField passwordField = new JPasswordField(14);
    private final JLabel statusLabel = new JLabel(" ");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                database = new Database();
                new Main().setLoginVisible();
            } catch (RuntimeException e) {
                JOptionPane.showMessageDialog(null,
                        "Could not connect to the database.\n" + e.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }

    private void setLoginVisible() {
        buildLogin();
        loginFrame.setVisible(true);
    }

    private void buildLogin() {
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setSize(420, 260);
        loginFrame.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 8, 6, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Online Reservation System");
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        gc.gridx = 0; gc.gridy = 0; gc.gridwidth = 2;
        panel.add(title, gc);
        gc.gridwidth = 1;

        addRow(panel, gc, 1, "Username:", usernameField);
        addRow(panel, gc, 2, "Password:", passwordField);

        JButton loginButton = new JButton("Login");
        gc.gridx = 0; gc.gridy = 3; gc.gridwidth = 2;
        gc.fill = GridBagConstraints.NONE;
        panel.add(loginButton, gc);

        statusLabel.setForeground(Color.RED.darker());
        gc.gridy = 4; gc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(statusLabel, gc);

        JLabel hint = new JLabel("Demo login:  admin  /  admin123");
        hint.setFont(hint.getFont().deriveFont(Font.ITALIC, 11f));
        hint.setForeground(Color.GRAY);
        gc.gridy = 5;
        panel.add(hint, gc);

        loginButton.addActionListener(e -> doLogin());
        usernameField.addActionListener(e -> doLogin());
        passwordField.addActionListener(e -> doLogin());
        loginFrame.add(panel);
    }

    private void addRow(JPanel panel, GridBagConstraints gc, int row, String label, JComponent field) {
        gc.gridx = 0; gc.gridy = row; gc.gridwidth = 1;
        gc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel(label), gc);
        gc.gridx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, gc);
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        try {
            if (database.authenticate(username, password)) {
                statusLabel.setText(" ");
                openDashboard();
            } else {
                statusLabel.setText("Access denied. Invalid username or password.");
                passwordField.setText("");
            }
        } catch (Exception e) {
            statusLabel.setText("Login failed: " + e.getMessage());
        }
    }

    private void openDashboard() {
        loginFrame.dispose();

        JFrame dashboard = new JFrame("Online Reservation System - Dashboard");
        dashboard.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        dashboard.setSize(360, 220);
        dashboard.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(3, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JButton bookButton = new JButton("Book Reservation");
        bookButton.addActionListener(e -> new ReservationForm(dashboard, database).setVisible(true));

        JButton cancelButton = new JButton("Cancel Reservation");
        cancelButton.addActionListener(e -> new CancellationForm(dashboard, database).setVisible(true));

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> {
            dashboard.dispose();
            new Main().setLoginVisible();
        });

        panel.add(bookButton);
        panel.add(cancelButton);
        panel.add(logoutButton);
        dashboard.add(panel);
        dashboard.setVisible(true);
    }
}