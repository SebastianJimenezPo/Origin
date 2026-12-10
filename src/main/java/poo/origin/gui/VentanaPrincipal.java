package poo.origin.gui;

import javax.swing.*;
import poo.origin.SistemaOrigin;

public class VentanaPrincipal extends JFrame {

    private final SistemaOrigin sistema;

    // ===== CONSTRUCTOR =====

    public VentanaPrincipal() {

        sistema = new SistemaOrigin();

        setTitle("Origin");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setContentPane(new PantallaLogin(
                sistema,
                this::mostrarInicio
        ));

        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }


    // ===== PANTALLA INICIO =====

    private void mostrarInicio() {

        if (!sistema.haySesionActiva()) {
            return;
        }

        setContentPane(new PantallaInicio(
                sistema,
                this::mostrarOperaciones,
                this::mostrarOperaciones,
                this::mostrarHistorial,
                this::mostrarSeguridad,
                this::mostrarPerfil
    ));

        actualizarVentana();
    }


    // ===== PANTALLA OPERACIONES =====

    private void mostrarOperaciones() {

        mostrarOperaciones(null);
    }


    // ===== ABRIR OPERACION ESPECIFICA =====

    private void mostrarOperaciones(String tipo) {

        if (!sistema.haySesionActiva()) {
            return;
        }

        PantallaOperaciones pantalla =
                new PantallaOperaciones(
                        sistema,
                        this::mostrarInicio,
                        this::mostrarHistorial,
                        this::mostrarSeguridad,
                        this::mostrarPerfil
                );

        setContentPane(pantalla);

        if (tipo != null) {
            pantalla.mostrarOperacion(tipo);
        }

        actualizarVentana();
    }


    // ===== PANTALLA HISTORIAL =====

    private void mostrarHistorial() {

        if (!sistema.haySesionActiva()) {
            return;
        }

        setContentPane(new PantallaHistorial(
                sistema,
                this::mostrarInicio,
                this::mostrarOperaciones,
                this::mostrarSeguridad,
                this::mostrarPerfil
        ));

        actualizarVentana();
    }


    // ===== PANTALLA SEGURIDAD =====

    private void mostrarSeguridad() {

        if (!sistema.haySesionActiva()) {
            return;
        }

        setContentPane(new PantallaSeguridad(
                this::mostrarInicio,
                this::mostrarOperaciones,
                this::mostrarHistorial,
                this::mostrarPerfil,
                this::cerrarSesion
        ));

        actualizarVentana();
    }


    // ===== PANTALLA PERFIL =====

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

        actualizarVentana();
    }


    // ===== CERRAR SESIÓN =====

    private void cerrarSesion() {

        sistema.cerrarSesion();

        setContentPane(new PantallaLogin(
                sistema,
                this::mostrarInicio
        ));

        actualizarVentana();
    }


    // ===== ACTUALIZAR VENTANA =====

    private void actualizarVentana() {

        pack();
        setLocationRelativeTo(null);
        revalidate();
        repaint();
    }


    // ===== EJECUTAR ORIGIN =====

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new VentanaPrincipal().setVisible(true);
        });
    }
}