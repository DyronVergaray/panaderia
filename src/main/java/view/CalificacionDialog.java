package panaderia.view;

/**
 * CalificacionDialog.java
 * -----------------------
 * Dialogo adicional (extra) que se muestra junto con el auto-redirect al
 * formulario de calificacion. Ofrece 4 formas distintas de acceder al mismo
 * formulario, por si el navegador no se abrio o el cliente prefiere
 * ingresar desde otro dispositivo:
 *
 *   1. Boton "Abrir formulario" -> abre el link en el navegador del sistema.
 *   2. Link completo -> texto seleccionable/copiable con la URL completa.
 *   3. Codigo QR -> imagen QR que codifica la URL completa.
 *   4. Codigo de barras (Code128) -> imagen de barras que codifica la URL.
 */

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.oned.Code128Writer;
import com.google.zxing.qrcode.QRCodeWriter;
import panaderia.view.utils.ViewUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.image.BufferedImage;
import java.net.URI;

public class CalificacionDialog extends JDialog {

    public CalificacionDialog(Frame padre, String url) {
        super(padre, "Formas de acceder al formulario de calificacion", true);
        initComponents(url);
        pack();
        setLocationRelativeTo(padre);
    }

    private void initComponents(String url) {
        JPanel root = ViewUtils.panelFondo();
        root.setLayout(new BorderLayout(0, 14));
        root.setBorder(new EmptyBorder(18, 22, 18, 22));
        setContentPane(root);

        JLabel lblIntro = ViewUtils.labelSubtitulo("Elige como ingresar al formulario:");
        root.add(lblIntro, BorderLayout.NORTH);

        JPanel pOpciones = ViewUtils.panelFondo();
        pOpciones.setLayout(new GridLayout(2, 2, 14, 14));
        pOpciones.add(construirOpcionBoton(url));
        pOpciones.add(construirOpcionLink(url));
        pOpciones.add(construirOpcionQR(url));
        pOpciones.add(construirOpcionBarras(url));
        root.add(pOpciones, BorderLayout.CENTER);

        JButton btnCerrar = ViewUtils.botonSecundario("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        JPanel pSur = ViewUtils.panelFondo();
        pSur.setLayout(new FlowLayout(FlowLayout.RIGHT));
        pSur.add(btnCerrar);
        root.add(pSur, BorderLayout.SOUTH);
    }

    // ── Opcion 1: boton directo ─────────────────────────────────────────────
    private JPanel construirOpcionBoton(String url) {
        JPanel p = tarjeta("1. Boton directo");
        JButton btn = ViewUtils.botonPrimario("Abrir formulario");
        btn.addActionListener(e -> abrirEnNavegador(url));
        p.add(Box.createVerticalGlue());
        p.add(centrar(btn));
        p.add(Box.createVerticalGlue());
        return p;
    }

    // ── Opcion 2: link completo copiable ────────────────────────────────────
    private JPanel construirOpcionLink(String url) {
        JPanel p = tarjeta("2. Link completo");
        JTextArea txt = ViewUtils.areaTexto(5, 14);
        txt.setText(url);
        txt.setEditable(false);
        txt.setBackground(Color.WHITE);
        JScrollPane scroll = new JScrollPane(txt);
        scroll.setBorder(BorderFactory.createLineBorder(ViewUtils.COLOR_SECUNDARIO));
        JButton btnCopiar = ViewUtils.botonSecundario("Copiar link");
        btnCopiar.addActionListener(e -> {
            Toolkit.getDefaultToolkit().getSystemClipboard()
                    .setContents(new StringSelection(url), null);
            ViewUtils.mostrarExito(this, "Link copiado al portapapeles.");
        });
        p.add(scroll);
        p.add(Box.createVerticalStrut(8));
        p.add(centrar(btnCopiar));
        return p;
    }

    // ── Opcion 3: codigo QR ─────────────────────────────────────────────────
    private JPanel construirOpcionQR(String url) {
        JPanel p = tarjeta("3. Codigo QR");
        JLabel lblImg = new JLabel();
        lblImg.setHorizontalAlignment(SwingConstants.CENTER);
        try {
            BufferedImage img = generarQR(url, 180, 180);
            lblImg.setIcon(new ImageIcon(img));
        } catch (WriterException ex) {
            lblImg.setText("No se pudo generar el QR.");
        }
        p.add(Box.createVerticalGlue());
        p.add(centrar(lblImg));
        p.add(Box.createVerticalGlue());
        return p;
    }

    // ── Opcion 4: codigo de barras ───────────────────────────────────────────
    private JPanel construirOpcionBarras(String url) {
        JPanel p = tarjeta("4. Codigo de barras");
        JLabel lblImg = new JLabel();
        lblImg.setHorizontalAlignment(SwingConstants.CENTER);
        try {
            BufferedImage img = generarCodigoBarras(url, 260, 90);
            lblImg.setIcon(new ImageIcon(img));
        } catch (WriterException ex) {
            lblImg.setText("No se pudo generar el codigo de barras.");
        }
        p.add(Box.createVerticalGlue());
        p.add(centrar(lblImg));
        p.add(Box.createVerticalGlue());
        return p;
    }

    // ── Utilidades ────────────────────────────────────────────────────────────

    /** Tarjeta base con titulo y layout vertical para cada una de las 4 opciones. */
    private JPanel tarjeta(String titulo) {
        JPanel p = ViewUtils.panelFondo();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ViewUtils.COLOR_SECUNDARIO),
            new EmptyBorder(12, 10, 12, 10)
        ));
        JLabel lbl = ViewUtils.label(titulo);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(lbl);
        p.add(Box.createVerticalStrut(10));
        return p;
    }

    /** Envuelve un componente en un panel para centrarlo horizontalmente dentro del BoxLayout. */
    private JPanel centrar(Component c) {
        JPanel p = ViewUtils.panelFondo();
        p.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
        p.add(c);
        return p;
    }

    private void abrirEnNavegador(String url) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE))
                Desktop.getDesktop().browse(new URI(url));
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "No se pudo abrir el navegador: " + ex.getMessage());
        }
    }

    private BufferedImage generarQR(String texto, int ancho, int alto) throws WriterException {
        BitMatrix matriz = new QRCodeWriter().encode(texto, BarcodeFormat.QR_CODE, ancho, alto);
        return MatrixToImageWriter.toBufferedImage(matriz);
    }

    private BufferedImage generarCodigoBarras(String texto, int ancho, int alto) throws WriterException {
        BitMatrix matriz = new Code128Writer().encode(texto, BarcodeFormat.CODE_128, ancho, alto);
        return MatrixToImageWriter.toBufferedImage(matriz);
    }
}
