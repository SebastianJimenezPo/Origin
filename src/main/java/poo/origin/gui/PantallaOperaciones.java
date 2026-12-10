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

public class PantallaOperaciones extends JPanel {

    public PantallaOperaciones(Runnable abrirInicio,
                          Runnable abrirHistorial,
                          Runnable abrirSeguridad,
                          Runnable abrirPerfil) {

        setPreferredSize(new Dimension(353, 615));
        setLayout(new BorderLayout());

        URL ruta = getClass().getResource(
                "/imagenes/operaciones.png"
        );

        if (ruta == null) {
            throw new IllegalStateException(
                "No se encontró operaciones.png"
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

        // BOTÓN INICIO DE LA BARRA INFERIOR
        JButton botonInicio = new JButton();
        botonInicio.setBounds(13, 549, 62, 55);

        botonInicio.setOpaque(false);
        botonInicio.setContentAreaFilled(false);
        botonInicio.setBorderPainted(false);
        botonInicio.setFocusPainted(false);

        botonInicio.addActionListener(e -> abrirInicio.run());

        fondo.add(botonInicio);
        
        // BOTÓN HISTORIAL
        JButton botonHistorial = new JButton();

        botonHistorial.setBounds(154, 549, 62, 55);

        botonHistorial.setOpaque(false);
        botonHistorial.setContentAreaFilled(false);
        botonHistorial.setBorderPainted(false);
        botonHistorial.setFocusPainted(false);

        botonHistorial.addActionListener(
                e -> abrirHistorial.run()
        );

        fondo.add(botonHistorial);
        
        // BOTÓN SEGURIDAD
        JButton botonSeguridad = new JButton();

        botonSeguridad.setBounds(220, 549, 65, 55);

        botonSeguridad.setOpaque(false);
        botonSeguridad.setContentAreaFilled(false);
        botonSeguridad.setBorderPainted(false);
        botonSeguridad.setFocusPainted(false);

        botonSeguridad.addActionListener(
                e -> abrirSeguridad.run()
        );

        fondo.add(botonSeguridad);
        
        // BOTÓN PERFIL
        JButton botonPerfil = new JButton();

        botonPerfil.setBounds(290, 549, 60, 55);

        botonPerfil.setOpaque(false);
        botonPerfil.setContentAreaFilled(false);
        botonPerfil.setBorderPainted(false);
        botonPerfil.setFocusPainted(false);

        botonPerfil.addActionListener(
                e -> abrirPerfil.run()
        );

        fondo.add(botonPerfil);



    }
}

