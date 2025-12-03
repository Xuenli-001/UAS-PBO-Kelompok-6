package petshop;

import view.FormLogin;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | IllegalAccessException | InstantiationException | UnsupportedLookAndFeelException e) {
            System.out.println("Error Look and Feel: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> {
            JFrame parent = new JFrame();
            parent.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            FormLogin login = new FormLogin(parent, true);
            login.setLocationRelativeTo(null);
            login.setVisible(true);
        });
    }
}