/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package poo.origin.gui;
import java.awt.*;
import java.net.URL;
import java.util.List;
import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxUI;

import poo.origin.SistemaOrigin;
import poo.origin.CuentaBancaria;
import poo.origin.Transaccion;

public class PantallaOperaciones extends JPanel {

    private static final int ANCHO = 353;
    private static final int ALTO = 615;

    private final SistemaOrigin sistema;
    private JLabel fondo;
    private JLabel modalOperacion;

    // ===== CONSTRUCTOR =====

    public PantallaOperaciones(
            SistemaOrigin sistema,
            Runnable abrirInicio,
            Runnable abrirHistorial,
            Runnable abrirSeguridad,
            Runnable abrirPerfil) {

        this.sistema = sistema;

        setPreferredSize(new Dimension(ANCHO, ALTO));
        setLayout(new BorderLayout());

        // ===== IMAGEN PRINCIPAL =====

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
                        ANCHO, ALTO, Image.SCALE_SMOOTH
                );

        fondo = new JLabel(new ImageIcon(imagen));
        fondo.setLayout(null);

        add(fondo, BorderLayout.CENTER);

        // ===== BOTÓN DEPOSITAR =====

        JButton depositar = new JButton();

        depositar.setBounds(19, 109, 101, 62);
        configurarBoton(depositar);

        depositar.addActionListener(
                e -> mostrarOperacion("DEPOSITO")
        );

        fondo.add(depositar);

        // ===== BOTÓN RETIRAR =====

        JButton retirar = new JButton();

        retirar.setBounds(127, 109, 101, 62);
        configurarBoton(retirar);

        retirar.addActionListener(
                e -> mostrarOperacion("RETIRO")
        );

        fondo.add(retirar);

        // ===== BOTÓN TRANSFERIR =====

        JButton transferir = new JButton();

        transferir.setBounds(234, 109, 101, 62);
        configurarBoton(transferir);

        transferir.addActionListener(
                e -> mostrarOperacion("TRANSFERENCIA")
        );

        fondo.add(transferir);

        // ===== NAVEGACIÓN INFERIOR =====

        crearBotonNavegacion(
                13, 549, 62, 55, abrirInicio
        );

        crearBotonNavegacion(
                154, 549, 62, 55, abrirHistorial
        );

        crearBotonNavegacion(
                220, 549, 65, 55, abrirSeguridad
        );

        crearBotonNavegacion(
                290, 549, 60, 55, abrirPerfil
        );

        // ===== PANEL FLOTANTE =====

        modalOperacion = new JLabel();

        modalOperacion.setLayout(null);
        modalOperacion.setVisible(false);

        fondo.add(modalOperacion);
        fondo.setComponentZOrder(modalOperacion, 0);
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

    // ===== NAVEGACIÓN =====

    private void crearBotonNavegacion(
            int x,
            int y,
            int ancho,
            int alto,
            Runnable accion) {

        JButton boton = new JButton();

        boton.setBounds(x, y, ancho, alto);

        configurarBoton(boton);

        boton.addActionListener(
                e -> accion.run()
        );

        fondo.add(boton);
    }

    // ===== ABRIR OPERACIÓN =====

    private void mostrarOperacion(String tipo) {

        String imagenOperacion;

        switch (tipo) {

            case "DEPOSITO":

                imagenOperacion =
                        "/imagenes/deposito.png";
                break;

            case "RETIRO":

                imagenOperacion =
                        "/imagenes/retiro.png";
                break;

            case "TRANSFERENCIA":

                imagenOperacion =
                        "/imagenes/transferencia.png";
                break;

            default:
                return;
        }

        URL ruta = getClass().getResource(
                imagenOperacion
        );

        if (ruta == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "No se encontró " + imagenOperacion
            );

            return;
        }

        ImageIcon original = new ImageIcon(ruta);

        int anchoOriginal = original.getIconWidth();
        int altoOriginal = original.getIconHeight();

        if (anchoOriginal <= 0 || altoOriginal <= 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo cargar la imagen."
            );

