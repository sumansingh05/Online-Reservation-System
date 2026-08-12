import javax.swing.*;
import java.lang.reflect.Field;

public class TestUi {
    public static void main(String[] args) {
        try {
            Database db = new Database();
            JFrame owner = new JFrame();
            ReservationForm form = new ReservationForm(owner, db);

            Field tnField = ReservationForm.class.getDeclaredField("trainNoField");
            tnField.setAccessible(true);
            JTextField trainNo = (JTextField) tnField.get(form);

            Field tnName = ReservationForm.class.getDeclaredField("trainNameField");
            tnName.setAccessible(true);
            JTextField trainName = (JTextField) tnName.get(form);

            trainNo.setText("101");
            System.out.println("trainName after '101' = '" + trainName.getText() + "'");

            trainNo.setText("999");
            System.out.println("trainName after '999' = '" + trainName.getText() + "'");

            trainNo.setText("103");
            System.out.println("trainName after '103' = '" + trainName.getText() + "'");

            db.close();
            System.out.println("DONE");
        } catch (Throwable t) {
            t.printStackTrace();
            System.exit(1);
        }
    }
}