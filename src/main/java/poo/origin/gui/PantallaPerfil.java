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

public class PantallaPerfil extends JPanel {

    public PantallaPerfil(
            Runnable abrirInicio,
            Runnable abrirOperaciones,
            Runnable abrirHistorial,
            Runnable abrirSeguridad) {

        setPreferredSize(new Dimension(353, 615));
        setLayout(new BorderLayout());

        // IMAGEN DE FONDO
        URL ruta = getClass().getResource(
                "/imagenes/perfil.png"
        );

        if (ruta == null) {
            throw new IllegalStateException(
                    "No se encontró perfil.png"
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

        // BOTÓN INICIO
        JButton botonInicio = new JButton();
        botonInicio.setBounds(13, 549, 62, 55);
        configurarBoton(botonInicio);
        botonInicio.addActionListener(
                e -> abrirInicio.run()
        );
        fondo.add(botonInicio);

        // BOTÓN OPERACIONES
        JButton botonOperaciones = new JButton();
        botonOperaciones.setBounds(80, 549, 66, 55);
        configurarBoton(botonOperaciones);
        botonOperaciones.addActionListener(
                e -> abrirOperaciones.run()
        );
        fondo.add(botonOperaciones);

        // BOTÓN HISTORIAL
        JButton botonHistorial = new JButton();
        botonHistorial.setBounds(154, 549, 62, 55);
        configurarBoton(botonHistorial);
        botonHistorial.addActionListener(
                e -> abrirHistorial.run()
        );
        fondo.add(botonHistorial);

        // BOTÓN SEGURIDAD
        JButton botonSeguridad = new JButton();
        botonSeguridad.setBounds(220, 549, 65, 55);
        configurarBoton(botonSeguridad);
        botonSeguridad.addActionListener(
                e -> abrirSeguridad.run()
        );
        fondo.add(botonSeguridad);
    }

    // CONFIGURAR BOTONES INVISIBLES
    private void configurarBoton(JButton boton) {
        boton.setOpaque(false);
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );
    }
}
