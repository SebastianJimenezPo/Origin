/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package poo.origin.gui;

/**
 *
 * @author sebas
 */


import java.awt.*;
import java.net.URL;
import java.util.Arrays;
import javax.swing.*;
import poo.origin.SistemaOrigin;

public class PantallaLogin extends JPanel {

    private final SistemaOrigin sistema;
    private final Runnable alIniciarSesion;

    private JTextField campoCorreo;
    private JPasswordField campoContrasena;

    public PantallaLogin(SistemaOrigin sistema,
                         Runnable alIniciarSesion) {

        this.sistema = sistema;
        this.alIniciarSesion = alIniciarSesion;

        setPreferredSize(new Dimension(353, 615));
        setLayout(new BorderLayout());

        URL ruta = getClass().getResource(
                "/imagenes/login.png"
        );

        if (ruta == null) {
            throw new IllegalStateException(
                    "No se encontró login.png"
            );
        }

        Image imagen = new ImageIcon(ruta)
             .getImage()
             .getScaledInstance(
                353, 615, Image.SCALE_SMOOTH
             );

        JLabel fondo = new JLabel(new ImageIcon(imagen));
        fondo.setLayout(null);

        add(fondo, BorderLayout.CENTER);

        // CAMPO DE CORREO
        campoCorreo = new JTextField();
        campoCorreo.setBounds(101, 299, 180, 29);
        campoCorreo.setFont(
                new Font("SansSerif", Font.PLAIN, 17)
        );
        campoCorreo.setBackground(new Color(239, 239, 239));
        campoCorreo.setBorder(null);
        campoCorreo.setToolTipText("Correo electrónico");
        fondo.add(campoCorreo);

        // CAMPO DE CONTRASEÑA
        campoContrasena = new JPasswordField();
        campoContrasena.setBounds(101, 351, 168, 29);
        campoContrasena.setFont(
                new Font("SansSerif", Font.PLAIN, 17)
        );
        campoContrasena.setBackground(
                new Color(239, 239, 239)
        );
        campoContrasena.setBorder(null);
        campoContrasena.setToolTipText("Contraseña");
        fondo.add(campoContrasena);

        // BOTÓN PARA MOSTRAR LA CONTRASEÑA
        JButton mostrar = new JButton();
        mostrar.setBounds(274, 355, 29, 29);
        configurarBotonInvisible(mostrar);

        mostrar.addActionListener(e -> {
            if (campoContrasena.getEchoChar() == 0) {
                campoContrasena.setEchoChar('\u2022');
            } else {
                campoContrasena.setEchoChar((char) 0);
            }
        });

        fondo.add(mostrar);

        // BOTÓN INICIAR SESIÓN
        JButton iniciar = new JButton();
        
        iniciar.setBounds(38, 404, 272, 41);
        configurarBotonInvisible(iniciar);

        iniciar.addActionListener(e -> iniciarSesion());
        fondo.add(iniciar);

        // Permitir ingresar usando Enter
        campoContrasena.addActionListener(
                e -> iniciarSesion()
        );
    }

    private void configurarBotonInvisible(JButton boton) {
        boton.setOpaque(false);
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void iniciarSesion() {

        String correo = campoCorreo.getText().trim();
        char[] clave = campoContrasena.getPassword();

        try {
            if (correo.isEmpty() || clave.length == 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Ingresa tu correo y contraseña."
                );
                return;
            }

            boolean acceso = sistema.iniciarSesion(
                    correo, new String(clave)
            );

            if (acceso) {
                campoContrasena.setText("");
                alIniciarSesion.run();
            } else {
                campoContrasena.setText("");
                JOptionPane.showMessageDialog(
                        this,
                        "Correo o contraseña incorrectos.",
                        "Acceso denegado",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } finally {
            Arrays.fill(clave, '\0');
        }
    }
}


