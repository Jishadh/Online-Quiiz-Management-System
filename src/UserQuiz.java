import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import java.util.List;

public class UserQuiz extends JFrame {
    private String userName;
    private ArrayList<Question> questions = new ArrayList<>();
    private int currentQuestionIndex = 0;
    private int score = 0;

    private JLabel questionLabel;
    private JRadioButton[] optionButtons;
    private ButtonGroup optionsGroup;
    private JButton nextBtn, prevBtn, submitBtn;

    // For category-wise tracking
    Map<String, Integer> categoryCorrect = new HashMap<>();
    Map<String, Integer> categoryTotal = new HashMap<>();
    Map<String, List<String>> categoryFeedback = new HashMap<>();

    public UserQuiz(String username) {
        this.userName = username;

        setTitle("Quiz - User: " + username);
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(230, 230, 230));

        // Question label
        questionLabel = new JLabel("Question will appear here");
        questionLabel.setBounds(50, 40, 500, 30);
        questionLabel.setFont(new Font("Arial", Font.BOLD, 16));
        add(questionLabel);

        // Option buttons
        optionsGroup = new ButtonGroup();
        optionButtons = new JRadioButton[4];

        int y = 100;
        for (int i = 0; i < 4; i++) {
            optionButtons[i] = new JRadioButton();
            optionButtons[i].setBounds(80, y, 400, 25);
            optionButtons[i].setBackground(new Color(230, 230, 230));
            optionsGroup.add(optionButtons[i]);
            add(optionButtons[i]);
            y += 40;
        }

        // Buttons
        prevBtn = new JButton("Previous");
        prevBtn.setBounds(100, 300, 100, 30);
        add(prevBtn);

        nextBtn = new JButton("Next");
        nextBtn.setBounds(240, 300, 100, 30);
        add(nextBtn);

        submitBtn = new JButton("Submit");
        submitBtn.setBounds(380, 300, 100, 30);
        add(submitBtn);

        prevBtn.addActionListener(e -> showPreviousQuestion());
        nextBtn.addActionListener(e -> showNextQuestion());
        submitBtn.addActionListener(e -> showResult());

        // Load questions
        loadQuestionsFromDB();
        loadQuestion(0);

