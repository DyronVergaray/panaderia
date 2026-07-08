package panaderia.view.utils;

/**
 * ViewUtils.java
 * --------------
 * Clase de utilidades para la interfaz grafica de usuario.
 * Centraliza la creacion de componentes Swing con el estilo visual
 * de la aplicacion (paleta de colores de panaderia: marrones, beige y crema).
 *
 * Provee metodos estaticos para:
 *   - Crear botones con estilos predefinidos (primario, secundario, peligro, exito).
 *   - Crear labels con jerarquia tipografica (titulo, subtitulo, normal).
 *   - Crear campos de texto y contrasena con borde consistente.
 *   - Estilizar JTable con filas alternadas y header de fondo oscuro.
 *     IMPORTANTE: usa un DefaultRenderer propio en el header para que
 *     el Look & Feel del sistema operativo no sobreescriba los colores.
 *   - Crear paneles con el color de fondo de la aplicacion.
 *   - Mostrar dialogos de error, exito y confirmacion.
 */

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class ViewUtils {

    // ── Paleta de colores de la aplicacion ────────────────────────────────────
    public static final Color COLOR_PRIMARIO     = new Color(139, 90, 43);   // marron panaderia
    public static final Color COLOR_SECUNDARIO   = new Color(212, 163, 115); // beige/trigo
    public static final Color COLOR_FONDO        = new Color(252, 248, 240); // crema suave
    public static final Color COLOR_TEXTO        = new Color(50, 30, 10);    // marron oscuro
    public static final Color COLOR_EXITO        = new Color(60, 140, 70);   // verde
    public static final Color COLOR_PELIGRO      = new Color(180, 40, 40);   // rojo
    public static final Color COLOR_ADVERTENCIA  = new Color(200, 140, 0);   // naranja
    public static final Color COLOR_TABLA_HEADER = new Color(60, 35, 10);    // marron muy oscuro para header
    public static final Color COLOR_TABLA_FILA1  = new Color(252, 248, 240); // fila par
    public static final Color COLOR_TABLA_FILA2  = new Color(240, 230, 215); // fila impar

    // ── Fuentes de la aplicacion ──────────────────────────────────────────────
    public static final Font FUENTE_TITULO  = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FUENTE_SUBTIT  = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FUENTE_NORMAL  = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FUENTE_PEQUEÑA = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FUENTE_BOTON   = new Font("Segoe UI", Font.BOLD, 13);

    // ── Botones ───────────────────────────────────────────────────────────────

    /** Boton principal: fondo marron oscuro, texto blanco. Para acciones principales. */
    public static JButton botonPrimario(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(FUENTE_BOTON);
        btn.setBackground(COLOR_PRIMARIO);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 18, 8, 18));
        return btn;
    }

    /** Boton secundario: fondo beige, texto oscuro. Para acciones auxiliares como Editar o Cancelar. */
    public static JButton botonSecundario(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(FUENTE_BOTON);
        btn.setBackground(COLOR_SECUNDARIO);
        btn.setForeground(COLOR_TEXTO);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 18, 8, 18));
        return btn;
    }

    /** Boton de peligro: fondo rojo, texto blanco. Para acciones destructivas como Eliminar o Rechazar. */
    public static JButton botonPeligro(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(FUENTE_BOTON);
        btn.setBackground(COLOR_PELIGRO);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 18, 8, 18));
        return btn;
    }

    /** Boton de exito: fondo verde, texto blanco. Para acciones positivas como Aprobar o Guardar. */
    public static JButton botonExito(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(FUENTE_BOTON);
        btn.setBackground(COLOR_EXITO);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 18, 8, 18));
        return btn;
    }

    // ── Labels ────────────────────────────────────────────────────────────────

    /** Label de titulo: fuente grande y negrita en color primario. */
    public static JLabel labelTitulo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FUENTE_TITULO);
        lbl.setForeground(COLOR_PRIMARIO);
        return lbl;
    }

    /** Label de subtitulo: fuente mediana y negrita en color de texto oscuro. */
    public static JLabel labelSubtitulo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FUENTE_SUBTIT);
        lbl.setForeground(COLOR_TEXTO);
        return lbl;
    }

    /** Label normal: fuente estandar en color de texto oscuro. */
    public static JLabel label(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FUENTE_NORMAL);
        lbl.setForeground(COLOR_TEXTO);
        return lbl;
    }

    // ── Campos de texto ───────────────────────────────────────────────────────

    /** Campo de texto con borde en color secundario y padding interno. */
    public static JTextField campoTexto(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setFont(FUENTE_NORMAL);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_SECUNDARIO),
            new EmptyBorder(4, 8, 4, 8)
        ));
        return tf;
    }

    /** Campo de contrasena con el mismo estilo que campoTexto(). */
    public static JPasswordField campoPassword(int cols) {
        JPasswordField pf = new JPasswordField(cols);
        pf.setFont(FUENTE_NORMAL);
        pf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_SECUNDARIO),
            new EmptyBorder(4, 8, 4, 8)
        ));
        return pf;
    }

    /** Area de texto multilinea con ajuste de palabras activado. */
    public static JTextArea areaTexto(int filas, int cols) {
        JTextArea ta = new JTextArea(filas, cols);
        ta.setFont(FUENTE_NORMAL);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setBorder(new EmptyBorder(6, 8, 6, 8));
        return ta;
    }

    // ── Tabla ─────────────────────────────────────────────────────────────────

    /**
     * Aplica el estilo visual de la aplicacion a una JTable.
     * Caracteristicas:
     *   - Filas alternadas en tonos crema para mejor legibilidad.
     *   - Header con fondo marron muy oscuro y texto blanco.
     *   - El renderer del header se sobreescribe con uno propio para que
     *     el Look & Feel del sistema operativo no cambie los colores.
     *   - Seleccion en color beige con texto oscuro.
     */
    public static void estilizarTabla(JTable tabla) {
        tabla.setFont(FUENTE_NORMAL);
        tabla.setRowHeight(28);
        tabla.setBackground(COLOR_TABLA_FILA1);
        tabla.setSelectionBackground(COLOR_SECUNDARIO);
        tabla.setSelectionForeground(COLOR_TEXTO);
        tabla.setGridColor(new Color(220, 210, 195));
        tabla.setShowGrid(true);
        tabla.setFillsViewportHeight(true);

        // Renderer propio del header para garantizar fondo oscuro independiente del L&F
        JTableHeader header = tabla.getTableHeader();
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        t, val, sel, foc, row, col);
                lbl.setFont(FUENTE_SUBTIT);
                lbl.setBackground(COLOR_TABLA_HEADER); // marron muy oscuro
                lbl.setForeground(Color.WHITE);
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 1, COLOR_SECUNDARIO),
                    new EmptyBorder(4, 8, 4, 8)
                ));
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                return lbl;
            }
        });

        // Renderer de filas con alternancia de colores
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(
                        t, val, sel, foc, row, col);
                if (!sel) {
                    // Filas pares e impares con colores distintos
                    c.setBackground(row % 2 == 0 ? COLOR_TABLA_FILA1 : COLOR_TABLA_FILA2);
                    c.setForeground(COLOR_TEXTO);
                }
                ((JLabel) c).setBorder(new EmptyBorder(0, 8, 0, 8));
                return c;
            }
        });
    }

    // ── Panel ─────────────────────────────────────────────────────────────────

    /** Crea un JPanel con el color de fondo crema de la aplicacion. */
    public static JPanel panelFondo() {
        JPanel p = new JPanel();
        p.setBackground(COLOR_FONDO);
        return p;
    }

    // ── Dialogos de mensajes ──────────────────────────────────────────────────

    /** Muestra un dialogo de error con icono rojo. */
    public static void mostrarError(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /** Muestra un dialogo de exito con icono informativo. */
    public static void mostrarExito(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Exito", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Muestra un dialogo de confirmacion con botones Si/No.
     * @return true si el usuario selecciona "Si"
     */
    public static boolean confirmar(Component padre, String mensaje) {
        return JOptionPane.showConfirmDialog(padre, mensaje, "Confirmar",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    // ── Separador ─────────────────────────────────────────────────────────────

    /** Crea un separador horizontal en color beige para organizar paneles de botones. */
    public static JSeparator separador() {
        JSeparator sep = new JSeparator();
        sep.setForeground(COLOR_SECUNDARIO);
        return sep;
    }
}
