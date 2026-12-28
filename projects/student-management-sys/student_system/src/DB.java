import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;

// All the database code is here. The screens only give it SQL and values.
public class DB {

    // Change these if your SQL Server setup is different
    static final String URL = "jdbc:sqlserver://localhost:1433;"
            + "databaseName=student_system;encrypt=true;trustServerCertificate=true";
    static final String USER = "javaapp";
    static final String PASSWORD = "Student@123";

    static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Puts each value in the place of one ? (first value -> first ?, and so on)
    private static PreparedStatement prepare(Connection con, String sql, Object[] values)
            throws SQLException {
        PreparedStatement st = con.prepareStatement(sql);
        for (int i = 0; i < values.length; i++) {
            st.setObject(i + 1, values[i]);
        }
        return st;
    }

    // For insert, update and delete. Returns the number of rows that changed.
    static int run(String sql, Object... values) throws SQLException {
        try (Connection con = connect();
             PreparedStatement st = prepare(con, sql, values)) {
            return st.executeUpdate();
        }
    }

    // For select: returns the first row as text, or null if nothing was found
    static String[] findOne(String sql, Object... values) throws SQLException {
        try (Connection con = connect();
             PreparedStatement st = prepare(con, sql, values);
             ResultSet rs = st.executeQuery()) {
            if (!rs.next()) {
                return null;
            }
            String[] row = new String[rs.getMetaData().getColumnCount()];
            for (int i = 0; i < row.length; i++) {
                String value = rs.getString(i + 1);
                row[i] = (value == null) ? "" : value;
            }
            return row;
        }
    }

    // For select: returns the first column of every row (used to fill drop-down lists)
    static List<String> list(String sql) throws SQLException {
        try (Connection con = connect();
             PreparedStatement st = con.prepareStatement(sql);
             ResultSet rs = st.executeQuery()) {
            List<String> items = new ArrayList<>();
            while (rs.next()) {
                items.add(rs.getString(1));
            }
            return items;
        }
    }

    // For select: shows the result in a table. Column titles come from the query.
    static void fillTable(DefaultTableModel model, String sql) throws SQLException {
        try (Connection con = connect();
             PreparedStatement st = con.prepareStatement(sql);
             ResultSet rs = st.executeQuery()) {
            ResultSetMetaData info = rs.getMetaData();
            Object[] titles = new Object[info.getColumnCount()];
            for (int i = 0; i < titles.length; i++) {
                titles[i] = info.getColumnLabel(i + 1);
            }
            model.setRowCount(0);
            model.setColumnIdentifiers(titles);
            while (rs.next()) {
                Object[] row = new Object[titles.length];
                for (int i = 0; i < row.length; i++) {
                    row[i] = rs.getObject(i + 1);
                }
                model.addRow(row);
            }
        }
    }
}