        setVisible(true);
    }

    // ✅ Load all questions from database
    private void loadQuestionsFromDB() {
        try (Connection con = DBConnection.getConnection()) {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM questions ORDER BY category");

            while (rs.next()) {
                String qText = rs.getString("question");
                String[] options = {
                        rs.getString("option1"),
                        rs.getString("option2"),
                        rs.getString("option3"),
                        rs.getString("option4")
                };
                String answer = rs.getString("answer");
                String category = rs.getString("category");
                questions.add(new Question(qText, options, answer, category));
            }

            if (questions.isEmpty()) {
                JOptionPane.showMessageDialog(this, "⚠️ No questions found!");
                dispose();
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading questions: " + e.getMessage());
        }
    }

    // ✅ Display question
    private void loadQuestion(int index) {
        if (index >= 0 && index < questions.size()) {
            Question q = questions.get(index);
            questionLabel.setText("Q" + (index + 1) + ": " + q.getQuestionText());
            optionsGroup.clearSelection();

            for (int i = 0; i < optionButtons.length; i++) {
                optionButtons[i].setText(q.getOptions()[i]);

                // Restore selected answer if exists
                if (q.getSelectedAnswer() != null && q.getSelectedAnswer().equals(q.getOptions()[i])) {
                    optionButtons[i].setSelected(true);
                }
            }

            prevBtn.setEnabled(index > 0);
            nextBtn.setEnabled(index < questions.size() - 1);
        }
    }

    // ✅ Go to next question
    private void showNextQuestion() {
        saveUserAnswer();
        if (currentQuestionIndex < questions.size() - 1) {
            currentQuestionIndex++;
            loadQuestion(currentQuestionIndex);
        }
    }

    // ✅ Go to previous question
    private void showPreviousQuestion() {
        saveUserAnswer();
        if (currentQuestionIndex > 0) {
            currentQuestionIndex--;
            loadQuestion(currentQuestionIndex);
        } else {
            JOptionPane.showMessageDialog(this, "You are at the first question!");
        }
    }

    // ✅ Save selected answer
    private void saveUserAnswer() {
        for (JRadioButton rb : optionButtons) {
            if (rb.isSelected()) {
                questions.get(currentQuestionIndex).setSelectedAnswer(rb.getText());
                break;
            }
        }
    }

    // ✅ Final result
    private void showResult() {
        saveUserAnswer();

        for (Question q : questions) {
            categoryTotal.put(q.getCategory(), categoryTotal.getOrDefault(q.getCategory(), 0) + 1);

            if (q.getSelectedAnswer() != null && q.getSelectedAnswer().equals(q.getAnswer())) {
                score++;
                categoryCorrect.put(q.getCategory(), categoryCorrect.getOrDefault(q.getCategory(), 0) + 1);
            } else {
                categoryFeedback.computeIfAbsent(q.getCategory(), k -> new ArrayList<>())
                        .add("❌ Q: " + q.getQuestionText() + " → Correct: " + q.getAnswer());
            }
        }

        int total = questions.size();

        StringBuilder feedback = new StringBuilder();
        feedback.append("Your Score: ").append(score).append("/").append(total).append("\n\n");
        feedback.append("Category-wise Performance:\n\n");

        for (String cat : categoryTotal.keySet()) {
            int correct = categoryCorrect.getOrDefault(cat, 0);
            int totalQ = categoryTotal.get(cat);
            double percent = (correct * 100.0) / totalQ;

            feedback.append(cat).append(": ").append(String.format("%.1f", percent)).append("%\n");

            if (percent < 50)
                feedback.append("👉 You need improvement in ").append(cat).append(".\n\n");
            else
                feedback.append("✅ Good understanding of ").append(cat).append(".\n\n");

            List<String> qList = categoryFeedback.get(cat);
            if (qList != null) {
                for (String q : qList) feedback.append(q).append("\n");
                feedback.append("\n");
            }
        }

        saveResultToDatabase(feedback.toString());

        // Show in scrollable window
        JTextArea textArea = new JTextArea(feedback.toString());
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 400));

        // Buttons for actions
        Object[] options = {"Take Again", "Back to Login", "Close"};
        int choice = JOptionPane.showOptionDialog(this, scrollPane, "Quiz Feedback",
                JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.INFORMATION_MESSAGE,
                null, options, options[0]);

        if (choice == 0) {
            dispose();
            new UserQuiz(userName);
        } else if (choice == 1) {
            dispose();
            new UserLogin();
        } else {
            dispose();
        }
    }

    // ✅ Save result to DB
    private void saveResultToDatabase(String feedback) {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT INTO quiz_results (username, total_score, total_questions, category_feedback, date_time) VALUES (?, ?, ?, ?, NOW())";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, userName);
            ps.setInt(2, score);
            ps.setInt(3, questions.size());
            ps.setString(4, feedback);
            ps.executeUpdate();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error saving result: " + e.getMessage());
        }
    }
}

// ✅ Helper class for Question
class Question {
    private String questionText;
    private String[] options;
    private String answer;
    private String selectedAnswer;
    private String category;

    public Question(String questionText, String[] options, String answer, String category) {
        this.questionText = questionText;
        this.options = options;
        this.answer = answer;
        this.category = category;
    }

    public String getQuestionText() { return questionText; }
    public String[] getOptions() { return options; }
    public String getAnswer() { return answer; }
    public String getSelectedAnswer() { return selectedAnswer; }
    public String getCategory() { return category; }
    public void setSelectedAnswer(String selectedAnswer) { this.selectedAnswer = selectedAnswer; }
}
