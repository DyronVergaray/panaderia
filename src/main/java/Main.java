package panaderia;

import panaderia.view.LoginFrame;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        // Usar el Look & Feel del sistema operativo
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Lanzar en el Event Dispatch Thread
        SwingUtilities.invokeLater(LoginFrame::new);
    }
}
