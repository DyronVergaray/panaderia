package panaderia.view.utils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class ViewUtils {

    // ── Paleta de colores ─────────────────────────────────────────────────────
    public static final Color COLOR_PRIMARIO     = new Color(139, 90, 43);
    public static final Color COLOR_SECUNDARIO   = new Color(212, 163, 115);
    public static final Color COLOR_FONDO        = new Color(252, 248, 240);
    public static final Color COLOR_TEXTO        = new Color(50, 30, 10);
    public static final Color COLOR_EXITO        = new Color(60, 140, 70);
    public static final Color COLOR_PELIGRO      = new Color(180, 40, 40);
    public static final Color COLOR_ADVERTENCIA  = new Color(200, 140, 0);
    public static final Color COLOR_TABLA_HEADER = new Color(60, 35, 10);   // marrón muy oscuro
    public static final Color COLOR_TABLA_FILA1  = new Color(252, 248, 240);
    public static final Color COLOR_TABLA_FILA2  = new Color(240, 230, 215);

    // ── Fuentes ───────────────────────────────────────────────────────────────
    public static final Font FUENTE_TITULO  = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FUENTE_SUBTIT  = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FUENTE_NORMAL  = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FUENTE_PEQUEÑA = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FUENTE_BOTON   = new Font("Segoe UI", Font.BOLD, 13);

    // ── Botones ───────────────────────────────────────────────────────────────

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

    public static JLabel labelTitulo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FUENTE_TITULO);
        lbl.setForeground(COLOR_PRIMARIO);
        return lbl;
    }

    public static JLabel labelSubtitulo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FUENTE_SUBTIT);
        lbl.setForeground(COLOR_TEXTO);
        return lbl;
    }

    public static JLabel label(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FUENTE_NORMAL);
        lbl.setForeground(COLOR_TEXTO);
        return lbl;
    }

    // ── Campos de texto ───────────────────────────────────────────────────────

    public static JTextField campoTexto(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setFont(FUENTE_NORMAL);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_SECUNDARIO),
            new EmptyBorder(4, 8, 4, 8)
        ));
        return tf;
    }

    public static JPasswordField campoPassword(int cols) {
        JPasswordField pf = new JPasswordField(cols);
        pf.setFont(FUENTE_NORMAL);
        pf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_SECUNDARIO),
            new EmptyBorder(4, 8, 4, 8)
        ));
        return pf;
    }

    public static JTextArea areaTexto(int filas, int cols) {
        JTextArea ta = new JTextArea(filas, cols);
        ta.setFont(FUENTE_NORMAL);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setBorder(new EmptyBorder(6, 8, 6, 8));
        return ta;
    }

    // ── Tabla ─────────────────────────────────────────────────────────────────

    public static void estilizarTabla(JTable tabla) {
        tabla.setFont(FUENTE_NORMAL);
        tabla.setRowHeight(28);
        tabla.setBackground(COLOR_TABLA_FILA1);
        tabla.setSelectionBackground(COLOR_SECUNDARIO);
        tabla.setSelectionForeground(COLOR_TEXTO);
        tabla.setGridColor(new Color(220, 210, 195));
        tabla.setShowGrid(true);
        tabla.setFillsViewportHeight(true);

        // Renderer propio del header para que el L&F no lo sobreescriba
        JTableHeader header = tabla.getTableHeader();
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        t, val, sel, foc, row, col);
                lbl.setFont(FUENTE_SUBTIT);
                lbl.setBackground(COLOR_TABLA_HEADER);  // marrón muy oscuro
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

        // Filas alternadas
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(
                        t, val, sel, foc, row, col);
                if (!sel) {
                    c.setBackground(row % 2 == 0 ? COLOR_TABLA_FILA1 : COLOR_TABLA_FILA2);
                    c.setForeground(COLOR_TEXTO);
                }
                ((JLabel) c).setBorder(new EmptyBorder(0, 8, 0, 8));
                return c;
            }
        });
    }

    // ── Panel con fondo ───────────────────────────────────────────────────────

    public static JPanel panelFondo() {
        JPanel p = new JPanel();
        p.setBackground(COLOR_FONDO);
        return p;
    }

    // ── Mensajes ─────────────────────────────────────────────────────────────

    public static void mostrarError(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void mostrarExito(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Éxito", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmar(Component padre, String mensaje) {
        return JOptionPane.showConfirmDialog(padre, mensaje, "Confirmar",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    // ── Separador ─────────────────────────────────────────────────────────────

    public static JSeparator separador() {
        JSeparator sep = new JSeparator();
        sep.setForeground(COLOR_SECUNDARIO);
        return sep;
    }
}