            return;
        }

        // ===== ESCALAR IMAGEN =====

        int altoModal = (int) Math.round(
                (double) altoOriginal * ANCHO
                / anchoOriginal
        );

        altoModal = Math.min(altoModal, 460);

        Image imagen = original.getImage()
                .getScaledInstance(
                        ANCHO,
                        altoModal,
                        Image.SCALE_SMOOTH
                );

        modalOperacion.removeAll();

        modalOperacion.setIcon(
                new ImageIcon(imagen)
        );

        modalOperacion.setBounds(
                0,
                ALTO - altoModal,
                ANCHO,
                altoModal
        );

        // ===== BOTÓN CERRAR =====

        JButton cerrar = new JButton();

        cerrar.setBounds(
                300, 18, 45, 45
        );

        configurarBoton(cerrar);

        cerrar.addActionListener(e -> {

            modalOperacion.setVisible(false);
            fondo.repaint();

        });

        modalOperacion.add(cerrar);

        // ===== CUENTAS REALES =====

        List<CuentaBancaria> cuentas =
                sistema.consultarCuentas();

        // ===== CAMPO MONTO =====

        int yMonto;

        if (tipo.equals("TRANSFERENCIA")) {

            yMonto = 105;

        } else {

            yMonto = 151;
        }

        JPanel panelMonto = new JPanel(null);

        panelMonto.setBounds(
                26, yMonto, 300, 40
        );

        panelMonto.setBackground(
                new Color(240, 239, 242)
        );

        // ===== SÍMBOLO DE PESOS =====

        JLabel simbolo = new JLabel("$");

        simbolo.setBounds(
                10, 0, 24, 40
        );

        simbolo.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        15
                )
        );

        simbolo.setForeground(Color.DARK_GRAY);

        panelMonto.add(simbolo);

        // ===== ENTRADA DEL MONTO =====

        JTextField campoMonto = new JTextField();

        campoMonto.setBounds(
                35, 0, 260, 40
        );

        campoMonto.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        15
                )
        );

        campoMonto.setBackground(
                new Color(240, 239, 242)
        );

        campoMonto.setForeground(Color.BLACK);
        campoMonto.setBorder(null);

        campoMonto.setToolTipText(
                "Ingresa solo números, sin separadores"
        );

        panelMonto.add(campoMonto);

        modalOperacion.add(panelMonto);

        // ===== SELECTORES DE CUENTAS =====

        JComboBox<String> selectorOrigen = null;
        JComboBox<String> selectorDestino = null;

        if (tipo.equals("DEPOSITO")) {

            selectorDestino = crearSelector(
                    cuentas,
                    29, 240, 295, 51
            );

            modalOperacion.add(selectorDestino);

        } else if (tipo.equals("RETIRO")) {

            selectorOrigen = crearSelector(
                    cuentas,
                    29, 238, 295, 51
            );

            modalOperacion.add(selectorOrigen);

        } else {

            selectorOrigen = crearSelector(
                    cuentas,
                    24, 181, 305, 45
            );

            selectorDestino = crearSelector(
                    cuentas,
                    24, 264, 305, 45
            );

            if (cuentas.size() > 1) {

                selectorDestino.setSelectedIndex(1);
            }

            modalOperacion.add(selectorOrigen);
            modalOperacion.add(selectorDestino);
        }

        // ===== REFERENCIAS PARA EVENTOS =====

        final JComboBox<String> origenFinal =
                selectorOrigen;

        final JComboBox<String> destinoFinal =
                selectorDestino;

        // ===== BOTÓN CONTINUAR =====

        int yContinuar;

        switch (tipo) {

            case "DEPOSITO":

                yContinuar = 328;
                break;

            case "RETIRO":

                yContinuar = 314;
                break;

            default:

                yContinuar = 342;
                break;
        }

        JButton continuar = new JButton();

        continuar.setBounds(
                17, yContinuar, 319, 45
        );

        configurarBoton(continuar);

        continuar.addActionListener(e ->
                validarOperacion(
                        tipo,
                        campoMonto.getText(),
                        cuentas,
                        origenFinal,
                        destinoFinal
                )
        );

        modalOperacion.add(continuar);

        // ===== MOSTRAR PANEL =====

        modalOperacion.setVisible(true);

        fondo.setComponentZOrder(
                modalOperacion, 0
        );

        modalOperacion.revalidate();
        fondo.repaint();

        campoMonto.requestFocusInWindow();
    }

    // ===== SELECTOR DE CUENTAS PERSONALIZADO =====

    private JComboBox<String> crearSelector(
            List<CuentaBancaria> cuentas,
            int x,
            int y,
            int ancho,
            int alto) {

        // COLOR DEL FONDO DE LOS PNG DE ORIGIN

        Color colorFondo = new Color(
                240, 239, 242
        );

        JComboBox<String> selector =
                new JComboBox<>();

        // ===== AGREGAR CUENTAS REALES =====

        for (CuentaBancaria cuenta : cuentas) {

            selector.addItem(
                    cuenta.getClass().getSimpleName()
                    + " - "
                    + cuenta.getNumeroCuenta()
            );
        }

        if (cuentas.isEmpty()) {

            selector.addItem(
                    "Sin cuentas disponibles"
            );

            selector.setEnabled(false);
        }

        selector.setBounds(
                x, y, ancho, alto
        );

        selector.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        12
                )
        );

        selector.setBackground(colorFondo);

        selector.setForeground(Color.BLACK);

        // ===== QUITAR FONDO Y BORDE EXTERNO =====

        selector.setOpaque(false);

        selector.setBorder(
                BorderFactory.createEmptyBorder()
        );

        selector.setFocusable(false);

        // ===== ELIMINAR RECUADRO DEL SISTEMA =====

        selector.setUI(new BasicComboBoxUI() {

            @Override
            protected JButton createArrowButton() {

                JButton flecha = new JButton();

                flecha.setOpaque(false);
                flecha.setContentAreaFilled(false);
                flecha.setBorderPainted(false);
                flecha.setFocusPainted(false);

                flecha.setCursor(
                        new Cursor(Cursor.HAND_CURSOR)
                );

                return flecha;
            }

            @Override
            public void paintCurrentValueBackground(
                    Graphics g,
                    Rectangle bounds,
                    boolean hasFocus) {

                // No dibujar el recuadro predeterminado.
            }
        });

        // ===== PERSONALIZAR TEXTO DE CUENTAS =====

        selector.setRenderer(
                new DefaultListCellRenderer() {

                    @Override
                    public Component
                            getListCellRendererComponent(
                                    JList<?> list,
                                    Object value,
                                    int index,
                                    boolean isSelected,
                                    boolean cellHasFocus) {

                        JLabel etiqueta = (JLabel)
                                super.getListCellRendererComponent(
                                        list,
                                        value,
                                        index,
                                        isSelected,
                                        false
                                );

                        etiqueta.setOpaque(true);

                        if (index >= 0 && isSelected) {

                            etiqueta.setBackground(
                                    new Color(222, 222, 224)
                            );

                        } else {

                            etiqueta.setBackground(
                                    colorFondo
                            );
                        }

                        etiqueta.setForeground(
                                Color.BLACK
                        );

                        etiqueta.setFont(
                                new Font(
                                        "SansSerif",
                                        Font.PLAIN,
                                        12
                                )
                        );

                        etiqueta.setBorder(
                                BorderFactory.createEmptyBorder(
                                        0, 12, 0, 0
                                )
                        );

                        return etiqueta;
                    }
                }
        );

        return selector;
    }

    // ===== VALIDAR FORMULARIO =====

    private void validarOperacion(
            String tipo,
            String textoMonto,
            List<CuentaBancaria> cuentas,
            JComboBox<String> selectorOrigen,
            JComboBox<String> selectorDestino) {

        // ===== COMPROBAR SESIÓN =====

        if (!sistema.haySesionActiva()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Debes iniciar sesión."
            );

            return;
        }

        // ===== COMPROBAR CUENTAS =====

        if (cuentas.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "No hay cuentas disponibles."
            );

            return;
        }

        // ===== VALIDAR MONTO =====

        String texto = textoMonto.trim();

        if (!texto.matches("[0-9]+")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Ingresa un monto válido.\n"
                    + "Ejemplo: 50000"
            );

            return;
        }

        double monto;

        try {

            monto = Double.parseDouble(texto);

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "El monto ingresado es inválido."
            );

            return;
        }

        if (!Double.isFinite(monto) || monto <= 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "El monto debe ser mayor que cero."
            );

            return;
        }

        // ===== CUENTAS SELECCIONADAS =====

        CuentaBancaria origen = null;
        CuentaBancaria destino = null;

        if (selectorOrigen != null) {

            int indiceOrigen =
                    selectorOrigen.getSelectedIndex();

            if (indiceOrigen < 0
                    || indiceOrigen >= cuentas.size()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Selecciona una cuenta de origen."
                );

                return;
            }

            origen = cuentas.get(indiceOrigen);
        }

        if (selectorDestino != null) {

            int indiceDestino =
                    selectorDestino.getSelectedIndex();

            if (indiceDestino < 0
                    || indiceDestino >= cuentas.size()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Selecciona una cuenta de destino."
                );

                return;
            }

            destino = cuentas.get(indiceDestino);
        }

        // ===== VALIDAR TRANSFERENCIA =====

        if (tipo.equals("TRANSFERENCIA")
                && origen == destino) {

            JOptionPane.showMessageDialog(
                    this,
                    "La cuenta de origen y destino "
                    + "deben ser diferentes."
            );

            return;
        }

        // ===== RESUMEN DE LA OPERACIÓN =====

        String resumen =
                "Tipo: " + tipo
                + "\nMonto: $ " + textoMonto;

        if (origen != null) {

            resumen +=
                    "\nOrigen: "
                    + origen.getNumeroCuenta();
        }

        if (destino != null) {

            resumen +=
                    "\nDestino: "
                    + destino.getNumeroCuenta();
        }

        // ===== CONFIRMAR OPERACIÓN =====

        int confirmacion =
                JOptionPane.showConfirmDialog(
                        this,
                        resumen + "\n\n¿Deseas continuar?",
                        "Confirmar operación",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );

        if (confirmacion != JOptionPane.YES_OPTION) {

            return;
        }

        // ===== FACTORES DE SEGURIDAD REQUERIDOS =====

        List<String> factoresRequeridos =
                sistema.obtenerFactoresRequeridos(
                        tipo, monto
                );

        // ===== AUTENTICACIÓN MULTIFACTOR =====

        List<String> factoresPresentados =
                DialogoAutenticacion.solicitarFactores(
                        this,
                        factoresRequeridos
                );

        // ===== COMPROBAR AUTENTICACIÓN COMPLETA =====

        if (!factoresPresentados.containsAll(
                factoresRequeridos)) {

            JOptionPane.showMessageDialog(
                    this,
                    "La autenticación fue cancelada "
                    + "o quedó incompleta.",
                    "Operación cancelada",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // ===== EJECUTAR OPERACIÓN =====

        Transaccion transaccion =
                sistema.realizarOperacion(
                        tipo,
                        monto,
                        origen,
                        destino,
                        factoresPresentados
                );

        // ===== RESULTADO DE LA TRANSACCIÓN =====

        if ("EXITOSA".equals(
                transaccion.consultarEstado())) {

            JOptionPane.showMessageDialog(
                    this,
                    "Operación realizada correctamente.\n"
                    + "Referencia: "
                    + transaccion.getIdTransaccion(),
                    "Operación exitosa",
                    JOptionPane.INFORMATION_MESSAGE
            );

            modalOperacion.setVisible(false);

            fondo.repaint();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "La operación fue rechazada.\n"
                    + "Verifica las condiciones de tus cuentas.",
                    "Operación rechazada",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }
}


