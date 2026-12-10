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
import java.util.function.Consumer;
import poo.origin.SistemaOrigin;
import poo.origin.CuentaBancaria;
import poo.origin.CuentaAhorros;
import poo.origin.CuentaCorriente;
import poo.origin.CuentaInversion;
import poo.origin.Transaccion;

public class PantallaInicio extends JPanel {

    // ===== ATRIBUTOS =====

    private final SistemaOrigin sistema;

    private JLabel etiquetaSaldo;
    private JLabel etiquetaSaldoCuenta;

    private boolean saldoVisible = true;

    private final Color gris = new Color(100, 100, 100);

    private final Locale formatoColombia =
            Locale.forLanguageTag("es-CO");


    // ===== CONSTRUCTOR =====

    public PantallaInicio(
            SistemaOrigin sistema,
            Runnable abrirOperaciones,
            Consumer<String> abrirOperacionDirecta,
            Runnable abrirHistorial,
            Runnable abrirSeguridad,
            Runnable abrirPerfil) {

        this.sistema = sistema;

        setPreferredSize(new Dimension(353, 615));
        setLayout(new BorderLayout());


        // ===== IMAGEN DE FONDO =====

        JLabel fondo = cargarFondo(
                "/imagenes/inicio.png", 353, 615
        );

        add(fondo, BorderLayout.CENTER);


        // ===== INFORMACION FINANCIERA =====

        configurarSaldoTotal(fondo);
        configurarPrimeraCuenta(fondo);
        configurarMovimientos(fondo);


        // ===== BOTON OCULTAR SALDO =====

        agregarBoton(
                fondo, "Mostrar u ocultar saldo",
                294, 78, 34, 30,
                this::alternarSaldo
        );


        // ===== BOTON PERFIL SUPERIOR =====

        agregarBoton(
                fondo, "Mi perfil",
                298, 18, 40, 38,
                abrirPerfil
        );


        // ===== ACCESOS RAPIDOS =====
        // Los tres accesos llevan a Operaciones.
        // La seleccion directa del tipo de operacion
        // se coordinara con el responsable de integracion.

        agregarBoton(
                fondo, "Depositar",
                15, 202, 104, 64,
                () -> abrirOperacionDirecta.accept("DEPOSITO")
        );

        agregarBoton(
                fondo, "Retirar",
                124, 202, 104, 64,
                () -> abrirOperacionDirecta.accept("RETIRO")
        );

        agregarBoton(
                fondo, "Transferir",
                234, 202, 104, 64,
                () -> abrirOperacionDirecta.accept("TRANSFERENCIA")
        );


        // ===== BOTON VER TODAS LAS CUENTAS =====

        agregarBoton(
                fondo, "Ver todas las cuentas",
                260, 284, 74, 29,
                this::mostrarTodasLasCuentas
        );


        // ===== ABRIR MIS CUENTAS DESDE LA TARJETA =====

        agregarBoton(
                fondo, "Consultar cuentas",
                28, 314, 300, 40,
                this::mostrarTodasLasCuentas
        );


        // ===== BOTON VER HISTORIAL =====

        agregarBoton(
                fondo, "Ver historial",
                255, 375, 75, 31,
                abrirHistorial
        );


        // ===== NAVEGACION INFERIOR =====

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

        agregarBoton(
                fondo, "Perfil",
                290, 549, 60, 55,
                abrirPerfil
        );
    }


    // ===== CARGAR IMAGEN DE FONDO =====

    private JLabel cargarFondo(
            String archivo, int ancho, int alto) {

        URL ruta = getClass().getResource(archivo);

        if (ruta == null) {

            throw new IllegalStateException(
                    "No se encontro " + archivo
            );
        }

        Image imagen = new ImageIcon(ruta)
                .getImage()
                .getScaledInstance(
                        ancho, alto, Image.SCALE_SMOOTH
                );

        JLabel fondo = new JLabel(new ImageIcon(imagen));
        fondo.setLayout(null);

        return fondo;
    }


    // ===== FORMATO MONETARIO =====

    private String formatearDinero(double monto) {

        return "$ " + String.format(
                formatoColombia, "%,.2f", monto
        );
    }


    // ===== IDENTIFICAR TIPO DE CUENTA =====

    private String obtenerTipoCuenta(CuentaBancaria cuenta) {

        if (cuenta instanceof CuentaAhorros) {

            return "Cuenta de ahorros";

        } else if (cuenta instanceof CuentaCorriente) {

            return "Cuenta corriente";

        } else if (cuenta instanceof CuentaInversion) {

            return "Cuenta de inversion";
        }

        return "Cuenta bancaria";
    }


    // ===== SALDO TOTAL =====

