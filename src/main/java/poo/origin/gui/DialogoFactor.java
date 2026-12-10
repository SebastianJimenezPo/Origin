package poo.origin.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Window;
import java.net.URL;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * Ventana comun para simular un factor de autenticacion de Origin.
 * No accede a sensores, camaras ni dispositivos NFC reales.
 */
final class DialogoFactor {

    private DialogoFactor() {
    }

    static boolean mostrar(Component padre, String titulo,
            String descripcion, String rutaImagen) {

        Window propietario = padre == null
                ? null : SwingUtilities.getWindowAncestor(padre);

        JDialog dialogo = new JDialog(
                propietario, titulo, Dialog.ModalityType.APPLICATION_MODAL
        );
        dialogo.setUndecorated(true);
        dialogo.setResizable(false);

        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 229, 235), 1),
                BorderFactory.createEmptyBorder(22, 22, 18, 22)
        ));

        JLabel encabezado = new JLabel(
                "Origin | Verificacion de seguridad",
                SwingConstants.CENTER
        );
        encabezado.setFont(new Font("SansSerif", Font.BOLD, 13));
        encabezado.setForeground(new Color(35, 45, 60));
        panel.add(encabezado, BorderLayout.NORTH);

        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new javax.swing.BoxLayout(
                centro, javax.swing.BoxLayout.Y_AXIS
        ));

        URL recurso = DialogoFactor.class.getResource(rutaImagen);
        if (recurso != null) {
            Image imagen = new ImageIcon(recurso).getImage()
                    .getScaledInstance(112, 112, Image.SCALE_SMOOTH);
            JLabel ilustracion = new JLabel(new ImageIcon(imagen));
            ilustracion.setAlignmentX(Component.CENTER_ALIGNMENT);
            centro.add(ilustracion);
            centro.add(javax.swing.Box.createVerticalStrut(8));
        }

        JLabel nombre = new JLabel(titulo, SwingConstants.CENTER);
        nombre.setFont(new Font("SansSerif", Font.BOLD, 20));
        nombre.setForeground(new Color(27, 35, 48));
        nombre.setAlignmentX(Component.CENTER_ALIGNMENT);
        centro.add(nombre);
        centro.add(javax.swing.Box.createVerticalStrut(8));

        JLabel detalle = new JLabel(
                "<html><div style='text-align:center;width:240px'>"
                + descripcion + "</div></html>",
                SwingConstants.CENTER
        );
        detalle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        detalle.setForeground(new Color(85, 95, 110));
        detalle.setAlignmentX(Component.CENTER_ALIGNMENT);
        centro.add(detalle);
        centro.add(javax.swing.Box.createVerticalStrut(12));

        JLabel aviso = new JLabel(
                "<html><div style='text-align:center;width:245px'>"
                + "Demostracion academica: no se esta leyendo un "
                + "dispositivo biometrico ni NFC real.</div></html>",
                SwingConstants.CENTER
        );
        aviso.setFont(new Font("SansSerif", Font.ITALIC, 11));
        aviso.setForeground(new Color(110, 115, 125));
        aviso.setAlignmentX(Component.CENTER_ALIGNMENT);
        centro.add(aviso);

        panel.add(centro, BorderLayout.CENTER);

        boolean[] aprobada = {false};
        JPanel acciones = new JPanel();
        acciones.setOpaque(false);

        JButton simular = new JButton("Simular verificacion");
        simular.setFocusPainted(false);
        simular.setBackground(new Color(25, 31, 43));
        simular.setForeground(Color.WHITE);
        simular.setFont(new Font("SansSerif", Font.BOLD, 12));
        simular.addActionListener(e -> {
            aprobada[0] = true;
            dialogo.dispose();
        });

        JButton cancelar = new JButton("Cancelar");
        cancelar.setFocusPainted(false);
        cancelar.setFont(new Font("SansSerif", Font.PLAIN, 12));
        cancelar.addActionListener(e -> dialogo.dispose());

        acciones.add(simular);
        acciones.add(cancelar);
        panel.add(acciones, BorderLayout.SOUTH);

        dialogo.setContentPane(panel);
        dialogo.setSize(new Dimension(315, 390));
        dialogo.setLocationRelativeTo(padre);
        dialogo.setVisible(true);

        return aprobada[0];
    }
}
