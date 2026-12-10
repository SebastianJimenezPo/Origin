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
import java.util.List;
import java.util.Locale;
import javax.swing.*;

import poo.origin.SistemaOrigin;
import poo.origin.CuentaBancaria;
import poo.origin.Transaccion;

public class PantallaInicio extends JPanel {

    private final SistemaOrigin sistema;

    public PantallaInicio(
            SistemaOrigin sistema,
            Runnable abrirOperaciones,
            Runnable abrirHistorial,
            Runnable abrirSeguridad,
            Runnable abrirPerfil) {

        this.sistema = sistema;

        setPreferredSize(new Dimension(353, 615));
        setLayout(new BorderLayout());

        // ===== IMAGEN DE FONDO =====

        URL ruta = getClass().getResource(
                "/imagenes/inicio.png"
        );

        if (ruta == null) {
            throw new IllegalStateException(
                    "No se encontró inicio.png"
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


        // ===== SALDO TOTAL =====

        JLabel tituloSaldo = new JLabel(
                "Saldo disponible"
        );

        tituloSaldo.setBounds(32, 92, 225, 19);
        tituloSaldo.setForeground(Color.LIGHT_GRAY);
        tituloSaldo.setFont(
                new Font("SansSerif", Font.PLAIN, 11)
        );

        fondo.add(tituloSaldo);

        JLabel etiquetaSaldo = new JLabel();

        etiquetaSaldo.setBounds(32, 111, 289, 36);
        etiquetaSaldo.setForeground(Color.WHITE);
        etiquetaSaldo.setFont(
                new Font("SansSerif", Font.BOLD, 23)
        );

        String saldoFormateado = String.format(
                Locale.forLanguageTag("es-CO"),
                "%,.2f",
                sistema.consultarSaldoTotal()
        );

        etiquetaSaldo.setText("$ " + saldoFormateado);
        fondo.add(etiquetaSaldo);


        // ===== PRIMERA CUENTA BANCARIA =====

        List<CuentaBancaria> cuentas =
                sistema.consultarCuentas();

        if (!cuentas.isEmpty()) {

            CuentaBancaria cuenta = cuentas.get(0);

            JLabel etiquetaCuenta = new JLabel(
                    cuenta.getClass().getSimpleName()
                    + " - " + cuenta.getNumeroCuenta()
            );

            etiquetaCuenta.setBounds(
                    92, 315, 225, 20
            );

            etiquetaCuenta.setFont(
                    new Font("SansSerif", Font.BOLD, 11)
            );

            etiquetaCuenta.setForeground(Color.BLACK);
            fondo.add(etiquetaCuenta);

            String saldoCuenta = String.format(
                    Locale.forLanguageTag("es-CO"),
                    "%,.2f",
                    cuenta.consultarSaldo()
            );

            JLabel etiquetaSaldoCuenta = new JLabel(
                    "$ " + saldoCuenta
            );

            etiquetaSaldoCuenta.setBounds(
                    92, 335, 220, 18
            );

            etiquetaSaldoCuenta.setFont(
                    new Font("SansSerif", Font.PLAIN, 11)
            );

            etiquetaSaldoCuenta.setForeground(Color.GRAY);
            fondo.add(etiquetaSaldoCuenta);
        }


        // ===== BOTÓN VER TODAS LAS CUENTAS =====

        JButton botonVerTodas = new JButton();

        botonVerTodas.setBounds(258, 284, 88, 35);
        configurarBoton(botonVerTodas);

        botonVerTodas.addActionListener(
                e -> mostrarTodasLasCuentas()
        );

        fondo.add(botonVerTodas);


        // ===== MOVIMIENTOS RECIENTES =====

        JPanel panelMovimientos = new JPanel();

        panelMovimientos.setLayout(
                new BoxLayout(
                        panelMovimientos,
                        BoxLayout.Y_AXIS
                )
        );

        panelMovimientos.setOpaque(false);
        panelMovimientos.setBounds(
                50, 420, 275, 95
        );

        List<Transaccion> movimientos =
                sistema.consultarHistorial();

        if (movimientos.isEmpty()) {

            JLabel vacio = new JLabel(
                    "Aún no hay movimientos."
            );

            vacio.setFont(
                    new Font("SansSerif", Font.PLAIN, 12)
            );

            vacio.setForeground(Color.GRAY);

            panelMovimientos.add(vacio);

        } else {

            // Mostrar los tres movimientos
            // más recientes.

            int contador = 0;

            for (int i = movimientos.size() - 1;
                    i >= 0 && contador < 3;
                    i--) {

                Transaccion transaccion =
                        movimientos.get(i);

                String monto = String.format(
                        Locale.forLanguageTag("es-CO"),
                        "%,.0f",
                        transaccion.getMonto()
                );

                JLabel movimiento = new JLabel(
                        transaccion.getTipo()
                        + " - $ " + monto
                        + " - "
                        + transaccion.consultarEstado()
                );

                movimiento.setFont(
                        new Font(
                                "SansSerif",
                                Font.PLAIN,
                                11
                        )
                );

                movimiento.setForeground(
                        Color.DARK_GRAY
                );

                panelMovimientos.add(movimiento);

                panelMovimientos.add(
                        Box.createVerticalStrut(9)
                );

                contador++;
            }
        }

        fondo.add(panelMovimientos);


        // ===== BOTÓN VER HISTORIAL =====

        JButton botonVerHistorial = new JButton();

        botonVerHistorial.setBounds(
                260, 375, 86, 30
        );

        configurarBoton(botonVerHistorial);

        botonVerHistorial.addActionListener(
                e -> abrirHistorial.run()
        );

        fondo.add(botonVerHistorial);


        // ===== NAVEGACIÓN INFERIOR =====

        // BOTÓN OPERACIONES

        JButton botonOperaciones = new JButton();

        botonOperaciones.setBounds(
                80, 549, 66, 55
        );

        configurarBoton(botonOperaciones);

        botonOperaciones.addActionListener(
                e -> abrirOperaciones.run()
        );

        fondo.add(botonOperaciones);


        // BOTÓN HISTORIAL

        JButton botonHistorial = new JButton();

        botonHistorial.setBounds(
                154, 549, 62, 55
        );

        configurarBoton(botonHistorial);

        botonHistorial.addActionListener(
                e -> abrirHistorial.run()
        );

        fondo.add(botonHistorial);


        // BOTÓN SEGURIDAD

        JButton botonSeguridad = new JButton();

        botonSeguridad.setBounds(
                220, 549, 65, 55
        );

        configurarBoton(botonSeguridad);

        botonSeguridad.addActionListener(
                e -> abrirSeguridad.run()
        );

        fondo.add(botonSeguridad);


        // BOTÓN PERFIL

        JButton botonPerfil = new JButton();

        botonPerfil.setBounds(
                290, 549, 60, 55
        );

        configurarBoton(botonPerfil);

        botonPerfil.addActionListener(
                e -> abrirPerfil.run()
        );

        fondo.add(botonPerfil);
    }


    // ===== CONFIGURAR BOTONES INVISIBLES =====

    private void configurarBoton(JButton boton) {

        boton.setOpaque(false);
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);

        boton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );
    }


