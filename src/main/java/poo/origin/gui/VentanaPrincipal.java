/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package poo.origin.gui;

/**
 *
 * @author sebas
 */

import javax.swing.*;
import poo.origin.SistemaOrigin;

public class VentanaPrincipal extends JFrame {

    private final SistemaOrigin sistema;

    public VentanaPrincipal() {

        sistema = new SistemaOrigin();

        setTitle("Origin");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Mostrar Login al abrir Origin
        setContentPane(new PantallaLogin(
                sistema,
                this::mostrarInicio
        ));

        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    // PANTALLA INICIO
    private void mostrarInicio() {

        setContentPane(new PantallaInicio(
                sistema,
                this::mostrarOperaciones,
                this::mostrarHistorial,
                this::mostrarSeguridad,
                this::mostrarPerfil

        ));

        pack();
        setLocationRelativeTo(null);
        revalidate();
        repaint();
    }

    // PANTALLA OPERACIONES
    private void mostrarOperaciones() {

        if (!sistema.haySesionActiva()) {
            return;
        }
        setContentPane(new PantallaOperaciones(
                this::mostrarInicio,
                this::mostrarHistorial,
                this::mostrarSeguridad,
                this::mostrarPerfil
        ));

        pack();
        setLocationRelativeTo(null);
        revalidate();
        repaint();
    }

    // PANTALLA HISTORIAL
    private void mostrarHistorial() {

        if (!sistema.haySesionActiva()) {
            return;
        }

        setContentPane(new PantallaHistorial(
                this::mostrarInicio,
                this::mostrarOperaciones,
                this::mostrarSeguridad,
                this::mostrarPerfil
        ));

        pack();
        setLocationRelativeTo(null);
        revalidate();
        repaint();
    }
    
// PANTALLA SEGURIDAD

    // PANTALLA SEGURIDAD
    private void mostrarSeguridad() {

        if (!sistema.haySesionActiva()) {
            return;
        }

        setContentPane(new PantallaSeguridad(
                this::mostrarInicio,
                this::mostrarOperaciones,
                this::mostrarHistorial,
                this::mostrarPerfil
        ));

        pack();
        setLocationRelativeTo(null);
        revalidate();
        repaint();
    }
    
// PANTALLA PERFIL
private void mostrarPerfil() {

    if (!sistema.haySesionActiva()) {
        return;
    }

    setContentPane(new PantallaPerfil(
            sistema,
            this::mostrarInicio,
            this::mostrarOperaciones,
            this::mostrarHistorial,
            this::mostrarSeguridad
    ));

    pack();
    setLocationRelativeTo(null);
    revalidate();
    repaint();
}




    // EJECUTAR ORIGIN
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new VentanaPrincipal().setVisible(true);
        });
    }
}




