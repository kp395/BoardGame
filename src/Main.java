import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Connect Four");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new GamePanel());
            frame.pack();
            frame.setMinimumSize(new java.awt.Dimension(420, 550));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
