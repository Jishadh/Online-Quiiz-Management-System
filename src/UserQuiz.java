import javax.swing.*;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class UserQuiz extends JFrame {
    int qIndex = 0, score = 0, total = 0;
    ResultSet rs;
    JLabel qLabel;
    JRadioButton opt1, opt2, opt3, opt4;
    ButtonGroup group;

    // Maps for category-wise tracking
    Map<String, Integer> categoryCorrect = new HashMap<>();
    Map<String, Integer> categoryTotal = new HashMap<>();

    public UserQuiz() {
        setTitle("Take Quiz");
        setSize(500, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        setLocationRelativeTo(null);

        // Optional icon setup
        java.net.URL iconURL = getClass().getResource("Online-QuizTest-Management-System-Icon.png");
        if (iconURL != null) {
            ImageIcon image = new ImageIcon(iconURL);
            setIconImage(image.getImage());
        } else {
            System.err.println("Icon image not found in the same package as the class!");
        }

        qLabel = new JLabel();
        qLabel.setBounds(20, 20, 450, 30);
        add(qLabel);

        opt1 = new JRadioButton(); opt1.setBounds(20, 70, 200, 25);
        opt2 = new JRadioButton(); opt2.setBounds(20, 100, 200, 25);
        opt3 = new JRadioButton(); opt3.setBounds(20, 130, 200, 25);
        opt4 = new JRadioButton(); opt4.setBounds(20, 160, 200, 25);

        group = new ButtonGroup();
        group.add(opt1); group.add(opt2); group.add(opt3); group.add(opt4);

        add(opt1); add(opt2); add(opt3); add(opt4);

        JButton nextBtn = new JButton("Next");
        nextBtn.setBounds(20, 200, 100, 30);
        add(nextBtn);

        nextBtn.addActionListener(e -> checkAnswer());

        loadQuestions();
        showQuestion();

        setVisible(true);
    }

    private void loadQuestions() {
        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
            rs = st.executeQuery("SELECT * FROM questions");
            rs.last();
            total = rs.getRow();
            rs.beforeFirst();
            rs.next();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❌ Error loading questions: " + e.getMessage());
        }
    }

    private void showQuestion() {
        try {
            qLabel.setText(rs.getString("question"));
            opt1.setText(rs.getString("option1"));
            opt2.setText(rs.getString("option2"));
            opt3.setText(rs.getString("option3"));
            opt4.setText(rs.getString("option4"));
            group.clearSelection();
        } catch (Exception ignored) {}
    }

    private void checkAnswer() {
        try {
            String category = rs.getString("category");
            categoryTotal.put(category, categoryTotal.getOrDefault(category, 0) + 1);

            int correct = rs.getInt("answer");
            int selected = (opt1.isSelected() ? 1 : opt2.isSelected() ? 2 : opt3.isSelected() ? 3 : opt4.isSelected() ? 4 : 0);

            if (selected == correct) {
                score++;
                categoryCorrect.put(category, categoryCorrect.getOrDefault(category, 0) + 1);
            }

            if (rs.next()) {
                showQuestion();
            } else {
                showResult();
                dispose();
            }
        } catch (Exception ignored) {}
    }

    private void showResult() {
        StringBuilder feedback = new StringBuilder();
        feedback.append("Your Score: ").append(score).append("/").append(total).append("\n\n");

        feedback.append("Category-wise Performance:\n");
        for (String cat : categoryTotal.keySet()) {
            int correct = categoryCorrect.getOrDefault(cat, 0);
            int totalQ = categoryTotal.get(cat);
            double percent = (correct * 100.0) / totalQ;
            feedback.append(cat).append(": ").append(String.format("%.1f", percent)).append("%\n");

            if (percent < 50)
                feedback.append("👉 You need improvement in ").append(cat).append(".\n\n");
            else
                feedback.append("✅ Good understanding of ").append(cat).append(".\n\n");
        }

        JOptionPane.showMessageDialog(this, feedback.toString(), "Quiz Feedback", JOptionPane.INFORMATION_MESSAGE);
    }
}
