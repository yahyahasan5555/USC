# Student Management System (Java Swing + MS SQL Server)

## Part 1: what you need to do

1. **Create the database.** Open `sql/setup.sql` in SSMS and press Execute. Run it once.
2. **Allow the program to connect** (the usual place people get stuck):
   - In SSMS: right-click the server > Properties > Security > choose **SQL Server and Windows Authentication mode**.
   - Open **SQL Server Configuration Manager** > SQL Server Network Configuration > Protocols > enable **TCP/IP**.
   - In TCP/IP properties > IP Addresses > **IPAll**: clear "TCP Dynamic Ports" and set **TCP Port = 1433**.
   - Restart the SQL Server service.
3. **Get the driver.** Download "Microsoft JDBC Driver for SQL Server" from Microsoft. Inside it, take the `.jar` that matches your Java version (for example `...jre11.jar` for Java 11 or newer).
4. **Create a Java project** in your IDE, copy the files from `src` into it, and add the `.jar` to the project libraries.
5. **Run `LoginFrame`.** Username `admin`, password `admin123`.

## Part 2: how does a form get saved without me writing a query?

There **is** a query. It is written once in the Java code, with `?` where the values will go. The program fills the `?` from the text fields when you press the button.

Example: on the Departments tab you type ID `4`, name `math` and press **Add**. The steps are:

1. **The button notices the click.** `button.addActionListener(...)` says "when clicked, run `addRecord`".
2. **Java reads the boxes.** `name.getText()` returns `"math"`.
3. **Java sends the query and the values.** The Departments screen is the shortest example:

   ```java
   DB.run("insert into departments(d_no, d_name) values (?, ?)",
           number(id, "the department ID"),     // goes into the 1st ?
           text(name, "the name"));             // goes into the 2nd ?
   ```

4. **`DB.run` does the database work** (this technology is called **JDBC**):

   ```java
   Connection con = DriverManager.getConnection(URL, USER, PASSWORD); // open the door
   PreparedStatement st = con.prepareStatement(sql);                  // the query with ?
   st.setObject(1, 4);                                                // fill 1st ?
   st.setObject(2, "math");                                           // fill 2nd ?
   st.executeUpdate();                                                // run it
   ```

5. **SQL Server runs** the insert, exactly as if you had typed it in SSMS.

Reading works the other way. `executeQuery()` returns a `ResultSet` (the result rows), `rs.next()` moves one row at a time, and Java puts each value into the table or text boxes.

| Button | SQL behind it | Java method |
|---|---|---|
| Add | `insert` | `executeUpdate()` |
| Update | `update ... where id = ?` | `executeUpdate()` |
| Delete | `delete ... where id = ?` | `executeUpdate()` |
| Search by ID | `select ... where id = ?` | `executeQuery()` |
| Show All | `select` with `join` | `executeQuery()` |

Why `?` instead of gluing text together: a name like `O'Neil` would break a glued query, and someone could type SQL into a box and damage your data (SQL injection). Your instructor may ask about this.

## Part 3: the files (read them in this order)

| File | What it does |
|---|---|
| `DB.java` | Connects and runs queries |
| `DepartmentPanel.java` | The simplest screen. Start here |
| `CrudPanel.java` | Layout, buttons and messages shared by all four screens |
| `StudentPanel.java` | Students |
| `InstructorPanel.java`, `CoursePanel.java` | Same pattern again |
| `LoginFrame.java` | Login. The program starts here |
| `MainFrame.java` | The window with the four tabs |

**Layouts:** `BorderLayout` (form top, table middle, buttons bottom), `GridLayout` (the forms), `FlowLayout` (the buttons).

**Possibly new to you:** `JTable` (the grid of results), `JComboBox` (drop-down list), `JTabbedPane` (tabs), and `extends CrudPanel` (inheritance, so the buttons are written only once).

**Using it:** to change a record, type its ID, press **Search by ID**, edit the boxes, then press **Update**. Add a department and instructors before the courses that use them.

## Database design (for your ERD later)

- One department has many students, instructors and courses (1:N each).
- One instructor teaches many courses (1:N, optional).
- **GPA** is an attribute of the **student**. Student–department is 1:N, so even if you draw GPA on the relationship, mapping puts it in the `students` table. Drawing it on Student is clearer.
- Students are not linked to courses, because enrollment was not in your list. It would be an M:N relationship (a new table `enrollment(st_id, c_code, grade)`).
- `users` is only for login and has no relationships. Its password is stored as plain text, which is acceptable for a class project but not for a real system.
