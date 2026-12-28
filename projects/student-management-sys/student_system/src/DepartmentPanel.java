import java.sql.SQLException;
import javax.swing.*;

public class DepartmentPanel extends CrudPanel {

    private final JTextField id = new JTextField();
    private final JTextField name = new JTextField();

    DepartmentPanel() {
        addRow("Department ID:", id);
        addRow("Department name:", name);
    }

    void addRecord() throws SQLException {
        DB.run("insert into departments(d_no, d_name) values (?, ?)",
                number(id, "the department ID"), text(name, "the name"));
        message("Department added.");
        clearForm();
        showAll();
    }

    void updateRecord() throws SQLException {
        int rows = DB.run("update departments set d_name = ? where d_no = ?",
                text(name, "the name"), number(id, "the department ID"));
        finish(rows, "Department updated.");
    }

    void deleteRecord() throws SQLException {
        int rows = DB.run("delete from departments where d_no = ?",
                number(id, "the department ID"));
        finish(rows, "Department deleted.");
    }

    void searchRecord() throws SQLException {
        String[] row = DB.findOne("select d_name from departments where d_no = ?",
                number(id, "the department ID"));
        if (row == null) {
            message("No department with this ID.");
            return;
        }
        name.setText(row[0]);
    }

    void showAll() throws SQLException {
        show("select departments.d_no as ID, d_name as Name, count(st_id) as Students "
           + "from departments left join students on departments.d_no = students.d_no "
           + "group by departments.d_no, d_name "
           + "order by departments.d_no");
    }

    void clearForm() {
        id.setText("");
        name.setText("");
    }
}
