import javax.swing.*;
import java.awt.event.*;

public class MainApp extends JFrame {
    public MainApp() {
        setTitle("Quiz System");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        setLocationRelativeTo(null);

        JButton adminBtn = new JButton("Admin Login");
        adminBtn.setBounds(100, 50, 200, 40);
        add(adminBtn);

        JButton userBtn = new JButton("User Quiz");
        userBtn.setBounds(100, 110, 200, 40);
        add(userBtn);

        JButton exitBtn = new JButton("Exit");
        exitBtn.setBounds(100, 170, 200, 40);
        add(exitBtn);

        // Button actions
        adminBtn.addActionListener(e -> {
            dispose();
            new AdminLogin();
        });

        userBtn.addActionListener(e -> {
            dispose();
            new UserLogin();
        });

        exitBtn.addActionListener(e -> System.exit(0));

        setVisible(true);
    }

    public static void main(String[] args) {
        new MainApp();
    }
}
