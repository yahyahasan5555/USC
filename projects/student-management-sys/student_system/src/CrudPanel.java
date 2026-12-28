import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

// The shared shape of the four screens:
// form on top (GridLayout), table in the middle, buttons at the bottom (FlowLayout)
public abstract class CrudPanel extends JPanel {

    // A database action that may fail
    interface Action {
        void run() throws SQLException;
    }

    private final JPanel form = new JPanel(new GridLayout(0, 2, 5, 5)); // 0 = any number of rows
    private final DefaultTableModel model = new DefaultTableModel() {
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    CrudPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel buttons = new JPanel(new FlowLayout());
        addButton(buttons, "Add", this::addRecord);
        addButton(buttons, "Update", this::updateRecord);
        addButton(buttons, "Delete", this::confirmDelete);
        addButton(buttons, "Search by ID", this::searchRecord);
        addButton(buttons, "Show All", this::showAll);
        addButton(buttons, "Clear", this::clearForm);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private void addButton(JPanel panel, String text, Action action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> attempt(action));
        panel.add(button);
    }

    // Runs an action and shows a message instead of crashing if something is wrong
    void attempt(Action action) {
        try {
            action.run();
        } catch (IllegalArgumentException ex) {          // bad input from the user
            message(ex.getMessage());
        } catch (SQLException ex) {                      // the database said no
            int code = ex.getErrorCode();
            if (code == 2627 || code == 2601) {
                message("This ID, name or email already exists.");
            } else if (code == 547) {
                message("Not allowed: a value breaks a rule, or other records still use this one.");
            } else {
                message("Database error: " + ex.getMessage());
            }
        }
    }

    private void confirmDelete() throws SQLException {
        int answer = JOptionPane.showConfirmDialog(this, "Delete this record?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            deleteRecord();
        }
    }

    // ---- helpers used by the four screens ----

    void addRow(String label, JComponent field) {
        form.add(new JLabel(label));
        form.add(field);
    }

    void message(String text) {
        JOptionPane.showMessageDialog(this, text);
    }

    void show(String sql) throws SQLException {
        DB.fillTable(model, sql);
    }

    // Call after update or delete: 0 changed rows means the ID does not exist
    void finish(int changedRows, String successText) throws SQLException {
        if (changedRows == 0) {
            message("No record with this ID.");
        } else {
            message(successText);
            clearForm();
            showAll();
        }
    }

    static String text(JTextField field, String name) {
        String value = field.getText().trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Please enter " + name + ".");
        }
        return value;
    }

    static int number(JTextField field, String name) {
        try {
            return Integer.parseInt(text(field, name));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(name + " must be a whole number.");
        }
    }

    static String selected(JComboBox<String> box, String name) {
        String value = (String) box.getSelectedItem();
        if (value == null) {
            throw new IllegalArgumentException("Please choose " + name + ".");
        }
        return value;
    }

    // Reloads a drop-down list and keeps the old choice if it is still there
    static void reload(JComboBox<String> box, List<String> items) {
        Object old = box.getSelectedItem();
        box.removeAllItems();
        for (String item : items) {
            box.addItem(item);
        }
        if (old != null) {
            box.setSelectedItem(old);
        }
    }

    // ---- every screen writes its own version of these ----

    abstract void addRecord() throws SQLException;
    abstract void updateRecord() throws SQLException;
    abstract void deleteRecord() throws SQLException;
    abstract void searchRecord() throws SQLException;
    abstract void showAll() throws SQLException;
    abstract void clearForm();

    // Called when the screen is opened; screens with drop-down lists reload them here
    void refresh() throws SQLException {
        showAll();
    }
}