    // ===== VENTANA MIS CUENTAS =====

    private void mostrarTodasLasCuentas() {

        // CREAR VENTANA

        JDialog dialogo = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                Dialog.ModalityType.APPLICATION_MODAL
        );

        dialogo.setUndecorated(true);
        dialogo.setSize(330, 330);
        dialogo.setResizable(false);


        // IMAGEN DE LA VENTANA

        URL ruta = getClass().getResource(
                "/imagenes/mis_cuentas.png"
        );

        if (ruta == null) {
            throw new IllegalStateException(
                    "No se encontró mis_cuentas.png"
            );
        }

        Image imagen = new ImageIcon(ruta)
                .getImage()
                .getScaledInstance(
                        330, 330, Image.SCALE_SMOOTH
                );

        JLabel fondo = new JLabel(
                new ImageIcon(imagen)
        );

        fondo.setLayout(null);
        dialogo.setContentPane(fondo);


        // BOTÓN CERRAR

        JButton cerrar = new JButton();

        cerrar.setBounds(280, 35, 35, 35);
        configurarBoton(cerrar);

        cerrar.addActionListener(
                e -> dialogo.dispose()
        );

        fondo.add(cerrar);


        // OBTENER CUENTAS DEL USUARIO

        List<CuentaBancaria> cuentas =
                sistema.consultarCuentas();


        // CONTENEDOR DE LAS CUENTAS

        JPanel contenido = new JPanel();

        contenido.setLayout(
                new BoxLayout(
                        contenido,
                        BoxLayout.Y_AXIS
                )
        );

        contenido.setBackground(Color.WHITE);


        // RECORRER LAS CUENTAS

        for (CuentaBancaria cuenta : cuentas) {

            JPanel fila = new JPanel(
                    new BorderLayout()
            );

            fila.setBackground(Color.WHITE);

            fila.setMaximumSize(
                    new Dimension(280, 65)
            );

            fila.setPreferredSize(
                    new Dimension(280, 65)
            );

            fila.setBorder(
                    BorderFactory.createEmptyBorder(
                            10, 0, 10, 0
                    )
            );


            // INFORMACIÓN DE LA CUENTA

            JPanel informacion = new JPanel(
                    new GridLayout(2, 1)
            );

            informacion.setOpaque(false);

            JLabel tipo = new JLabel(
                    cuenta.getClass().getSimpleName()
            );

            tipo.setFont(
                    new Font(
                            "SansSerif",
                            Font.BOLD,
                            12
                    )
            );

            JLabel numero = new JLabel(
                    cuenta.getNumeroCuenta()
            );

            numero.setFont(
                    new Font(
                            "SansSerif",
                            Font.PLAIN,
                            11
                    )
            );

            numero.setForeground(Color.GRAY);

            informacion.add(tipo);
            informacion.add(numero);


            // SALDO DE LA CUENTA

            String saldo = String.format(
                    Locale.forLanguageTag("es-CO"),
                    "%,.2f",
                    cuenta.consultarSaldo()
            );

            JLabel etiquetaSaldo = new JLabel(
                    "$ " + saldo
            );

            etiquetaSaldo.setFont(
                    new Font(
                            "SansSerif",
                            Font.BOLD,
                            11
                    )
            );

            fila.add(
                    informacion,
                    BorderLayout.WEST
            );

            fila.add(
                    etiquetaSaldo,
                    BorderLayout.EAST
            );

            contenido.add(fila);
        }


        // ===== DESPLAZAMIENTO DE CUENTAS =====

        JScrollPane desplazamiento =
                new JScrollPane(contenido);

        desplazamiento.setBounds(
                25, 85, 280, 225
        );

        desplazamiento.setBorder(null);

        desplazamiento.getViewport()
                .setBackground(Color.WHITE);

        desplazamiento.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        fondo.add(desplazamiento);


        // ===== MOSTRAR VENTANA =====

        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }
}


