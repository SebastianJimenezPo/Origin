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
import javax.swing.*;

import poo.origin.SistemaOrigin;
import poo.origin.Usuario;

public class PantallaPerfil extends JPanel {

    // ===== ATRIBUTOS =====

    private final SistemaOrigin sistema;


    // ===== CONSTRUCTOR =====

    public PantallaPerfil(
            SistemaOrigin sistema,
            Runnable abrirInicio,
            Runnable abrirOperaciones,
            Runnable abrirHistorial,
            Runnable abrirSeguridad) {

        this.sistema = sistema;

        setPreferredSize(new Dimension(353, 615));
        setLayout(new BorderLayout());


        // ===== IMAGEN DE FONDO =====

        URL ruta = getClass().getResource(
                "/imagenes/perfil.png"
        );

        if (ruta == null) {

            throw new IllegalStateException(
                    "No se encontro perfil.png"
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


        // ===== OBTENER USUARIO ACTUAL =====

        Usuario usuario = sistema.getUsuarioActual();


        // ===== INICIALES DEL USUARIO =====

        JLabel iniciales = new JLabel(
                obtenerIniciales(usuario.getNombre()),
                SwingConstants.CENTER
        );

        iniciales.setBounds(135, 152, 82, 85);
        iniciales.setForeground(Color.BLACK);

        iniciales.setFont(
                new Font("SansSerif", Font.BOLD, 30)
        );

        fondo.add(iniciales);


        // ===== NOMBRE =====

        agregarDato(
                fondo,
                usuario.getNombre(),
                76, 292, 247, 17
        );


        // ===== CORREO ELECTRONICO =====

        agregarDato(
                fondo,
                usuario.getCorreo(),
                76, 357, 247, 17
        );


        // ===== IDENTIFICADOR DEL USUARIO =====

        agregarDato(
                fondo,
                usuario.getIdUsuario(),
                76, 422, 247, 17
        );


        // ===== IDENTIFICADOR DE LA BILLETERA =====

        agregarDato(
                fondo,
                usuario.consultarBilletera()
                        .getIdBilletera(),
                76, 487, 247, 17
        );


        // ===== NAVEGACION INFERIOR =====

        agregarBoton(
                fondo, "Inicio",
                13, 549, 62, 55,
                abrirInicio
        );

        agregarBoton(
                fondo, "Operaciones",
                80, 549, 66, 55,
                abrirOperaciones
        );

        agregarBoton(
                fondo, "Historial",
                154, 549, 62, 55,
                abrirHistorial
        );

        agregarBoton(
                fondo, "Seguridad",
                220, 549, 65, 55,
                abrirSeguridad
        );
    }


    // ===== OBTENER INICIALES DEL USUARIO =====

    private String obtenerIniciales(String nombre) {

        String[] palabras =
                nombre.trim().split("\\s+");

        String iniciales = "";

        for (String palabra : palabras) {

            if (!palabra.isEmpty()) {

                iniciales += Character.toUpperCase(
                        palabra.charAt(0)
                );
            }

            if (iniciales.length() == 2) {

                break;
            }
        }

        return iniciales;
    }


    // ===== AGREGAR INFORMACION DEL USUARIO =====

    private void agregarDato(
            JLabel fondo,
            String valor,
            int x, int y,
            int ancho, int alto) {

        JLabel dato = new JLabel(valor);

        dato.setBounds(x, y, ancho, alto);

        dato.setForeground(
                new Color(70, 70, 70)
        );

        dato.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        dato.setToolTipText(valor);

        fondo.add(dato);
    }


    // ===== CONFIGURAR BOTONES INVISIBLES =====

    private void agregarBoton(
            JLabel fondo,
            String nombre,
            int x, int y,
            int ancho, int alto,
            Runnable accion) {

        JButton boton = new JButton();

        boton.setBounds(x, y, ancho, alto);

        boton.setOpaque(false);
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);

        boton.setToolTipText(nombre);

        boton.getAccessibleContext()
                .setAccessibleName(nombre);

        boton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        boton.addActionListener(
                e -> accion.run()
        );

        fondo.add(boton);
    }
}

