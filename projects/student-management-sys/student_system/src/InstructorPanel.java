import java.sql.SQLException;
import javax.swing.*;

public class InstructorPanel extends CrudPanel {

    private final JTextField id = new JTextField();
    private final JTextField firstName = new JTextField();
    private final JTextField lastName = new JTextField();
    private final JTextField email = new JTextField();
    private final JComboBox<String> department = new JComboBox<>();

    InstructorPanel() {
        addRow("Instructor ID:", id);
        addRow("First name:", firstName);
        addRow("Last name:", lastName);
        addRow("Email:", email);
        addRow("Department:", department);
    }

    void addRecord() throws SQLException {
        DB.run("insert into instructors(i_id, f_name, l_name, email, d_no) "
             + "values (?, ?, ?, ?, (select d_no from departments where d_name = ?))",
                number(id, "the instructor ID"),
                text(firstName, "the first name"),
                text(lastName, "the last name"),
                text(email, "the email"),
                selected(department, "a department"));
        message("Instructor added.");
        clearForm();
        showAll();
    }

    void updateRecord() throws SQLException {
        int rows = DB.run("update instructors set f_name = ?, l_name = ?, email = ?, "
             + "d_no = (select d_no from departments where d_name = ?) where i_id = ?",
                text(firstName, "the first name"),
                text(lastName, "the last name"),
                text(email, "the email"),
                selected(department, "a department"),
                number(id, "the instructor ID"));
        finish(rows, "Instructor updated.");
    }

    void deleteRecord() throws SQLException {
        int rows = DB.run("delete from instructors where i_id = ?",
                number(id, "the instructor ID"));
        finish(rows, "Instructor deleted.");
    }

    void searchRecord() throws SQLException {
        String[] row = DB.findOne("select f_name, l_name, email, d_name "
             + "from instructors inner join departments on instructors.d_no = departments.d_no "
             + "where i_id = ?", number(id, "the instructor ID"));
        if (row == null) {
            message("No instructor with this ID.");
            return;
        }
        firstName.setText(row[0]);
        lastName.setText(row[1]);
        email.setText(row[2]);
        department.setSelectedItem(row[3]);
    }

    void showAll() throws SQLException {
        show("select i_id as ID, f_name + ' ' + l_name as Name, email as Email, "
           + "d_name as Department "
           + "from instructors inner join departments on instructors.d_no = departments.d_no "
           + "order by i_id");
    }

    void clearForm() {
        id.setText("");
        firstName.setText("");
        lastName.setText("");
        email.setText("");
    }

    void refresh() throws SQLException {
        reload(department, DB.list("select d_name from departments order by d_name"));
        showAll();
    }
}
