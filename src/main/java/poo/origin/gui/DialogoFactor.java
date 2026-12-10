package poo.origin.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.net.URL;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Box;
import javax.swing.BoxLayout;

/** Dialogo visual comun para los factores de autenticacion de Origin. */
final class DialogoFactor {

    private static final Color NEGRO = new Color(15, 15, 16);
    private static final Color GRIS_TEXTO = new Color(91, 91, 94);
    private static final Color GRIS_CLARO = new Color(244, 244, 245);
    private static final Color BORDE = new Color(232, 232, 234);

    private DialogoFactor() {
    }

    static boolean mostrar(Component padre, String titulo,
            String descripcion, String rutaImagen) {

        Window propietario = padre == null
                ? null : SwingUtilities.getWindowAncestor(padre);
        JDialog dialogo = new JDialog(propietario, titulo,
                JDialog.ModalityType.APPLICATION_MODAL);
        dialogo.setUndecorated(true);
        dialogo.setResizable(false);
        dialogo.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        RoundedPanel tarjeta = new RoundedPanel(Color.WHITE, 24);
        tarjeta.setLayout(new BorderLayout(0, 0));
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE, 1),
                BorderFactory.createEmptyBorder(16, 22, 18, 22)));

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);
        JLabel marca = new JLabel("Origin");
        marca.setFont(new Font("SansSerif", Font.BOLD, 20));
        marca.setForeground(NEGRO);
        JLabel seccion = new JLabel("SEGURIDAD");
        seccion.setFont(new Font("SansSerif", Font.BOLD, 9));
        seccion.setForeground(GRIS_TEXTO);

        JPanel marcaYSeccion = new JPanel();
        marcaYSeccion.setOpaque(false);
        marcaYSeccion.setLayout(new BoxLayout(marcaYSeccion, BoxLayout.Y_AXIS));
        marcaYSeccion.add(marca);
        marcaYSeccion.add(Box.createVerticalStrut(1));
        marcaYSeccion.add(seccion);
        encabezado.add(marcaYSeccion, BorderLayout.WEST);

        JButton cerrar = new JButton("×");
        cerrar.setFont(new Font("SansSerif", Font.PLAIN, 22));
        cerrar.setForeground(NEGRO);
        cerrar.setBackground(GRIS_CLARO);
        cerrar.setFocusPainted(false);
        cerrar.setBorderPainted(false);
        cerrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cerrar.setPreferredSize(new Dimension(32, 32));
        cerrar.addActionListener(e -> dialogo.dispose());
        encabezado.add(cerrar, BorderLayout.EAST);
        tarjeta.add(encabezado, BorderLayout.NORTH);

        JPanel contenido = new JPanel();
        contenido.setOpaque(false);
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.add(Box.createVerticalStrut(14));

        RoundedPanel contenedorImagen = new RoundedPanel(GRIS_CLARO, 80);
        contenedorImagen.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
        contenedorImagen.setPreferredSize(new Dimension(140, 140));
        contenedorImagen.setMinimumSize(new Dimension(140, 140));
        contenedorImagen.setMaximumSize(new Dimension(140, 140));
        contenedorImagen.setAlignmentX(Component.CENTER_ALIGNMENT);

        URL recurso = DialogoFactor.class.getResource(rutaImagen);
        if (recurso != null) {
            Image imagen = new ImageIcon(recurso).getImage()
                    .getScaledInstance(112, 112, Image.SCALE_SMOOTH);
            JLabel ilustracion = new JLabel(new ImageIcon(imagen));
            ilustracion.setPreferredSize(new Dimension(120, 120));
            contenedorImagen.add(ilustracion);
        } else {
            JLabel sinImagen = new JLabel("Origin");
            sinImagen.setFont(new Font("SansSerif", Font.BOLD, 16));
            contenedorImagen.add(sinImagen);
        }

        contenido.add(contenedorImagen);
        contenido.add(Box.createVerticalStrut(15));

        JLabel nombre = new JLabel(titulo, SwingConstants.CENTER);
        nombre.setFont(new Font("SansSerif", Font.BOLD, 20));
        nombre.setForeground(NEGRO);
        nombre.setAlignmentX(Component.CENTER_ALIGNMENT);
        contenido.add(nombre);
        contenido.add(Box.createVerticalStrut(8));

        JLabel detalle = new JLabel(
                "<html><div style='text-align:center;width:265px'>"
                + descripcion + "</div></html>", SwingConstants.CENTER);
        detalle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        detalle.setForeground(GRIS_TEXTO);
        detalle.setAlignmentX(Component.CENTER_ALIGNMENT);
        contenido.add(detalle);
        contenido.add(Box.createVerticalStrut(14));

        RoundedPanel aviso = new RoundedPanel(GRIS_CLARO, 14);
        aviso.setLayout(new BorderLayout());
        aviso.setBorder(BorderFactory.createEmptyBorder(9, 10, 9, 10));
        JLabel textoAviso = new JLabel(
                "<html><div style='text-align:center;width:245px'>"
                + "Demostración académica. No se utiliza una cámara, "
                + "lector biométrico ni dispositivo NFC real.</div></html>");
        textoAviso.setFont(new Font("SansSerif", Font.PLAIN, 10));
        textoAviso.setForeground(GRIS_TEXTO);
        textoAviso.setHorizontalAlignment(SwingConstants.CENTER);
        aviso.add(textoAviso, BorderLayout.CENTER);
        aviso.setAlignmentX(Component.CENTER_ALIGNMENT);
        contenido.add(aviso);
        tarjeta.add(contenido, BorderLayout.CENTER);

        boolean[] aprobada = {false};
        JPanel acciones = new JPanel();
        acciones.setOpaque(false);
        acciones.setLayout(new BoxLayout(acciones, BoxLayout.Y_AXIS));
        acciones.setBorder(BorderFactory.createEmptyBorder(13, 0, 0, 0));

        JButton simular = new JButton("Simular verificación");
        estilizarBoton(simular, NEGRO, Color.WHITE);
        simular.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        simular.setPreferredSize(new Dimension(300, 42));
        simular.addActionListener(e -> {
            aprobada[0] = true;
            dialogo.dispose();
        });

        JButton cancelar = new JButton("Cancelar");
        estilizarBoton(cancelar, GRIS_CLARO, NEGRO);
        cancelar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        cancelar.setPreferredSize(new Dimension(300, 40));
        cancelar.addActionListener(e -> dialogo.dispose());

        acciones.add(simular);
        acciones.add(Box.createVerticalStrut(7));
        acciones.add(cancelar);
        tarjeta.add(acciones, BorderLayout.SOUTH);

        dialogo.setContentPane(tarjeta);
        dialogo.getRootPane().setDefaultButton(simular);
        dialogo.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cerrar");
        ActionMap mapa = dialogo.getRootPane().getActionMap();
        mapa.put("cerrar", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                dialogo.dispose();
            }
        });

        int ancho = 370;
        int alto = 480;
        if (propietario != null) {
            ancho = Math.min(390, Math.max(320,
                    (int) (propietario.getWidth() * 0.48)));
            alto = Math.min(500, Math.max(420,
                    (int) (propietario.getHeight() * 0.82)));
        }
        dialogo.setSize(ancho, alto);
        dialogo.setLocationRelativeTo(padre);
        dialogo.setVisible(true);
        return aprobada[0];
    }

    private static void estilizarBoton(JButton boton, Color fondo, Color texto) {
        boton.setFont(new Font("SansSerif", Font.BOLD, 12));
        boton.setForeground(texto);
        boton.setBackground(fondo);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setOpaque(true);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
    }

    private static final class RoundedPanel extends JPanel {
        private final Color color;
        private final int radio;

        RoundedPanel(Color color, int radio) {
            this.color = color;
            this.radio = radio;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radio, radio);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
