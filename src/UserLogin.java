import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class UserLogin extends JFrame {
    JTextField userField, phoneField;
    JPasswordField passField;

    public UserLogin() {
        setTitle("User Login");
        setSize(400, 380);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(180, 180, 180));

        JLabel title = new JLabel("User Login", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setBounds(0, 30, 400, 30);
        add(title);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(70, 90, 100, 25);
        add(userLabel);

        userField = new JTextField();
        userField.setBounds(170, 90, 150, 25);
        add(userField);

        JLabel phoneLabel = new JLabel("Phone:");
        phoneLabel.setBounds(70, 130, 100, 25);
        add(phoneLabel);

        phoneField = new JTextField();
        phoneField.setBounds(170, 130, 150, 25);
        add(phoneField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(70, 170, 100, 25);
        add(passLabel);

        passField = new JPasswordField();
        passField.setBounds(170, 170, 150, 25);
        add(passField);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(40, 220, 100, 30);
        add(loginBtn);

        JButton registerBtn = new JButton("Register");
        registerBtn.setBounds(150, 220, 100, 30);
        add(registerBtn);

        JButton viewResultsBtn = new JButton("View My Results");
        viewResultsBtn.setBounds(260, 220, 120, 30);
        add(viewResultsBtn);

        JButton backBtn = new JButton("Back");
        backBtn.setBounds(140, 270, 100, 30);
        add(backBtn);

        backBtn.addActionListener(e -> {
            dispose();
            new MainApp();
        });
        loginBtn.addActionListener(e -> loginUser());
        registerBtn.addActionListener(e -> registerUser());
        viewResultsBtn.addActionListener(e -> viewUserResults());

        setVisible(true);
    }

    private void loginUser() {
        String username = userField.getText().trim();
        String phone = phoneField.getText().trim();
        String password = new String(passField.getPassword());

        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT * FROM users WHERE username=? AND phone=? AND password=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, phone);
            ps.setString(3, password);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "✅ Login successful! Welcome " + username);
                dispose();
                new UserQuiz(username); // Pass username to quiz
            } else {
                JOptionPane.showMessageDialog(this, "❌ Invalid credentials!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void registerUser() {
        String username = userField.getText().trim();
        String phone = phoneField.getText().trim();
        String password = new String(passField.getPassword());

        if (username.isEmpty() || phone.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Please fill all fields!");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT INTO users (username, phone, password) VALUES (?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, phone);
            ps.setString(3, password);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "✅ Registration Successful! You can now log in.");
        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(this, "⚠️ Username already exists. Choose another one!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❌ Error: " + e.getMessage());
        }
    }

    // ✅ New method to view user's own results
    private void viewUserResults() {
        String username = userField.getText().trim();
        String phone = phoneField.getText().trim();
        String password = new String(passField.getPassword());

        if (username.isEmpty() || phone.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Please fill all fields!");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            // Verify credentials
            String verifySql = "SELECT * FROM users WHERE username=? AND phone=? AND password=?";
            PreparedStatement verifyPs = con.prepareStatement(verifySql);
            verifyPs.setString(1, username);
            verifyPs.setString(2, phone);
            verifyPs.setString(3, password);
            ResultSet verifyRs = verifyPs.executeQuery();

            if (!verifyRs.next()) {
                JOptionPane.showMessageDialog(this, "❌ Invalid credentials!");
                return;
            }

            // Fetch user’s quiz results
            String sql = "SELECT * FROM quiz_results WHERE username=? ORDER BY date_time DESC";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            StringBuilder sb = new StringBuilder("<html><body>");
            int resultCount = 1;
            boolean hasResults = false;

            while (rs.next()) {
                hasResults = true;
                sb.append("<b>Result ").append(resultCount).append(":</b><br>");
                sb.append("<b>Score: ").append(rs.getInt("total_score")).append("/")
                        .append(rs.getInt("total_questions")).append("</b><br>");
                sb.append(rs.getString("category_feedback").replace("\n", "<br>"));
                sb.append("<br>Date: ").append(rs.getTimestamp("date_time")).append("<br><br>");
                resultCount++;
            }

            if (!hasResults) {
                JOptionPane.showMessageDialog(this, "No results found for this user!");
                return;
            }

            sb.append("</body></html>");

            // Scrollable HTML display
            JEditorPane pane = new JEditorPane("text/html", sb.toString());
            pane.setEditable(false);
            JScrollPane scroll = new JScrollPane(pane);
            scroll.setPreferredSize(new Dimension(600, 400));

            JOptionPane.showMessageDialog(this, scroll, "My Quiz Results", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❌ Error: " + e.getMessage());
        }
    }
}
