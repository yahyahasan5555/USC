import java.sql.SQLException;
import java.util.List;
import javax.swing.*;

public class CoursePanel extends CrudPanel {

    private static final String NONE = "(none)";

    private final JTextField code = new JTextField();
    private final JTextField name = new JTextField();
    private final JTextField hours = new JTextField();
    private final JComboBox<String> department = new JComboBox<>();
    private final JComboBox<String> instructor = new JComboBox<>(); // shows "id - name"

    CoursePanel() {
        addRow("Course code (ID):", code);
        addRow("Course name:", name);
        addRow("Credit hours (1 - 6):", hours);
        addRow("Department:", department);
        addRow("Instructor:", instructor);
    }

    // Takes the ID from "5 - Ahmed Ali"
    private Integer instructorId() {
        String choice = selected(instructor, "an instructor");
        if (choice.equals(NONE)) {
            return null;
        }
        return Integer.valueOf(choice.split(" - ")[0]);
    }

    void addRecord() throws SQLException {
        DB.run("insert into courses(c_code, c_name, credit_hours, d_no, i_id) "
             + "values (?, ?, ?, (select d_no from departments where d_name = ?), ?)",
                text(code, "the course code"),
                text(name, "the course name"),
                number(hours, "credit hours"),
                selected(department, "a department"),
                instructorId());
        message("Course added.");
        clearForm();
        showAll();
    }

    void updateRecord() throws SQLException {
        int rows = DB.run("update courses set c_name = ?, credit_hours = ?, "
             + "d_no = (select d_no from departments where d_name = ?), i_id = ? "
             + "where c_code = ?",
                text(name, "the course name"),
                number(hours, "credit hours"),
                selected(department, "a department"),
                instructorId(),
                text(code, "the course code"));
        finish(rows, "Course updated.");
    }

    void deleteRecord() throws SQLException {
        int rows = DB.run("delete from courses where c_code = ?", text(code, "the course code"));
        finish(rows, "Course deleted.");
    }

    void searchRecord() throws SQLException {
        String[] row = DB.findOne("select c_name, credit_hours, d_name, i_id "
             + "from courses inner join departments on courses.d_no = departments.d_no "
             + "where c_code = ?", text(code, "the course code"));
        if (row == null) {
            message("No course with this code.");
            return;
        }
        name.setText(row[0]);
        hours.setText(row[1]);
        department.setSelectedItem(row[2]);
        instructor.setSelectedItem(NONE);
        for (int i = 0; i < instructor.getItemCount(); i++) {
            if (instructor.getItemAt(i).startsWith(row[3] + " - ")) {
                instructor.setSelectedIndex(i);
            }
        }
    }

    void showAll() throws SQLException {
        // left join: courses with no instructor still appear
        show("select c_code as Code, c_name as Course, credit_hours as Hours, "
           + "d_name as Department, f_name + ' ' + l_name as Instructor "
           + "from courses inner join departments on courses.d_no = departments.d_no "
           + "left join instructors on courses.i_id = instructors.i_id "
           + "order by c_code");
    }

    void clearForm() {
        code.setText("");
        name.setText("");
        hours.setText("");
    }

    void refresh() throws SQLException {
        reload(department, DB.list("select d_name from departments order by d_name"));
        List<String> people = DB.list(
                "select cast(i_id as varchar(10)) + ' - ' + f_name + ' ' + l_name "
              + "from instructors order by i_id");
        people.add(0, NONE);
        reload(instructor, people);
        showAll();
    }
}
