import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;

// The program starts here
public class LoginFrame extends JFrame {

    private final JTextField username = new JTextField();
    private final JPasswordField password = new JPasswordField();

    LoginFrame() {
        setTitle("Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(2, 2, 5, 5));
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 0, 15));
        form.add(new JLabel("Username:"));
        form.add(username);
        form.add(new JLabel("Password:"));
        form.add(password);

        JPanel buttons = new JPanel(new FlowLayout());
        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> login());
        buttons.add(loginButton);
        getRootPane().setDefaultButton(loginButton); // Enter key = Login

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        setSize(320, 160);
        setLocationRelativeTo(null);
    }

    private void login() {
        try {
            String[] user = DB.findOne(
                    "select username from users where username = ? and password = ?",
                    username.getText().trim(), new String(password.getPassword()));
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Wrong username or password.");
            } else {
                new MainFrame().setVisible(true);
                dispose(); // close the login window
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Cannot reach the database:\n" + ex.getMessage());
        }
    }
}
