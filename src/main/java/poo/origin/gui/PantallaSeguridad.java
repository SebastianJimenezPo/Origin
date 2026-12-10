package poo.origin.gui;

import javax.swing.BorderFactory;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.net.URL;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/** Pantalla de metodos y niveles de proteccion de Origin. */
public class PantallaSeguridad extends JPanel {

    private final Runnable cerrarSesion;

    /**
     * Constructor compatible con la navegacion existente.
     * El integrador debe usar el constructor de cinco parametros
     * para conectar el cierre de sesion real.
     */
    public PantallaSeguridad(
            Runnable abrirInicio,
            Runnable abrirOperaciones,
            Runnable abrirHistorial,
            Runnable abrirPerfil) {

        this(abrirInicio, abrirOperaciones, abrirHistorial,
                abrirPerfil, null);
    }

    public PantallaSeguridad(
            Runnable abrirInicio,
            Runnable abrirOperaciones,
            Runnable abrirHistorial,
            Runnable abrirPerfil,
            Runnable cerrarSesion) {

        this.cerrarSesion = cerrarSesion;

        setPreferredSize(new Dimension(353, 615));
        setLayout(new BorderLayout());

        URL ruta = getClass().getResource("/imagenes/seguridad.png");
        if (ruta == null) {
            throw new IllegalStateException(
                    "No se encontro seguridad.png"
            );
        }

        Image imagen = new ImageIcon(ruta).getImage()
                .getScaledInstance(353, 615, Image.SCALE_SMOOTH);

        JLabel fondo = new JLabel(new ImageIcon(imagen));
        fondo.setLayout(null);
        add(fondo, BorderLayout.CENTER);

        // Metodos de verificacion: zonas transparentes sobre las filas.
        agregarBotonInvisible(fondo, 25, 245, 303, 38,
                () -> mostrarResultado("HUELLA",
                        DialogoHuella.mostrar(this)));

        agregarBotonInvisible(fondo, 25, 285, 303, 38,
                () -> mostrarResultado("NFC",
                        DialogoNFC.mostrar(this)));

        agregarBotonInvisible(fondo, 25, 325, 303, 38,
                () -> mostrarResultado("FACIAL",
                        DialogoReconocimientoFacial.mostrar(this)));

        // Niveles de proteccion informativos.
        agregarBotonInvisible(fondo, 25, 365, 303, 38,
                () -> mostrarNivel("Nivel basico",
                        "Huella digital"));

        agregarBotonInvisible(fondo, 25, 403, 303, 38,
                () -> mostrarNivel("Nivel intermedio",
                        "Huella digital + token NFC"));

        agregarBotonInvisible(fondo, 25, 441, 303, 38,
                () -> mostrarNivel("Nivel avanzado",
                        "Huella digital + token NFC + reconocimiento facial"));

        // Boton cerrar sesion, separado de la imagen de perfil.
        JButton botonCerrarSesion = new JButton("Cerrar sesión");

        botonCerrarSesion.setBounds(165, 18, 112, 27);

        botonCerrarSesion.setFont(new Font("SansSerif", Font.BOLD, 10));
        botonCerrarSesion.setForeground(new Color(55, 65, 81));
        botonCerrarSesion.setBackground(new Color(245, 247, 250));

        botonCerrarSesion.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(218, 224, 233), 1, true),
                        BorderFactory.createEmptyBorder(3, 8, 3, 8)
                )
        );

        botonCerrarSesion.setOpaque(true);
        botonCerrarSesion.setContentAreaFilled(true);
        botonCerrarSesion.setFocusPainted(false);
        botonCerrarSesion.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        botonCerrarSesion.addActionListener(e -> solicitarCierre());

        fondo.add(botonCerrarSesion);

        // Navegacion inferior, conservando las posiciones de Origin.
        agregarBotonInvisible(fondo, 13, 549, 62, 55, abrirInicio);
        agregarBotonInvisible(fondo, 80, 549, 66, 55, abrirOperaciones);
        agregarBotonInvisible(fondo, 154, 549, 62, 55, abrirHistorial);
        agregarBotonInvisible(fondo, 290, 549, 60, 55, abrirPerfil);
    }

    private void agregarBotonInvisible(
            JLabel fondo, int x, int y, int ancho, int alto,
            Runnable accion) {

        JButton boton = new JButton();
        boton.setBounds(x, y, ancho, alto);
        boton.setOpaque(false);
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.addActionListener(e -> accion.run());
        fondo.add(boton);
    }

    private void mostrarResultado(String factor, boolean aprobado) {
        String mensaje = aprobado
                ? "La simulacion de " + factor + " fue completada. "
                  + "No se leyo ningun dispositivo real."
                : "La simulacion de " + factor + " fue cancelada.";

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Resultado de demostracion",
                aprobado ? JOptionPane.INFORMATION_MESSAGE
                         : JOptionPane.WARNING_MESSAGE
        );
    }

    private void mostrarNivel(String nivel, String factores) {
        JOptionPane.showMessageDialog(
                this,
                nivel + "\\nFactores: " + factores,
                "Niveles de proteccion de Origin",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void solicitarCierre() {
        if (cerrarSesion == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "El cierre de sesion debe conectarse desde "
                    + "el integrador de VentanaPrincipal.",
                    "Cierre de sesion",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Deseas cerrar tu sesion de Origin?",
                "Cerrar sesion",
                JOptionPane.YES_NO_OPTION
        );

        if (opcion == JOptionPane.YES_OPTION) {
            cerrarSesion.run();
        }
    }
}
