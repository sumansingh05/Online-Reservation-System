import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class ReservationForm extends JDialog {

    private final Database database;

    private final JTextField passengerField = new JTextField(15);
    private final JTextField trainNoField = new JTextField(15);
    private final JTextField trainNameField = new JTextField(15);
    private final JComboBox<String> classBox = new JComboBox<>(
            new String[]{"Sleeper", "AC Tier 1", "AC Tier 2", "AC Tier 3", "First Class"});
    private final JTextField dateField = new JTextField(15);
    private final JTextField sourceField = new JTextField(15);
    private final JTextField destinationField = new JTextField(15);
    private String lastAutoName = "";

    public ReservationForm(JFrame owner, Database database) {
        super(owner, "Book Reservation", true);
        this.database = database;
        buildUi();
        trainNoField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { lookupTrain(); }
            public void removeUpdate(DocumentEvent e) { lookupTrain(); }
            public void changedUpdate(DocumentEvent e) { lookupTrain(); }
        });
        pack();
        setLocationRelativeTo(owner);
    }

    private void buildUi() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5, 8, 5, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;

        dateField.setText(LocalDate.now().toString());
        dateField.setToolTipText("Format: yyyy-MM-dd");

        addRow(panel, gc, 0, "Passenger Name:", passengerField);
        addRow(panel, gc, 1, "Train Number:", trainNoField);
        addRow(panel, gc, 2, "Train Name:", trainNameField);
        addRow(panel, gc, 3, "Class Type:", classBox);
        addRow(panel, gc, 4, "Date of Journey:", dateField);
        addRow(panel, gc, 5, "Source Station:", sourceField);
        addRow(panel, gc, 6, "Destination Station:", destinationField);

        JButton bookButton = new JButton("Book / Insert");
        bookButton.addActionListener(e -> bookReservation());
        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> clearForm());

        gc.gridy = 7; gc.gridwidth = 1; gc.fill = GridBagConstraints.NONE;
        gc.gridx = 0; panel.add(bookButton, gc);
        gc.gridx = 1; panel.add(clearButton, gc);
        add(panel);
    }

    private void addRow(JPanel panel, GridBagConstraints gc, int row, String label, JComponent field) {
        gc.gridx = 0; gc.gridy = row; gc.gridwidth = 1;
        gc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel(label), gc);
        gc.gridx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, gc);
    }

    private void lookupTrain() {
        String trainNo = trainNoField.getText().trim();
        if (trainNo.isEmpty()) {
            return;
        }
        try {
            String name = database.findTrainName(trainNo);
            if (name == null) {
                return;
            }
            String current = trainNameField.getText().trim();
            if (current.isEmpty() || current.equals(lastAutoName)) {
                trainNameField.setText(name);
                lastAutoName = name;
            }
        } catch (Exception ignored) {
        }
    }

    private void bookReservation() {
        String name = passengerField.getText().trim();
        String trainNo = trainNoField.getText().trim();
        String trainName = trainNameField.getText().trim();
        String classType = (String) classBox.getSelectedItem();
        String date = dateField.getText().trim();
        String source = sourceField.getText().trim();
        String destination = destinationField.getText().trim();

        if (name.isEmpty() || trainNo.isEmpty() || trainName.isEmpty() || date.isEmpty()
                || source.isEmpty() || destination.isEmpty()) {
            showError("All fields are required.");
            return;
        }
        if (!trainNo.matches("\\d+")) {
            showError("Train number must be numeric.");
            return;
        }
        if (!isValidDate(date)) {
            showError("Date must be valid and in yyyy-MM-dd format, not in the past.");
            return;
        }
        if (source.equalsIgnoreCase(destination)) {
            showError("Source and destination stations must be different.");
            return;
        }

        try {
            String pnr = database.saveReservation(name, trainNo, trainName, classType, date, source, destination);
            String details = "PNR: " + pnr
                    + "\nPassenger: " + name
                    + "\nTrain: " + trainNo + " - " + trainName
                    + "\nClass: " + classType
                    + "\nDate of Journey: " + date
                    + "\nRoute: " + source + " -> " + destination;
            JOptionPane.showMessageDialog(this,
                    "Reservation confirmed!\n\n" + details,
                    "Booking Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
        } catch (Exception ex) {
            showError("Could not save reservation: " + ex.getMessage());
        }
    }

    private boolean isValidDate(String text) {
        if (!text.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return false;
        }
        try {
            LocalDate date = LocalDate.parse(text);
            return !date.isBefore(LocalDate.now());
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }

    private void clearForm() {
        passengerField.setText("");
        trainNoField.setText("");
        trainNameField.setText("");
        lastAutoName = "";
        dateField.setText(LocalDate.now().toString());
        sourceField.setText("");
        destinationField.setText("");
        passengerField.requestFocusInWindow();
    }
}