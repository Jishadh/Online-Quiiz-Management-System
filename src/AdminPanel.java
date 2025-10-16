import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AdminPanel extends JFrame {
    JTextField qField, o1, o2, o3, o4, ans, categoryField;

    public AdminPanel() {
        setTitle("Admin Panel");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(159, 159, 159));

        JLabel qLabel = new JLabel("Question:");
        qLabel.setBounds(28, 18, 80, 25);
        add(qLabel);

        qField = new JTextField();
        qField.setBounds(100, 20, 350, 25);
        add(qField);

        JLabel o1Label = new JLabel("Option 1:");
        o1Label.setBounds(28, 58, 80, 25);
        add(o1Label);
        JLabel o2abel = new JLabel("Option 2:");
        o2abel.setBounds(28, 88, 80, 25);
        add(o2abel);
        JLabel o3abel = new JLabel("Option 3:");
        o3abel.setBounds(28, 118, 80, 25);
        add(o3abel);
        JLabel o4abel = new JLabel("Option 4:");
        o4abel.setBounds(28, 148, 80, 25);
        add(o4abel);

        JLabel CrAlabel = new JLabel("Correct (1-4):");
        CrAlabel.setBounds(20, 178, 80, 25);
        add(CrAlabel);

        JLabel Clabel = new JLabel("Category");
        Clabel.setBounds(28, 208, 80, 25);
        add(Clabel);

        o1 = new JTextField();
        o1.setBounds(100, 60, 150, 25); add(o1);
        o2 = new JTextField();
        o2.setBounds(100, 90, 150, 25); add(o2);
        o3 = new JTextField();
        o3.setBounds(100, 120, 150, 25); add(o3);
        o4 = new JTextField();
        o4.setBounds(100, 150, 150, 25); add(o4);

        ans = new JTextField();
        ans.setBounds(100, 180, 150, 25); add(ans);

        categoryField = new JTextField();
        categoryField.setBounds(100, 210, 150, 25);
        add(categoryField);

        JButton addBtn = new JButton("Add Question");
        addBtn.setBounds(100, 250, 150, 30);
        add(addBtn);

        JButton viewBtn = new JButton("View Questions");
        viewBtn.setBounds(270, 250, 150, 30);
        add(viewBtn);

        JButton deleteBtn = new JButton("Delete Question");
        deleteBtn.setBounds(100, 290, 150, 30);
        add(deleteBtn);

        JButton updateBtn = new JButton("Update Question");
        updateBtn.setBounds(270, 290, 150, 30);
        add(updateBtn);

        addBtn.addActionListener(e -> addQuestion());
        viewBtn.addActionListener(e -> viewQuestions());
        deleteBtn.addActionListener(e -> deleteQuestion());
        updateBtn.addActionListener(e -> updateQuestion());

        setVisible(true);
    }

    private void addQuestion() {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT INTO questions (question, option1, option2, option3, option4, answer, category) VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, qField.getText());
            ps.setString(2, o1.getText());
            ps.setString(3, o2.getText());
            ps.setString(4, o3.getText());
            ps.setString(5, o4.getText());
            ps.setInt(6, Integer.parseInt(ans.getText()));
            ps.setString(7, categoryField.getText());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "✅ Question Added!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❌ Error: " + e.getMessage());
        }
    }

    private void viewQuestions() {
        try (Connection con = DBConnection.getConnection()) {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM questions");
            StringBuilder sb = new StringBuilder();
            while (rs.next()) {
                sb.append(rs.getInt("id")).append(". ")
                        .append(rs.getString("question")).append("\n");
            }
            JOptionPane.showMessageDialog(this, sb.toString(), "Questions", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❌ Error: " + e.getMessage());
        }
    }

    private void deleteQuestion() {
        String idStr = JOptionPane.showInputDialog(this, "Enter Question ID to delete:");
        if (idStr == null || idStr.trim().isEmpty()) return;

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                JOptionPane.showMessageDialog(this, "❌ Database not connected!");
                return;
            }

            int qid = Integer.parseInt(idStr);
            String sql = "DELETE FROM questions WHERE id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, qid);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "✅ Question Deleted Successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "⚠️ No Question Found with ID " + qid);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "⚠️ Please enter a valid numeric ID!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❌ Error: " + e.getMessage());
        }
    }
    private void updateQuestion() {
        String idStr = JOptionPane.showInputDialog(this, "Enter Question ID to update:");
        if (idStr == null || idStr.trim().isEmpty()) return;

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                JOptionPane.showMessageDialog(this, "❌ Database not connected!");
                return;
            }

            int qid = Integer.parseInt(idStr);

            // Fetch existing question
            String fetchSql = "SELECT * FROM questions WHERE id = ?";
            PreparedStatement fetchPs = con.prepareStatement(fetchSql);
            fetchPs.setInt(1, qid);
            ResultSet rs = fetchPs.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(this, "⚠️ No Question Found with ID " + qid);
                return;
            }

            // Ask admin for new values (showing current as default)
            String newQ = JOptionPane.showInputDialog(this, "Edit Question:", rs.getString("question"));
            String newO1 = JOptionPane.showInputDialog(this, "Edit Option 1:", rs.getString("option1"));
            String newO2 = JOptionPane.showInputDialog(this, "Edit Option 2:", rs.getString("option2"));
            String newO3 = JOptionPane.showInputDialog(this, "Edit Option 3:", rs.getString("option3"));
            String newO4 = JOptionPane.showInputDialog(this, "Edit Option 4:", rs.getString("option4"));
            String newAnsStr = JOptionPane.showInputDialog(this, "Correct Answer (1-4):", rs.getInt("answer"));
            String newCategory = JOptionPane.showInputDialog(this, "Category:", rs.getString("category"));

            int newAns;
            try {
                newAns = Integer.parseInt(newAnsStr);
                if (newAns < 1 || newAns > 4) {
                    JOptionPane.showMessageDialog(this, "⚠️ Answer must be between 1 and 4!");
                    return;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "⚠️ Invalid Answer Format!");
                return;
            }

            // Update query
            String updateSql = "UPDATE questions SET question=?, option1=?, option2=?, option3=?, option4=?, category=?, answer=? WHERE id=?";
            PreparedStatement ps = con.prepareStatement(updateSql);
            ps.setString(1, newQ);
            ps.setString(2, newO1);
            ps.setString(3, newO2);
            ps.setString(4, newO3);
            ps.setString(5, newO4);
            ps.setString(6, newCategory);
            ps.setInt(7, newAns);
            ps.setInt(8, qid);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "✅ Question Updated Successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "⚠️ Update Failed!");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❌ Error: " + e.getMessage());
        }
    }

}
