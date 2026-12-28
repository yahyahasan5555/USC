import javax.swing.*;

public class MainFrame extends JFrame {

    MainFrame() {
        setTitle("Student Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(850, 600);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Students", new StudentPanel());
        tabs.addTab("Departments", new DepartmentPanel());
        tabs.addTab("Courses", new CoursePanel());
        tabs.addTab("Instructors", new InstructorPanel());

        // Reload a screen every time its tab is opened
        tabs.addChangeListener(e -> load(tabs));
        add(tabs); // a JFrame uses BorderLayout, so this fills the center
        load(tabs);
    }

    private void load(JTabbedPane tabs) {
        CrudPanel screen = (CrudPanel) tabs.getSelectedComponent();
        screen.attempt(screen::refresh);
    }
}
