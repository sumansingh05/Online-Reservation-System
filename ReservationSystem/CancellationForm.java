import javax.swing.*;
import java.awt.*;

public class CancellationForm extends JDialog {

    private final Database database;

    private final JTextField pnrField = new JTextField(15);
    private final JTextArea detailsArea = new JTextArea(9, 30);
    private final JButton fetchButton = new JButton("Fetch Details");
    private final JButton cancelButton = new JButton("Confirm Cancellation");

    private Reservation fetched;

    public CancellationForm(JFrame owner, Database database) {
        super(owner, "Cancel Reservation", true);
        this.database = database;
        buildUi();
        pack();
        setLocationRelativeTo(owner);
    }

    private void buildUi() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 8, 6, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;

        gc.gridx = 0; gc.gridy = 0; gc.gridwidth = 1;
        gc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("PNR Number:"), gc);
        gc.gridx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(pnrField, gc);
        gc.gridx = 2;
        gc.fill = GridBagConstraints.NONE;
        panel.add(fetchButton, gc);

        detailsArea.setEditable(false);
        detailsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(detailsArea);
        gc.gridx = 0; gc.gridy = 1; gc.gridwidth = 3;
        gc.fill = GridBagConstraints.BOTH;
        gc.weightx = 1; gc.weighty = 1;
        panel.add(scroll, gc);

        cancelButton.setEnabled(false);
        gc.gridy = 2; gc.fill = GridBagConstraints.NONE; gc.weightx = 0; gc.weighty = 0;
        panel.add(cancelButton, gc);

        gc.gridy = 3;
        JLabel note = new JLabel("Booking details appear here after fetching.");
        note.setFont(note.getFont().deriveFont(Font.ITALIC, 11f));
        note.setForeground(Color.GRAY);
        panel.add(note, gc);

        fetchButton.addActionListener(e -> fetch());
        cancelButton.addActionListener(e -> confirmCancel());
        pnrField.addActionListener(e -> fetch());
        add(panel);
    }

    private void fetch() {
        String pnr = pnrField.getText().trim();
        if (!pnr.matches("\\d+")) {
            JOptionPane.showMessageDialog(this,
                    "PNR must be a numeric value.", "Invalid PNR", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            fetched = database.findReservation(pnr);
            if (fetched == null) {
                detailsArea.setText("No reservation found for PNR " + pnr + ".");
                cancelButton.setEnabled(false);
            } else {
                detailsArea.setText(fetched.toMultilineString());
                cancelButton.setEnabled(true);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not fetch reservation: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void confirmCancel() {
        if (fetched == null) {
            return;
        }
        String pnr = fetched.getPnr();
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to cancel booking PNR " + pnr + "?\n" +
                        "Passenger: " + fetched.getPassengerName() + "\n" +
                        "Train: " + fetched.getTrainNo() + " - " + fetched.getTrainName() +
                        "\n\nThis action cannot be undone.",
                "Confirm Cancellation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (database.cancelReservation(pnr)) {
                JOptionPane.showMessageDialog(this,
                        "Booking PNR " + pnr + " has been cancelled successfully.",
                        "Cancellation Successful", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Booking PNR " + pnr + " no longer exists.",
                        "Cancellation Failed", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not cancel reservation: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        pnrField.setText("");
        detailsArea.setText("");
        cancelButton.setEnabled(false);
        fetched = null;
        pnrField.requestFocusInWindow();
    }
}