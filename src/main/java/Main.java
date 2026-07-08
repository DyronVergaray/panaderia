package panaderia;

/**
 * Main.java
 * ---------
 * Punto de entrada de la aplicación de Gestión de Panadería.
 * Se encarga de aplicar el Look & Feel del sistema operativo para
 * que la interfaz gráfica se vea nativa, y luego lanza la ventana
 * de inicio de sesión (LoginFrame) dentro del Event Dispatch Thread
 * de Swing, garantizando la seguridad de hilos de la interfaz gráfica.
 */

import panaderia.view.LoginFrame;
import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        // Aplicar el Look & Feel del sistema operativo (Windows, macOS, Linux)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Lanzar la ventana de login en el hilo de eventos de Swing (EDT)
        SwingUtilities.invokeLater(LoginFrame::new);
    }
}
