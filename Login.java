import javax.swing.*;
import java.awt.*;

public class Login extends JFrame {

    JTextField username;
    JPasswordField password;

    Login() {
        setTitle("Hostel Management System");
        setSize(450, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setBackground(new Color(25, 45, 75));
        panel.setLayout(null);

        JLabel title = new JLabel("HOSTEL MANAGEMENT");
        title.setBounds(75, 30, 300, 35);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        panel.add(title);

        JLabel userLabel = new JLabel("Username");
        userLabel.setBounds(70, 100, 100, 25);
        userLabel.setForeground(Color.WHITE);
        panel.add(userLabel);

        username = new JTextField();
        username.setBounds(170, 100, 180, 30);
        panel.add(username);

        JLabel passLabel = new JLabel("Password");
        passLabel.setBounds(70, 150, 100, 25);
        passLabel.setForeground(Color.WHITE);
        panel.add(passLabel);

        password = new JPasswordField();
        password.setBounds(170, 150, 180, 30);
        panel.add(password);

        JButton login = new JButton("LOGIN");
        login.setBounds(150, 220, 130, 35);
        login.setBackground(new Color(40, 180, 130));
        login.setForeground(Color.WHITE);
        panel.add(login);

        login.addActionListener(e -> {
            String u = username.getText();
            String p = new String(password.getPassword());

            if (u.equals("admin") && p.equals("admin123")) {
                JOptionPane.showMessageDialog(this, "Login Successful!");
                dispose();
                new Dashboard();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Username or Password!");
            }
        });

        add(panel);
        setVisible(true);
    }

    public static void main(String[] args) {
        new Login();
    }
}
//javac -cp ".;..\lib\mysql-connector-j-26.10.0.jar" *.java
//java -cp ".;..\lib\mysql-connector-j-26.10.0.jar" Login