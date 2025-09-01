import vista.LoginPanel;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame ventana = new JFrame("Mini Home Banking");
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ventana.setSize(700, 400);
            ventana.setLocationRelativeTo(null);
            ventana.add(new LoginPanel(ventana));
            ventana.setVisible(true);
        });
    }
}
