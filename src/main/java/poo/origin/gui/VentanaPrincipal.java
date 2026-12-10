package poo.origin.gui;

import javax.swing.*;
import poo.origin.SistemaOrigin;

public class VentanaPrincipal extends JFrame {

    private final SistemaOrigin sistema;

    public VentanaPrincipal() {
        sistema = new SistemaOrigin();
        setTitle("Origin");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(new PantallaLogin(sistema, this::mostrarInicio));
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void mostrarInicio() {
        setContentPane(new PantallaInicio(
                sistema, this::mostrarOperaciones, this::mostrarHistorial,
                this::mostrarSeguridad, this::mostrarPerfil));
        actualizarVentana();
    }

    private void mostrarOperaciones() {
        if (!sistema.haySesionActiva()) return;
        setContentPane(new PantallaOperaciones(
                this::mostrarInicio, this::mostrarHistorial,
                this::mostrarSeguridad, this::mostrarPerfil));
        actualizarVentana();
    }

    private void mostrarHistorial() {
        if (!sistema.haySesionActiva()) return;
        setContentPane(new PantallaHistorial(
                this::mostrarInicio, this::mostrarOperaciones,
                this::mostrarSeguridad, this::mostrarPerfil));
        actualizarVentana();
    }

    private void mostrarSeguridad() {
        if (!sistema.haySesionActiva()) return;
        setContentPane(new PantallaSeguridad(
                this::mostrarInicio,
                this::mostrarOperaciones,
                this::mostrarHistorial,
                this::mostrarPerfil,
                this::cerrarSesion));
        actualizarVentana();
    }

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

    /** Cierra la sesion del modelo y devuelve al usuario al login. */
    private void cerrarSesion() {
        sistema.cerrarSesion();
        setContentPane(new PantallaLogin(sistema, this::mostrarInicio));
        actualizarVentana();
    }

    private void actualizarVentana() {
        pack();
        setLocationRelativeTo(null);
        revalidate();
        repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}
