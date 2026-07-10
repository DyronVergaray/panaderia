package panaderia;

/**
 * Main.java
 * ---------
 * Punto de entrada de la aplicación de Gestión de Panadería.
 * Se encarga de:
 *   1. Aplicar el Look & Feel del sistema operativo para que la interfaz
 *      gráfica se vea nativa.
 *   2. Verificar si el servidor Node.js (puerto 3000) y el panel local de
 *      ngrok (puerto 4040) ya estan corriendo; si no lo estan, los inicia
 *      cada uno en su propia ventana de CMD elevada. Si ya estaban
 *      corriendo (por ejemplo porque el programa se volvio a abrir sin
 *      cerrar esas ventanas), no los vuelve a lanzar.
 *   3. Lanzar la ventana de inicio de sesión (LoginFrame) dentro del
 *      Event Dispatch Thread de Swing, garantizando la seguridad de
 *      hilos de la interfaz gráfica.
 */

import panaderia.view.LoginFrame;
import javax.swing.*;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

public class Main {

    // Rutas absolutas de los scripts que abren Node.js y ngrok con permisos de administrador
    private static final String RUTA_NODE_BAT  = "C:\\Windows\\System32\\api-formulario\\iniciar_node.bat";
    private static final String RUTA_NGROK_BAT = "C:\\Windows\\System32\\api-formulario\\iniciar_ngrok.bat";

    // Puertos donde escuchan Node.js (API del formulario) y el panel local de ngrok
    private static final int PUERTO_NODE  = 3000;
    private static final int PUERTO_NGROK = 4040; // panel de inspeccion local que expone ngrok

    // Tiempo maximo de espera al intentar conectar a un puerto, en milisegundos
    private static final int TIMEOUT_CONEXION_MS = 300;

    public static void main(String[] args) {
        // Aplicar el Look & Feel del sistema operativo (Windows, macOS, Linux)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Iniciar el servidor Node.js y el tunel de ngrok, solo si no estan ya corriendo
        iniciarApis();

        // Lanzar la ventana de login en el hilo de eventos de Swing (EDT)
        SwingUtilities.invokeLater(LoginFrame::new);
    }

    /**
     * Revisa cada servicio por separado (Node.js y ngrok) y solo lanza el
     * script correspondiente si su puerto todavia no responde. Evita abrir
     * ventanas de CMD duplicadas (y pedir permisos de administrador de mas)
     * cuando ya estan corriendo de una ejecucion anterior del programa.
     */
    private static void iniciarApis() {
        if (puertoEnUso(PUERTO_NODE)) {
            System.out.println("Node.js ya esta corriendo en el puerto " + PUERTO_NODE + ", no se vuelve a iniciar.");
        } else {
            lanzarScript(RUTA_NODE_BAT);
        }

        if (puertoEnUso(PUERTO_NGROK)) {
            System.out.println("ngrok ya esta corriendo (panel en " + PUERTO_NGROK + "), no se vuelve a iniciar.");
        } else {
            lanzarScript(RUTA_NGROK_BAT);
        }
    }

    /** Ejecuta un script .bat en una ventana nueva (el .bat se encarga de pedir permisos de administrador). */
    private static void lanzarScript(String rutaScript) {
        try {
            new ProcessBuilder("cmd", "/c", "start", "", rutaScript).start();
        } catch (Exception e) {
            System.err.println("No se pudo iniciar " + rutaScript + ": " + e.getMessage());
        }
    }

    /**
     * Verifica si algo ya esta escuchando en localhost:puerto, intentando
     * abrir una conexion corta. Si la conexion se establece, el servicio
     * ya esta corriendo; si falla (timeout o conexion rechazada), no lo esta.
     */
    private static boolean puertoEnUso(int puerto) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress("localhost", puerto), TIMEOUT_CONEXION_MS);
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
