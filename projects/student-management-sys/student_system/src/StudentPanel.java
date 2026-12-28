import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.*;

public class StudentPanel extends CrudPanel {

    private final JTextField id = new JTextField();
    private final JTextField firstName = new JTextField();
    private final JTextField lastName = new JTextField();
    private final JComboBox<String> gender = new JComboBox<>(new String[] {"m", "f"});
    private final JTextField birthDate = new JTextField();
    private final JTextField email = new JTextField();
    private final JComboBox<String> department = new JComboBox<>();
    private final JTextField gpa = new JTextField();

    StudentPanel() {
        addRow("Student ID:", id);
        addRow("First name:", firstName);
        addRow("Last name:", lastName);
        addRow("Gender:", gender);
        addRow("Date of birth (yyyy-mm-dd):", birthDate);
        addRow("Email:", email);
        addRow("Department:", department);
        addRow("GPA (0 - 4, may be empty):", gpa);
    }

    private String date() {
        try {
            return LocalDate.parse(text(birthDate, "the date of birth")).toString();
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Write the date like 2005-03-25.");
        }
    }

    private BigDecimal gpaValue() {
        String value = gpa.getText().trim();
        if (value.isEmpty()) {
            return null;                       // saved as NULL
        }
        try {
            BigDecimal result = new BigDecimal(value);
            if (result.signum() < 0 || result.compareTo(new BigDecimal("4")) > 0) {
                throw new IllegalArgumentException("GPA must be between 0 and 4.");
            }
            return result;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("GPA must be a number.");
        }
    }

    void addRecord() throws SQLException {
        DB.run("insert into students(st_id, f_name, l_name, gender, b_date, email, d_no, gpa) "
             + "values (?, ?, ?, ?, ?, ?, (select d_no from departments where d_name = ?), ?)",
                number(id, "the student ID"),
                text(firstName, "the first name"),
                text(lastName, "the last name"),
                selected(gender, "the gender"),
                date(),
                text(email, "the email"),
                selected(department, "a department"),
                gpaValue());
        message("Student added.");
        clearForm();
        showAll();
    }

    void updateRecord() throws SQLException {
        int rows = DB.run("update students set f_name = ?, l_name = ?, gender = ?, b_date = ?, "
             + "email = ?, d_no = (select d_no from departments where d_name = ?), gpa = ? "
             + "where st_id = ?",
                text(firstName, "the first name"),
                text(lastName, "the last name"),
                selected(gender, "the gender"),
                date(),
                text(email, "the email"),
                selected(department, "a department"),
                gpaValue(),
                number(id, "the student ID"));
        finish(rows, "Student updated.");
    }

    void deleteRecord() throws SQLException {
        int rows = DB.run("delete from students where st_id = ?", number(id, "the student ID"));
        finish(rows, "Student deleted.");
    }

    void searchRecord() throws SQLException {
        String[] row = DB.findOne("select f_name, l_name, gender, b_date, email, d_name, gpa "
             + "from students inner join departments on students.d_no = departments.d_no "
             + "where st_id = ?", number(id, "the student ID"));
        if (row == null) {
            message("No student with this ID.");
            return;
        }
        firstName.setText(row[0]);
        lastName.setText(row[1]);
        gender.setSelectedItem(row[2]);
        birthDate.setText(row[3]);
        email.setText(row[4]);
        department.setSelectedItem(row[5]);
        gpa.setText(row[6]);
    }

    void showAll() throws SQLException {
        show("select st_id as ID, f_name + ' ' + l_name as Name, gender as Gender, "
           + "b_date as BirthDate, email as Email, d_name as Department, gpa as GPA "
           + "from students inner join departments on students.d_no = departments.d_no "
           + "order by st_id");
    }

    void clearForm() {
        id.setText("");
        firstName.setText("");
        lastName.setText("");
        birthDate.setText("");
        email.setText("");
        gpa.setText("");
    }

    void refresh() throws SQLException {
        reload(department, DB.list("select d_name from departments order by d_name"));
        showAll();
    }
}
