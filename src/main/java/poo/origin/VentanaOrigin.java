/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package poo.origin;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author camilo
 */
public class VentanaOrigin extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(VentanaOrigin.class.getName());

    /**
     * Creates new form VentanaOrigin
     */
    public VentanaOrigin() {
    initComponents();
    inicializarOrigin();
    construirInterfaz();
    actualizarDatos();
    }
    
    // ====== ESTILO VISUAL ======

    private static final Color FONDO = new Color(15, 23, 42);
    private static final Color PANEL = new Color(30, 41, 59);
    private static final Color TEXTO = new Color(241, 245, 249);
    private static final Color ACENTO = new Color(45, 212, 191);

    // ====== OBJETOS DE ORIGIN ======

    private Usuario usuario;
    private CuentaBancaria ahorros;
    private CuentaBancaria corriente;
    private CuentaBancaria inversion;

    private HistorialTransacciones historial;
    private GestorTransacciones gestorTransacciones;
    private GestorAutenticacion gestorAutenticacion;

    private LectorHuella lectorHuella;
    private LectorTokenNFC lectorNFC;
    private LectorReconocimientoFacial lectorFacial;

    private CredencialAutenticacion credencialHuella;
    private CredencialAutenticacion credencialNFC;
    private CredencialAutenticacion credencialFacial;

    // ====== COMPONENTES DE LA VENTANA ======

    private JTable tablaCuentas;
    private JTable tablaHistorial;

    private JComboBox<CuentaBancaria> comboOrigen;
    private JComboBox<CuentaBancaria> comboDestino;
    private JComboBox<String> comboOperacion;

    private JTextField campoMonto;
    private JLabel etiquetaEstado;

    // ====== INICIALIZAR SISTEMA ======

    private void inicializarOrigin() {

        Billetera billetera = new Billetera("BILL-001");

        usuario = new Usuario(
                "USR-001",
                "Carlos Rodriguez",
                "carlos@origin.com",
                billetera
        );

        ahorros = new CuentaAhorros(
                "CTA-001", "Carlos Rodriguez", 10000
        );

        corriente = new CuentaCorriente(
                "CTA-002", "Carlos Rodriguez", 2000
        );

        inversion = new CuentaInversion(
                "CTA-003", "Carlos Rodriguez", 0.12, 180
        );

        billetera.agregarCuenta(ahorros);
        billetera.agregarCuenta(corriente);
        billetera.agregarCuenta(inversion);

        historial = new HistorialTransacciones();

        gestorTransacciones = new GestorTransacciones(historial);

        gestorAutenticacion = new GestorAutenticacion(
                new GestorRiesgo()
        );

        lectorHuella = new LectorHuella("LH-001");
        lectorNFC = new LectorTokenNFC("NFC-001");

        lectorFacial = new LectorReconocimientoFacial(
                "LF-001", 90
        );

        LocalDate vencimiento = LocalDate.now().plusDays(30);
        String id = usuario.getIdUsuario();

        credencialHuella = new CredencialAutenticacion(
                id, "HUELLA", "HUELLA-DEMO", vencimiento
        );

        credencialNFC = new CredencialAutenticacion(
                id, "NFC", "NFC-DEMO", vencimiento
        );

        credencialFacial = new CredencialAutenticacion(
                id, "FACIAL", "FACIAL-DEMO",
                vencimiento, 98
        );
    }

    // ====== CONSTRUIR VENTANA ======

    private void construirInterfaz() {

        setTitle("Origin - Billetera Digital");
        setSize(900, 620);
        setMinimumSize(new Dimension(750, 520));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel principal = new JPanel(new BorderLayout(0, 20));
        principal.setBackground(FONDO);
        principal.setBorder(new EmptyBorder(20, 25, 20, 25));

        // Reemplazamos el contenido vacio del formulario.
        setContentPane(principal);

        JLabel titulo = new JLabel("ORIGIN");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 34));
        titulo.setForeground(ACENTO);

        JLabel subtitulo = new JLabel(
                "Billetera digital | " + usuario.getNombre()
        );

        subtitulo.setForeground(TEXTO);

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        cabecera.add(titulo, BorderLayout.WEST);
        cabecera.add(subtitulo, BorderLayout.EAST);

        principal.add(cabecera, BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();

        pestanas.addTab("Mis cuentas", crearPanelCuentas());
        pestanas.addTab("Operaciones", crearPanelOperaciones());
        pestanas.addTab("Historial", crearPanelHistorial());

        pestanas.addChangeListener(e -> actualizarDatos());

        principal.add(pestanas, BorderLayout.CENTER);

        etiquetaEstado = new JLabel(
                "Origin | Prototipo academico"
        );
        etiquetaEstado.setForeground(TEXTO);

        principal.add(etiquetaEstado, BorderLayout.SOUTH);
    }

    private JPanel crearPanelBase() {

        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(PANEL);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        return panel;
    }

    private JLabel crearTitulo(String texto) {

        JLabel titulo = new JLabel(texto);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(TEXTO);

        return titulo;
    }

    private JLabel crearEtiqueta(String texto) {

        JLabel etiqueta = new JLabel(texto);
        etiqueta.setForeground(TEXTO);

        return etiqueta;
    }

    private JButton crearBoton(String texto) {

        JButton boton = new JButton(texto);
        boton.setBackground(ACENTO);
        boton.setForeground(FONDO);
        boton.setFont(new Font("SansSerif", Font.BOLD, 14));

        return boton;
    }

    private JTable crearTabla(String[] columnas) {

        DefaultTableModel modelo =
                new DefaultTableModel(columnas, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(30);
        tabla.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        return tabla;
    }

    // ====== PANEL DE CUENTAS ======

    private JPanel crearPanelCuentas() {

        JPanel panel = crearPanelBase();

        panel.add(
                crearTitulo("Mis cuentas"),
                BorderLayout.NORTH
        );

        tablaCuentas = crearTabla(new String[]{
            "Numero", "Tipo", "Saldo", "Estado"
        });

        panel.add(
                new JScrollPane(tablaCuentas),
                BorderLayout.CENTER
        );

        JButton botonActualizar = crearBoton("Actualizar");

        botonActualizar.addActionListener(e -> actualizarDatos());

        panel.add(botonActualizar, BorderLayout.SOUTH);

        return panel;
    }

    // ====== PANEL DE OPERACIONES ======

    private JPanel crearPanelOperaciones() {

        JPanel panel = crearPanelBase();

        panel.add(
                crearTitulo("Realizar operacion"),
                BorderLayout.NORTH
        );

        JPanel formulario = new JPanel(
                new GridLayout(4, 2, 12, 15)
        );
        formulario.setOpaque(false);

        comboOperacion = new JComboBox<>(new String[]{
            "DEPOSITO", "RETIRO", "TRANSFERENCIA"
        });

        CuentaBancaria[] cuentas = {
            ahorros, corriente, inversion
        };

        comboOrigen = new JComboBox<>(cuentas);
        comboDestino = new JComboBox<>(cuentas);

        campoMonto = new JTextField();

        formulario.add(crearEtiqueta("Operacion:"));
        formulario.add(comboOperacion);

        formulario.add(crearEtiqueta("Cuenta origen:"));
        formulario.add(comboOrigen);

        formulario.add(crearEtiqueta("Cuenta destino:"));
        formulario.add(comboDestino);

        formulario.add(crearEtiqueta("Monto:"));
        formulario.add(campoMonto);

        JPanel contenido = new JPanel(new BorderLayout());
        contenido.setOpaque(false);
        contenido.add(formulario, BorderLayout.NORTH);

        JTextArea informacion = new JTextArea(
                "\nAutenticacion simulada segun monto:\n\n"
                + "Hasta $50.000: Huella\n"
                + "Hasta $150.000: Huella + NFC\n"
                + "Mas de $150.000: Huella + NFC + Facial\n"
        );

        informacion.setEditable(false);
        informacion.setBackground(PANEL);
        informacion.setForeground(TEXTO);
        informacion.setFont(
                new Font("SansSerif", Font.PLAIN, 14)
        );

        contenido.add(informacion, BorderLayout.CENTER);

        panel.add(contenido, BorderLayout.CENTER);

        comboOperacion.addActionListener(
                e -> actualizarCampos()
        );

        actualizarCampos();

        JButton ejecutar = crearBoton("Continuar");

        ejecutar.addActionListener(
                e -> procesarOperacion()
        );

        panel.add(ejecutar, BorderLayout.SOUTH);

        return panel;
    }

    private void actualizarCampos() {

        String tipo =
                (String) comboOperacion.getSelectedItem();

        comboOrigen.setEnabled(!"DEPOSITO".equals(tipo));
        comboDestino.setEnabled(!"RETIRO".equals(tipo));
    }

    // ====== PROCESAR OPERACIONES ======

    private void procesarOperacion() {

        try {
            String tipo =
                    (String) comboOperacion.getSelectedItem();

            double monto = Double.parseDouble(
                    campoMonto.getText().trim().replace(",", ".")
            );

            if (!Double.isFinite(monto) || monto <= 0) {
                mostrarError("Ingresa un monto positivo valido.");
                return;
            }

            CuentaBancaria origen =
                    (CuentaBancaria) comboOrigen.getSelectedItem();

            CuentaBancaria destino =
                    (CuentaBancaria) comboDestino.getSelectedItem();

            if ("DEPOSITO".equals(tipo)) {
                origen = null;
            }

            if ("RETIRO".equals(tipo)) {
                destino = null;
            }

            if ("TRANSFERENCIA".equals(tipo)
                    && origen == destino) {

                mostrarError(
                        "Las cuentas deben ser diferentes."
                );
                return;
            }

            List<VerificacionAutenticacion> factores =
                    solicitarFactores(monto);

            if (factores == null) {
                return;
            }

            Transaccion transaccion = new Transaccion(
                    gestorTransacciones.generarId(),
                    tipo,
                    monto,
                    usuario,
                    origen,
                    destino,
                    gestorAutenticacion,
                    factores
            );

            boolean exito =
                    gestorTransacciones.procesar(transaccion);

            actualizarDatos();

            ResultadoAutenticacion resultado =
                    transaccion.getResultadoAutenticacion();

            String mensaje =
                    "Transaccion: " + transaccion.getIdTransaccion()
                    + "\nEstado: " + transaccion.consultarEstado();

            if (resultado != null) {
                mensaje += "\n" + resultado.getMotivo();
            }

            JOptionPane.showMessageDialog(
                    this,
                    mensaje,
                    exito ? "Operacion exitosa" : "Operacion rechazada",
                    exito
                        ? JOptionPane.INFORMATION_MESSAGE
                        : JOptionPane.WARNING_MESSAGE
            );

            etiquetaEstado.setText(
                    "Ultima operacion: "
                    + transaccion.consultarEstado()
            );

            if (exito) {
                campoMonto.setText("");
            }

        } catch (NumberFormatException ex) {
            mostrarError("El monto debe ser numerico.");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        }
    }

    // ====== AUTENTICACION SIMULADA ======

    private List<VerificacionAutenticacion> solicitarFactores(
            double monto) {

        JCheckBox huella = new JCheckBox("Huella");
        JCheckBox nfc = new JCheckBox("Token NFC");
        JCheckBox facial = new JCheckBox("Reconocimiento facial");

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 8));

        panel.add(new JLabel(
                "Selecciona los factores de autenticacion:"
        ));

        panel.add(huella);
        panel.add(nfc);
        panel.add(facial);

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Autenticacion simulada - $" + monto,
                JOptionPane.OK_CANCEL_OPTION
        );

        if (respuesta != JOptionPane.OK_OPTION) {
            return null;
        }

        List<VerificacionAutenticacion> factores =
                new ArrayList<>();

        if (huella.isSelected()) {
            factores.add(new VerificacionAutenticacion(
                    lectorHuella, credencialHuella
            ));
        }

        if (nfc.isSelected()) {
            factores.add(new VerificacionAutenticacion(
                    lectorNFC, credencialNFC
            ));
        }

        if (facial.isSelected()) {
            factores.add(new VerificacionAutenticacion(
                    lectorFacial, credencialFacial
            ));
        }

        return factores;
    }

    // ====== PANEL DE HISTORIAL ======

    private JPanel crearPanelHistorial() {

        JPanel panel = crearPanelBase();

        panel.add(
                crearTitulo("Historial de transacciones"),
                BorderLayout.NORTH
        );

        tablaHistorial = crearTabla(new String[]{
            "ID", "Tipo", "Monto", "Estado", "Fecha"
        });

        panel.add(
                new JScrollPane(tablaHistorial),
                BorderLayout.CENTER
        );

        JButton actualizar = crearBoton("Actualizar historial");
        actualizar.addActionListener(e -> actualizarDatos());

        panel.add(actualizar, BorderLayout.SOUTH);

        return panel;
    }

    // ====== ACTUALIZACION DE DATOS ======

    private void actualizarDatos() {

        DefaultTableModel modeloCuentas =
                (DefaultTableModel) tablaCuentas.getModel();

        modeloCuentas.setRowCount(0);

        for (CuentaBancaria cuenta :
                usuario.consultarBilletera().getCuentas()) {

            modeloCuentas.addRow(new Object[]{
                cuenta.getNumeroCuenta(),
                cuenta.getClass().getSimpleName(),
                cuenta.consultarSaldo(),
                cuenta.getEstado()
            });
        }

        DefaultTableModel modeloHistorial =
                (DefaultTableModel) tablaHistorial.getModel();

        modeloHistorial.setRowCount(0);

        DateTimeFormatter formato =
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        for (Transaccion transaccion :
                historial.getTransacciones()) {

            modeloHistorial.addRow(new Object[]{
                transaccion.getIdTransaccion(),
                transaccion.getTipo(),
                transaccion.getMonto(),
                transaccion.consultarEstado(),
                transaccion.getFecha().format(formato)
            });
        }
    }

    private void mostrarError(String mensaje) {

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
    
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new VentanaOrigin().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
