import javax.swing.*;

public class MainApp {
    public static void main(String[] args) {
        String[] options = {"Admin Login", "User Quiz", "Exit"};

        int choice = JOptionPane.showOptionDialog(null, "Choose Mode", "Quiz System",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                null, options, options[0]);

        if (choice == 0) {
            new AdminLogin();   // open Admin Login window
        } else if (choice == 1) {
            new UserQuiz();     // open Quiz window
        } else {
            System.exit(0);     // exit program
        }
    }
}
