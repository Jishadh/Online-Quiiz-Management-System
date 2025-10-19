import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class AdminLogin extends JFrame {
    JTextField userField;
    JPasswordField passField;

    public AdminLogin() {
        setTitle("Admin Login");
        setSize(500, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(159, 159, 159));

        URL iconURL = getClass().getResource("Online-QuizTest-Management-System-Admin-Icon.png");
        if (iconURL != null) {
            ImageIcon image = new ImageIcon(iconURL);
            setIconImage(image.getImage());
        }

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(135, 145, 85, 30);
        userLabel.setForeground(Color.white);
        add(userLabel);

        userField = new JTextField();
        userField.setBounds(200, 150, 150, 25);
        userField.setBackground(new Color(0xb3c1c7));
        add(userField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(135, 175, 85, 30);
        passLabel.setForeground(Color.white);
        add(passLabel);

        passField = new JPasswordField();
        passField.setBounds(200, 180, 150, 25);
        passField.setBackground(new Color(0xb3c1c7));
        add(passField);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(225, 220, 80, 30);
        loginBtn.setBackground(new Color(0xfae291));
        add(loginBtn);

        JButton backBtn = new JButton("Back");
        backBtn.setBounds(225, 250, 80, 30);
        backBtn.setBackground(new Color(0xfae291));
        add(backBtn);

        backBtn.addActionListener(e -> {
            dispose();
            new MainApp();
        });

        loginBtn.addActionListener(e -> {
            String user = userField.getText();
            String pass = new String(passField.getPassword());
            if (user.equals("admin") && pass.equals("admin123")) {
                dispose();
                new AdminPanel();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Credentials");
            }
        });

        setVisible(true);
    }
}
