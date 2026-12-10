package poo.origin.gui;

import java.awt.*;
import java.net.URL;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxUI;

import poo.origin.SistemaOrigin;
import poo.origin.Transaccion;

public class PantallaHistorial extends JPanel {

    private final SistemaOrigin sistema;

    private JComboBox<String> filtroTipo;
    private JComboBox<String> filtroEstado;

    private JPanel panelMovimientos;

    public PantallaHistorial(
            SistemaOrigin sistema,
            Runnable abrirInicio,
            Runnable abrirOperaciones,
            Runnable abrirSeguridad,
            Runnable abrirPerfil) {

        this.sistema = sistema;

        setPreferredSize(new Dimension(353, 615));
        setLayout(new BorderLayout());

        // ===== IMAGEN DE FONDO =====

        URL ruta = getClass().getResource(
                "/imagenes/historial.png"
        );

        if (ruta == null) {
            throw new IllegalStateException(
                    "No se encontró historial.png"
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


        // ===== PERFIL SUPERIOR =====

        JButton perfilSuperior = crearBotonInvisible(
                298, 15, 37, 37,
                abrirPerfil
        );

        fondo.add(perfilSuperior);


        // ===== FILTRO TIPO =====

        filtroTipo = new JComboBox<>(new String[]{
            "Todas",
            "Depósitos",
            "Retiros",
            "Transferencias"
        });

        filtroTipo.setBounds(34, 186, 133, 23);

        estilizarFiltro(filtroTipo);

        fondo.add(filtroTipo);


        // ===== FILTRO ESTADO =====

        filtroEstado = new JComboBox<>(new String[]{
            "Todos",
            "Exitosas",
            "Rechazadas",
            "Canceladas",
            "Pendientes"
        });

        filtroEstado.setBounds(186, 186, 133, 23);

        estilizarFiltro(filtroEstado);

        fondo.add(filtroEstado);


        // ===== PANEL DE MOVIMIENTOS =====

        panelMovimientos = new JPanel();

        panelMovimientos.setLayout(
                new BoxLayout(
                        panelMovimientos,
                        BoxLayout.Y_AXIS
                )
        );

        panelMovimientos.setOpaque(false);


        // ===== DESPLAZAMIENTO =====

        JScrollPane scroll = new JScrollPane(
                panelMovimientos
        );

        scroll.setBounds(29, 220, 295, 292);

        scroll.setBorder(
                BorderFactory.createEmptyBorder()
        );

        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        scroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scroll.getVerticalScrollBar()
                .setUnitIncrement(12);

        fondo.add(scroll);


        // ===== EVENTOS DE LOS FILTROS =====

        filtroTipo.addActionListener(
                e -> cargarMovimientos()
        );

        filtroEstado.addActionListener(
                e -> cargarMovimientos()
        );


        // ===== NAVEGACIÓN INFERIOR =====

        fondo.add(crearBotonInvisible(
                13, 549, 62, 55,
                abrirInicio
        ));

        fondo.add(crearBotonInvisible(
                80, 549, 66, 55,
                abrirOperaciones
        ));

        fondo.add(crearBotonInvisible(
                220, 549, 65, 55,
                abrirSeguridad
        ));

        fondo.add(crearBotonInvisible(
                290, 549, 60, 55,
                abrirPerfil
        ));


        // ===== CARGAR HISTORIAL =====

        cargarMovimientos();
    }


    // ===== ESTILO DE LOS FILTROS =====

    private void estilizarFiltro(
            JComboBox<String> filtro) {

        filtro.setUI(new BasicComboBoxUI() {

            @Override
            protected JButton createArrowButton() {

                JButton flecha = new JButton("⌄");

                flecha.setFont(
                        new Font("SansSerif", Font.PLAIN, 14)
                );

                flecha.setForeground(Color.BLACK);

                flecha.setOpaque(false);
                flecha.setContentAreaFilled(false);
                flecha.setBorderPainted(false);
                flecha.setFocusPainted(false);

                flecha.setBorder(
                        BorderFactory.createEmptyBorder()
                );

                flecha.setPreferredSize(
                        new Dimension(18, 20)
                );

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

                // No pintar el fondo del filtro.
            }
        });

        filtro.setFont(
                new Font("SansSerif", Font.PLAIN, 11)
        );

        filtro.setForeground(Color.BLACK);
        filtro.setBackground(Color.WHITE);

        filtro.setOpaque(false);
        filtro.setFocusable(false);

        filtro.setBorder(
                BorderFactory.createEmptyBorder()
        );

        filtro.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        filtro.setRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> lista,
                    Object valor,
                    int indice,
                    boolean seleccionado,
                    boolean foco) {

                JLabel etiqueta = (JLabel)
                        super.getListCellRendererComponent(
                                lista,
                                valor,
                                indice,
                                seleccionado,
                                foco
                        );

                etiqueta.setFont(
                        new Font("SansSerif", Font.PLAIN, 11)
                );

                etiqueta.setForeground(Color.BLACK);

                etiqueta.setBorder(
                        BorderFactory.createEmptyBorder(
                                2, 5, 2, 5
                        )
                );

                if (indice == -1) {

                    etiqueta.setOpaque(false);

                } else {

                    etiqueta.setOpaque(true);

                    etiqueta.setBackground(
                            seleccionado
                            ? new Color(235, 235, 235)
                            : Color.WHITE
                    );
                }

                return etiqueta;
            }
        });
    }


    // ===== CARGAR MOVIMIENTOS =====

    private void cargarMovimientos() {

        panelMovimientos.removeAll();

        int cantidad = 0;

        for (Transaccion transaccion
                : sistema.consultarHistorial()) {

            if (cumpleFiltroTipo(transaccion)
                    && cumpleFiltroEstado(transaccion)) {

                panelMovimientos.add(
                        crearMovimiento(transaccion)
                );

                cantidad++;
            }
        }

        if (cantidad == 0) {

            JLabel mensaje = new JLabel(
                    "No hay movimientos registrados."
            );

            mensaje.setFont(
                    new Font("SansSerif", Font.PLAIN, 11)
            );

            mensaje.setForeground(
                    new Color(140, 140, 140)
            );

            mensaje.setAlignmentX(
                    Component.CENTER_ALIGNMENT
            );

            panelMovimientos.add(
                    Box.createVerticalStrut(30)
            );

            panelMovimientos.add(mensaje);
        }

        panelMovimientos.revalidate();
        panelMovimientos.repaint();
    }


    // ===== VALIDAR FILTRO DE TIPO =====

    private boolean cumpleFiltroTipo(
            Transaccion transaccion) {

        int opcion = filtroTipo.getSelectedIndex();

        switch (opcion) {

            case 1:
                return "DEPOSITO".equals(
                        transaccion.getTipo()
                );

            case 2:
                return "RETIRO".equals(
                        transaccion.getTipo()
                );

            case 3:
                return "TRANSFERENCIA".equals(
                        transaccion.getTipo()
                );

            default:
                return true;
        }
    }


    // ===== VALIDAR FILTRO DE ESTADO =====

    private boolean cumpleFiltroEstado(
            Transaccion transaccion) {

        int opcion = filtroEstado.getSelectedIndex();

        switch (opcion) {

            case 1:
                return "EXITOSA".equals(
                        transaccion.consultarEstado()
                );

            case 2:
                return "RECHAZADA".equals(
                        transaccion.consultarEstado()
                );

            case 3:
                return "CANCELADA".equals(
                        transaccion.consultarEstado()
                );

            case 4:
                return "PENDIENTE".equals(
                        transaccion.consultarEstado()
                );

            default:
                return true;
        }
    }


    // ===== DISEÑO DE CADA MOVIMIENTO =====

    private JPanel crearMovimiento(
            Transaccion transaccion) {

        JPanel movimiento = new JPanel(
                new BorderLayout(5, 5)
        );

        movimiento.setOpaque(false);

        movimiento.setPreferredSize(
                new Dimension(280, 60)
        );

        movimiento.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 60)
        );

        movimiento.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                0, 0, 1, 0,
                                new Color(230, 230, 230)
                        ),
                        BorderFactory.createEmptyBorder(
                                8, 5, 8, 5
                        )
                )
        );


        // INFORMACIÓN DEL MOVIMIENTO

        JPanel informacion = new JPanel();

        informacion.setOpaque(false);

        informacion.setLayout(
                new BoxLayout(
                        informacion,
                        BoxLayout.Y_AXIS
                )
        );

        JLabel tipo = new JLabel(
                obtenerNombreTipo(
                        transaccion.getTipo()
                )
        );

        tipo.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        tipo.setForeground(Color.BLACK);


        DateTimeFormatter formatoFecha =
                DateTimeFormatter.ofPattern(
                        "dd/MM/yyyy - HH:mm"
                );

        JLabel fecha = new JLabel(
                transaccion.getFecha()
                        .format(formatoFecha)
        );

        fecha.setFont(
                new Font("SansSerif", Font.PLAIN, 9)
        );

        fecha.setForeground(Color.GRAY);

        informacion.add(tipo);
        informacion.add(Box.createVerticalStrut(5));
        informacion.add(fecha);


        // MONTO Y ESTADO

        JPanel detalles = new JPanel();

        detalles.setOpaque(false);

        detalles.setLayout(
                new BoxLayout(
                        detalles,
                        BoxLayout.Y_AXIS
                )
        );

        NumberFormat formatoMonto =
                NumberFormat.getCurrencyInstance(
                        new Locale("es", "CO")
                );

        formatoMonto.setMaximumFractionDigits(0);

        JLabel monto = new JLabel(
                formatoMonto.format(
                        transaccion.getMonto()
                )
        );

        monto.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        monto.setForeground(Color.BLACK);

        monto.setAlignmentX(
                Component.RIGHT_ALIGNMENT
        );

        JLabel estado = new JLabel(
                transaccion.consultarEstado()
        );

        estado.setFont(
                new Font("SansSerif", Font.PLAIN, 9)
        );

        estado.setForeground(Color.GRAY);

        estado.setAlignmentX(
                Component.RIGHT_ALIGNMENT
        );

        detalles.add(monto);
        detalles.add(Box.createVerticalStrut(5));
        detalles.add(estado);

        movimiento.add(
                informacion,
                BorderLayout.CENTER
        );

        movimiento.add(
                detalles,
                BorderLayout.EAST
        );

        return movimiento;
    }


    // ===== NOMBRE DE LA OPERACIÓN =====

    private String obtenerNombreTipo(String tipo) {

        switch (tipo) {

            case "DEPOSITO":
                return "Depósito";

            case "RETIRO":
                return "Retiro";

            case "TRANSFERENCIA":
                return "Transferencia";

            default:
                return tipo;
        }
    }


    // ===== BOTONES INVISIBLES =====

    private JButton crearBotonInvisible(
            int x,
            int y,
            int ancho,
            int alto,
            Runnable accion) {

        JButton boton = new JButton();

        boton.setBounds(x, y, ancho, alto);

        boton.setOpaque(false);
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);

        boton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        boton.addActionListener(
                e -> accion.run()
        );

        return boton;
    }
}