    private void configurarSaldoTotal(JLabel fondo) {

        JLabel titulo = new JLabel("Saldo disponible");

        titulo.setBounds(32, 92, 225, 19);
        titulo.setForeground(Color.LIGHT_GRAY);
        titulo.setFont(
                new Font("SansSerif", Font.PLAIN, 11)
        );

        fondo.add(titulo);

        etiquetaSaldo = new JLabel(
                formatearDinero(
                        sistema.consultarSaldoTotal()
                )
        );

        etiquetaSaldo.setBounds(32, 111, 289, 36);
        etiquetaSaldo.setForeground(Color.WHITE);
        etiquetaSaldo.setFont(
                new Font("SansSerif", Font.BOLD, 23)
        );

        fondo.add(etiquetaSaldo);
    }


    // ===== PRIMERA CUENTA BANCARIA =====

    private void configurarPrimeraCuenta(JLabel fondo) {

        List<CuentaBancaria> cuentas =
                sistema.consultarCuentas();

        if (cuentas.isEmpty()) {

            JLabel vacio = new JLabel(
                    "No hay cuentas registradas."
            );

            vacio.setBounds(78, 320, 235, 20);
            vacio.setForeground(gris);
            vacio.setFont(
                    new Font("SansSerif", Font.PLAIN, 11)
            );

            fondo.add(vacio);

            return;
        }

        CuentaBancaria cuenta = cuentas.get(0);

        JLabel etiquetaCuenta = new JLabel(
                obtenerTipoCuenta(cuenta)
                + " - " + cuenta.getNumeroCuenta()
        );

        etiquetaCuenta.setBounds(78, 315, 235, 20);
        etiquetaCuenta.setForeground(Color.BLACK);
        etiquetaCuenta.setFont(
                new Font("SansSerif", Font.BOLD, 11)
        );

        fondo.add(etiquetaCuenta);

        etiquetaSaldoCuenta = new JLabel(
                formatearDinero(cuenta.consultarSaldo())
        );

        etiquetaSaldoCuenta.setBounds(78, 335, 235, 18);
        etiquetaSaldoCuenta.setForeground(gris);
        etiquetaSaldoCuenta.setFont(
                new Font("SansSerif", Font.PLAIN, 11)
        );

        fondo.add(etiquetaSaldoCuenta);
    }


    // ===== MOSTRAR U OCULTAR SALDO =====

    private void alternarSaldo() {

        saldoVisible = !saldoVisible;

        if (saldoVisible) {

            etiquetaSaldo.setText(
                    formatearDinero(
                            sistema.consultarSaldoTotal()
                    )
            );

            List<CuentaBancaria> cuentas =
                    sistema.consultarCuentas();

            if (etiquetaSaldoCuenta != null
                    && !cuentas.isEmpty()) {

                etiquetaSaldoCuenta.setText(
                        formatearDinero(
                                cuentas.get(0).consultarSaldo()
                        )
                );
            }

        } else {

            etiquetaSaldo.setText("$ ********");

            if (etiquetaSaldoCuenta != null) {

                etiquetaSaldoCuenta.setText("$ ********");
            }
        }
    }


    // ===== MOVIMIENTOS RECIENTES =====

