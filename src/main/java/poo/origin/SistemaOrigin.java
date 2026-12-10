/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package poo.origin;

/**
 *
 * @author camilo
 */
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SistemaOrigin {

    private final GestorLogin login;
    private final GestorRiesgo riesgo;
    private final GestorAutenticacion autenticacion;

    private final Map<String, HistorialTransacciones> historiales;
    private final Map<String, GestorTransacciones> gestores;

    private final Map<String, List<VerificacionAutenticacion>>
            factoresRegistrados;

    public SistemaOrigin() {

        login = new GestorLogin();
        riesgo = new GestorRiesgo();
        autenticacion = new GestorAutenticacion(riesgo);

        historiales = new HashMap<>();
        gestores = new HashMap<>();
        factoresRegistrados = new HashMap<>();

        inicializarDatosDemo();
    }

    // ===== DATOS DE DEMOSTRACION =====

    private void inicializarDatosDemo() {

        Billetera billetera = new Billetera("BILL-001");

        Usuario usuario = new Usuario(
                "USR-001",
                "Carlos Rodriguez",
                "carlos@origin.com",
                billetera
        );

        CuentaAhorros ahorros = new CuentaAhorros(
                "CTA-001", usuario.getNombre(), 500000
        );

        CuentaCorriente corriente = new CuentaCorriente(
                "CTA-002", usuario.getNombre(), 20000
        );

        CuentaInversion inversion = new CuentaInversion(
                "CTA-003", usuario.getNombre(), 0.12, 180
        );

        billetera.agregarCuenta(ahorros);
        billetera.agregarCuenta(corriente);
        billetera.agregarCuenta(inversion);

        // Saldos iniciales exclusivos de la demostracion.
        ahorros.depositar(500000);
        corriente.depositar(300000);
        inversion.depositar(100000);

        registrarUsuarioDemo(usuario, "Origin#2026");

        // Segundo usuario para comprobar aislamiento.
        Billetera billeteraLaura = new Billetera("BILL-002");

        Usuario laura = new Usuario(
                "USR-002",
                "Laura",
                "laura@origin.com",
                billeteraLaura
        );

        CuentaAhorros cuentaLaura = new CuentaAhorros(
                "CTA-004", laura.getNombre(), 300000
        );

        billeteraLaura.agregarCuenta(cuentaLaura);
        cuentaLaura.depositar(200000);

        registrarUsuarioDemo(laura, "Laura#2026");
    }

    private void registrarUsuarioDemo(
            Usuario usuario, String contrasena) {

        if (!login.registrarAcceso(usuario, contrasena)) {
            throw new IllegalStateException(
                    "No se pudo registrar el usuario."
            );
        }

        String id = usuario.getIdUsuario();

        HistorialTransacciones historial =
                new HistorialTransacciones();

        historiales.put(id, historial);

        gestores.put(
                id, new GestorTransacciones(historial)
        );

        LocalDate vencimiento =
                LocalDate.now().plusDays(30);

        List<VerificacionAutenticacion> factores =
                new ArrayList<>();

        factores.add(new VerificacionAutenticacion(
                new LectorHuella("LH-" + id),
                new CredencialAutenticacion(
                        id, "HUELLA",
                        "HUELLA-" + id, vencimiento
                )
        ));

        factores.add(new VerificacionAutenticacion(
                new LectorTokenNFC("NFC-" + id),
                new CredencialAutenticacion(
                        id, "NFC",
                        "TOKEN-" + id, vencimiento
                )
        ));

        factores.add(new VerificacionAutenticacion(
                new LectorReconocimientoFacial(
                        "LF-" + id, 90
                ),
                new CredencialAutenticacion(
                        id, "FACIAL",
                        "FACIAL-" + id, vencimiento, 98
                )
        ));

        factoresRegistrados.put(id, factores);
    }

    // ===== INICIO Y CIERRE DE SESION =====

    public boolean iniciarSesion(
            String correo, String contrasena) {

        return login.iniciarSesion(correo, contrasena) != null;
    }

    public void cerrarSesion() {
        login.cerrarSesion();
    }

    public boolean haySesionActiva() {
        return login.haySesionActiva();
    }

    public Usuario getUsuarioActual() {
        return exigirSesion();
    }

    private Usuario exigirSesion() {

        Usuario usuario = login.getUsuarioEnSesion();

        if (usuario == null) {
            throw new IllegalStateException(
                    "Debes iniciar sesion."
            );
        }

        return usuario;
    }

    // ===== CONSULTAS FINANCIERAS =====

    public List<CuentaBancaria> consultarCuentas() {

        return exigirSesion()
                .consultarBilletera()
                .getCuentas();
    }

    public double consultarSaldoTotal() {

        double total = 0;

        for (CuentaBancaria cuenta : consultarCuentas()) {
            total += cuenta.consultarSaldo();
        }

        return total;
    }

    public List<Transaccion> consultarHistorial() {

        Usuario usuario = exigirSesion();

        return historiales
                .get(usuario.getIdUsuario())
                .getTransacciones();
    }

    // ===== POLITICA DE SEGURIDAD =====

    public List<String> obtenerFactoresRequeridos(
            String tipo, double monto) {

        exigirSesion();

        return riesgo.obtenerFactoresRequeridos(
                tipo, monto
        );
    }

    private List<VerificacionAutenticacion> prepararFactores(
            Usuario usuario, List<String> factoresPresentados) {

        List<VerificacionAutenticacion> verificaciones =
                new ArrayList<>();

        if (factoresPresentados == null) {
            return verificaciones;
        }

        for (VerificacionAutenticacion factor :
                factoresRegistrados.get(usuario.getIdUsuario())) {

            if (factoresPresentados.contains(
                    factor.getTipoFactor())) {

                verificaciones.add(factor);
            }
        }

        return verificaciones;
    }

    // ===== PROCESAMIENTO DE OPERACIONES =====

    public Transaccion realizarOperacion(
            String tipo,
            double monto,
            CuentaBancaria origen,
            CuentaBancaria destino,
            List<String> factoresPresentados) {

        Usuario usuario = exigirSesion();

        GestorTransacciones gestor =
                gestores.get(usuario.getIdUsuario());

        List<VerificacionAutenticacion> verificaciones =
                prepararFactores(usuario, factoresPresentados);

        Transaccion transaccion = new Transaccion(
                gestor.generarId(),
                tipo,
                monto,
                usuario,
                origen,
                destino,
                autenticacion,
                verificaciones
        );

        gestor.procesar(transaccion);

        return transaccion;
    }
}
