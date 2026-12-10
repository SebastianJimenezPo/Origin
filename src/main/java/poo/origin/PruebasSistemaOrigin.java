/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package poo.origin;

/**
 *
 * @author camilo
 */
import java.util.List;

public class PruebasSistemaOrigin {

    private static int correctas = 0;
    private static int total = 0;

    private static void comprobar(
            String nombre, boolean resultado) {

        total++;

        if (resultado) {
            correctas++;
            System.out.println("OK - " + nombre);
        } else {
            System.out.println("ERROR - " + nombre);
        }
    }

    public static void main(String[] args) {

        SistemaOrigin sistema = new SistemaOrigin();

        comprobar("Inicialmente no hay sesion",
                !sistema.haySesionActiva());

        boolean bloqueado = false;

        try {
            sistema.consultarCuentas();
        } catch (IllegalStateException e) {
            bloqueado = true;
        }

        comprobar("No consultar cuentas sin sesion", bloqueado);

        comprobar("Rechazar contrasena incorrecta",
                !sistema.iniciarSesion(
                        "carlos@origin.com", "incorrecta"
                ));

        comprobar("Login correcto",
                sistema.iniciarSesion(
                        "carlos@origin.com", "Origin#2026"
                ));

        List<CuentaBancaria> cuentas =
                sistema.consultarCuentas();

        comprobar("Carlos tiene tres cuentas",
                cuentas.size() == 3);

        CuentaBancaria ahorros = cuentas.get(0);
        CuentaBancaria corriente = cuentas.get(1);

        comprobar("Saldo inicial correcto",
                sistema.consultarSaldoTotal() == 900000);

        comprobar("Riesgo bajo requiere un factor",
                sistema.obtenerFactoresRequeridos(
                        "DEPOSITO", 30000
                ).equals(List.of("HUELLA")));

        comprobar("Riesgo medio requiere dos factores",
                sistema.obtenerFactoresRequeridos(
                        "TRANSFERENCIA", 75000
                ).equals(List.of("HUELLA", "NFC")));

        comprobar("Riesgo alto requiere tres factores",
                sistema.obtenerFactoresRequeridos(
                        "RETIRO", 200000
                ).equals(List.of("HUELLA", "NFC", "FACIAL")));

        Transaccion deposito = sistema.realizarOperacion(
                "DEPOSITO", 30000,
                null, ahorros,
                List.of("HUELLA")
        );

        comprobar("Deposito autorizado modifica saldo",
                "EXITOSA".equals(deposito.consultarEstado())
                && ahorros.consultarSaldo() == 530000);

        Transaccion transferencia = sistema.realizarOperacion(
                "TRANSFERENCIA", 75000,
                ahorros, corriente,
                List.of("HUELLA", "NFC")
        );

        comprobar("Transferencia multifactor exitosa",
                "EXITOSA".equals(
                        transferencia.consultarEstado())
                && ahorros.consultarSaldo() == 455000
                && corriente.consultarSaldo() == 375000);

        double saldoAnterior = corriente.consultarSaldo();

        Transaccion rechazada = sistema.realizarOperacion(
                "RETIRO", 200000,
                corriente, null,
                List.of("HUELLA")
        );

        comprobar("Rechazar autenticacion incompleta",
                "RECHAZADA".equals(
                        rechazada.consultarEstado()));

        comprobar("Rechazo no modifica saldo",
                corriente.consultarSaldo() == saldoAnterior);

        Transaccion retiro = sistema.realizarOperacion(
                "RETIRO", 200000,
                corriente, null,
                List.of("HUELLA", "NFC", "FACIAL")
        );

        comprobar("Retiro de alto valor exitoso",
                "EXITOSA".equals(retiro.consultarEstado())
                && Math.abs(
                        corriente.consultarSaldo() - 174400
                ) < 0.000001);

        comprobar("Historial registra cuatro operaciones",
                sistema.consultarHistorial().size() == 4);

        sistema.cerrarSesion();

        comprobar("Sesion cerrada",
                !sistema.haySesionActiva());

        bloqueado = false;

        try {
            sistema.realizarOperacion(
                    "RETIRO", 1000,
                    ahorros, null, List.of("HUELLA")
            );
        } catch (IllegalStateException e) {
            bloqueado = true;
        }

        comprobar("No operar sin sesion",
                bloqueado
                && ahorros.consultarSaldo() == 455000);

        comprobar("Login de segundo usuario",
                sistema.iniciarSesion(
                        "laura@origin.com", "Laura#2026"
                ));

        comprobar("Laura solo ve su propia cuenta",
                sistema.consultarCuentas().size() == 1
                && sistema.consultarSaldoTotal() == 200000);

        comprobar("Laura no ve el historial de Carlos",
                sistema.consultarHistorial().isEmpty());

        Transaccion cuentaAjena = sistema.realizarOperacion(
                "RETIRO", 1000,
                ahorros, null, List.of("HUELLA")
        );

        comprobar("Rechazar retiro desde cuenta ajena",
                "RECHAZADA".equals(
                        cuentaAjena.consultarEstado())
                && ahorros.consultarSaldo() == 455000);

        sistema.cerrarSesion();

        sistema.iniciarSesion(
                "carlos@origin.com", "Origin#2026"
        );

        comprobar("Carlos conserva su historial y saldo",
                sistema.consultarHistorial().size() == 4
                && ahorros.consultarSaldo() == 455000);

        System.out.println("\nRESULTADO FINAL: "
                + correctas + "/" + total);

        if (correctas != total) {
            throw new AssertionError(
                    "Fallaron pruebas de integracion."
            );
        }
    }
}