    private void configurarMovimientos(JLabel fondo) {

        JPanel panel = new JPanel();

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS)
        );

        panel.setOpaque(false);
        panel.setBounds(30, 415, 293, 100);

        List<Transaccion> movimientos =
                sistema.consultarHistorial();

        if (movimientos.isEmpty()) {

            JLabel vacio = new JLabel(
                    "Aun no hay movimientos."
            );

            vacio.setForeground(gris);
            vacio.setFont(
                    new Font("SansSerif", Font.PLAIN, 12)
            );

            panel.add(vacio);

        } else {

            // Mostrar los tres movimientos mas recientes.

            int contador = 0;

            for (int i = movimientos.size() - 1;
                    i >= 0 && contador < 3;
                    i--) {

                Transaccion transaccion =
                        movimientos.get(i);

                JPanel fila = new JPanel(
                        new BorderLayout(5, 0)
                );

                fila.setOpaque(false);
                fila.setMaximumSize(
                        new Dimension(293, 28)
                );

                JLabel tipo = new JLabel(
                        transaccion.getTipo()
                );

                tipo.setFont(
                        new Font("SansSerif", Font.BOLD, 10)
                );

                JLabel monto = new JLabel(
                        formatearDinero(
                                transaccion.getMonto()
                        )
                );

                monto.setFont(
                        new Font("SansSerif", Font.PLAIN, 11)
                );

                JLabel estado = new JLabel(
                        transaccion.consultarEstado()
                );

                estado.setForeground(gris);
                estado.setFont(
                        new Font("SansSerif", Font.PLAIN, 9)
                );

                JPanel informacion = new JPanel(
                        new GridLayout(2, 1)
                );

                informacion.setOpaque(false);
                informacion.add(tipo);
                informacion.add(estado);

                fila.add(informacion, BorderLayout.WEST);
                fila.add(monto, BorderLayout.EAST);

                panel.add(fila);
                panel.add(Box.createVerticalStrut(5));

                contador++;
            }
        }

        fondo.add(panel);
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


    // ===== INFORMACION ESPECIFICA DE CADA CUENTA =====

    private String obtenerDetalleCuenta(
            CuentaBancaria cuenta) {

        if (cuenta instanceof CuentaAhorros ahorro) {

            return "Meta: "
                    + formatearDinero(
                            ahorro.getMetaAhorro()
                    );

        } else if (cuenta instanceof CuentaCorriente corriente) {

            return "Sobregiro: "
                    + formatearDinero(
                            corriente.getCupoSobregiro()
                    );

        } else if (cuenta instanceof CuentaInversion inversion) {

            return String.format(
                    formatoColombia,
                    "Tasa: %.1f%% | %d dias",
                    inversion.getTasaRendimiento() * 100,
                    inversion.getPlazoDias()
            );
        }

        return cuenta.getEstado();
    }


    // ===== VENTANA MIS CUENTAS =====

    private void mostrarTodasLasCuentas() {

        JDialog dialogo = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                Dialog.ModalityType.APPLICATION_MODAL
        );

        dialogo.setUndecorated(true);
        dialogo.setSize(330, 330);
        dialogo.setResizable(false);

        JLabel fondo = cargarFondo(
                "/imagenes/mis_cuentas.png", 330, 330
        );

        dialogo.setContentPane(fondo);


        // ===== BOTON CERRAR =====

        agregarBoton(
                fondo, "Cerrar",
                280, 35, 35, 35,
                dialogo::dispose
        );


        // ===== CONTENEDOR DE CUENTAS =====

        JPanel contenido = new JPanel();

        contenido.setLayout(
                new BoxLayout(contenido, BoxLayout.Y_AXIS)
        );

        contenido.setOpaque(false);

        List<CuentaBancaria> cuentas =
                sistema.consultarCuentas();

        if (cuentas.isEmpty()) {

            contenido.add(
                    new JLabel("No hay cuentas registradas.")
            );
        }


        // ===== RECORRER LAS CUENTAS =====

        for (CuentaBancaria cuenta : cuentas) {

            JPanel fila = crearFilaCuenta(cuenta);

            contenido.add(fila);
        }


        // ===== DESPLAZAMIENTO DE CUENTAS =====

        JScrollPane desplazamiento =
                new JScrollPane(contenido);

        desplazamiento.setBounds(25, 85, 280, 225);
        desplazamiento.setBorder(null);

        desplazamiento.setOpaque(false);
        desplazamiento.getViewport().setOpaque(false);

        desplazamiento.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        fondo.add(desplazamiento);


        // ===== MOSTRAR VENTANA =====

        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }


    // ===== CREAR FILA DE CUENTA =====

    private JPanel crearFilaCuenta(CuentaBancaria cuenta) {

        JPanel fila = new JPanel(
                new BorderLayout(5, 4)
        );

        fila.setOpaque(false);
        fila.setMaximumSize(new Dimension(280, 73));
        fila.setPreferredSize(new Dimension(280, 73));

        fila.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                0, 0, 1, 0,
                                new Color(225, 225, 225)
                        ),
                        BorderFactory.createEmptyBorder(
                                7, 5, 7, 5
                        )
                )
        );


        // ===== INFORMACION GENERAL =====

        JPanel informacion = new JPanel(
                new GridLayout(2, 1)
        );

        informacion.setOpaque(false);

        JLabel tipo = new JLabel(
                obtenerTipoCuenta(cuenta)
        );

        tipo.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        JLabel numero = new JLabel(
                cuenta.getNumeroCuenta()
                + " | " + cuenta.getEstado()
        );

        numero.setFont(
                new Font("SansSerif", Font.PLAIN, 10)
        );

        numero.setForeground(gris);

        informacion.add(tipo);
        informacion.add(numero);


        // ===== SALDO =====

        JLabel saldo = new JLabel(
                saldoVisible
                ? formatearDinero(cuenta.consultarSaldo())
                : "$ ********"
        );

        saldo.setFont(
                new Font("SansSerif", Font.BOLD, 11)
        );


        // ===== DETALLE SEGUN EL TIPO DE CUENTA =====

        JLabel detalle = new JLabel(
                saldoVisible
                ? obtenerDetalleCuenta(cuenta)
                : "Informacion financiera oculta"
        );

        detalle.setFont(
                new Font("SansSerif", Font.PLAIN, 10)
        );

        detalle.setForeground(gris);


        // ===== ORGANIZAR COMPONENTES =====

        fila.add(informacion, BorderLayout.CENTER);
        fila.add(saldo, BorderLayout.EAST);
        fila.add(detalle, BorderLayout.SOUTH);

        return fila;
    }
}


