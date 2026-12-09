
package poo.origin;

import java.time.LocalDate;
import java.util.List;

public class Pruebas {

    private static int correctas = 0;
    private static int total = 0;

    public static void comprobar(String nombre, boolean resultado) {

        total++;

        if (resultado) {
            correctas++;
            System.out.println("CORRECTO - " + nombre);
        } else {
            System.out.println("ERROR - " + nombre);
        }
    }

    public static boolean saldosIguales(double valor1, double valor2) {
        return Math.abs(valor1 - valor2) < 0.000001;
    }

    public static void main(String[] args) {

        System.out.println("===== PRUEBAS FINALES ORIGIN =====");

        // CREAR USUARIO Y CUENTAS

        Billetera billetera = new Billetera("B-CIERRE");

        Usuario usuario = new Usuario(
                "U-CIERRE", "Laura", "laura@origin.com", billetera);

        CuentaAhorros ahorros =
                new CuentaAhorros("CTA-A", "Laura", 5000);

        CuentaCorriente corriente =
                new CuentaCorriente("CTA-C", "Laura", 100);

        billetera.agregarCuenta(ahorros);
        billetera.agregarCuenta(corriente);

        HistorialTransacciones historial =
                new HistorialTransacciones();

        GestorTransacciones gestor =
                new GestorTransacciones(historial);


        // CREAR LECTORES Y CREDENCIALES DE AUTENTICACION

        LocalDate vencimiento = LocalDate.now().plusDays(30);

        LectorHuella lector =
                new LectorHuella("LECTOR-CIERRE");

        LectorTokenNFC lectorNFC =
                new LectorTokenNFC("NFC-CIERRE");

        LectorReconocimientoFacial lectorFacial =
                new LectorReconocimientoFacial("FACIAL-CIERRE", 90);

        CredencialAutenticacion credencial =
                new CredencialAutenticacion(
                        usuario.getIdUsuario(),
                        "HUELLA",
                        "HUELLA-LAURA",
                        vencimiento);

        CredencialAutenticacion credencialNFC =
                new CredencialAutenticacion(
                        usuario.getIdUsuario(),
                        "NFC",
                        "TOKEN-LAURA",
                        vencimiento);

        CredencialAutenticacion credencialFacial =
                new CredencialAutenticacion(
                        usuario.getIdUsuario(),
                        "FACIAL",
                        "ROSTRO-LAURA",
                        vencimiento,
                        98);


        // CREAR GESTORES DE RIESGO Y AUTENTICACION

        GestorRiesgo riesgo = new GestorRiesgo();

        GestorAutenticacion autenticacion =
                new GestorAutenticacion(riesgo);


        // FACTORES PARA OPERACIONES NORMALES

        List<VerificacionAutenticacion> factores = List.of(
                new VerificacionAutenticacion(lector, credencial)
        );


        // FACTORES PARA OPERACIONES DE ALTO VALOR

        List<VerificacionAutenticacion> factoresCompletos = List.of(
                new VerificacionAutenticacion(
                        lector, credencial),

                new VerificacionAutenticacion(
                        lectorNFC, credencialNFC),

                new VerificacionAutenticacion(
                        lectorFacial, credencialFacial)
        );


        // 1. CUENTAS REGISTRADAS

        comprobar("1. Cuentas registradas",
                usuario.tieneCuenta(ahorros)
                && usuario.tieneCuenta(corriente));


        // 2. DEPOSITO DE 1000

        Transaccion deposito = new Transaccion(
                "C-01", "DEPOSITO", 1000,
                usuario, null, ahorros,
                autenticacion, factores);

        boolean r2 = gestor.procesar(deposito);

        comprobar("2. Deposito correcto",
                r2
                && deposito.consultarEstado().equals("EXITOSA")
                && saldosIguales(ahorros.consultarSaldo(), 1000));


        // 3. TRANSFERENCIA DE 200

        Transaccion transferencia = new Transaccion(
                "C-02", "TRANSFERENCIA", 200,
                usuario, ahorros, corriente,
                autenticacion, factores);

        boolean r3 = gestor.procesar(transferencia);

        // Una sola huella no constituye autenticacion fuerte.
        // Comision de ahorros: 200 * 0.005 = 1.
        // Saldo esperado: 1000 - 200 - 1 = 799.

        comprobar("3. Transferencia correcta",
                r3
                && saldosIguales(ahorros.consultarSaldo(), 799)
                && saldosIguales(corriente.consultarSaldo(), 200));


        // 4. RETIRO CON COMISION

        Transaccion retiro = new Transaccion(
                "C-03", "RETIRO", 50,
                usuario, corriente, null,
                autenticacion, factores);

        boolean r4 = gestor.procesar(retiro);

        // Comision ordinaria de corriente: 50 * 0.008 = 0.4.
        // Saldo esperado: 200 - 50 - 0.4 = 149.60.

        comprobar("4. Retiro y comision",
                r4
                && saldosIguales(corriente.consultarSaldo(), 149.60));


        // 5. TRANSFERENCIA SIN FONDOS SUFICIENTES

        Transaccion sinFondos = new Transaccion(
                "C-04", "TRANSFERENCIA", 900,
                usuario, ahorros, corriente,
                autenticacion, factores);

        boolean r5 = gestor.procesar(sinFondos);

        comprobar("5. Fondos insuficientes",
                !r5
                && sinFondos.consultarEstado().equals("RECHAZADA")
                && saldosIguales(ahorros.consultarSaldo(), 799)
                && saldosIguales(corriente.consultarSaldo(), 149.60));


        // 6. DEPOSITO EN CUENTA INACTIVA

        corriente.cambiarEstado("INACTIVA");

        Transaccion cuentaInactiva = new Transaccion(
                "C-05", "DEPOSITO", 20,
                usuario, null, corriente,
                autenticacion, factores);

        boolean r6 = gestor.procesar(cuentaInactiva);

        comprobar("6. Cuenta inactiva",
                !r6
                && cuentaInactiva.consultarEstado().equals("RECHAZADA")
                && saldosIguales(corriente.consultarSaldo(), 149.60));

        corriente.cambiarEstado("ACTIVA");


        // 7. IDENTIFICADOR DUPLICADO

        Transaccion duplicada = new Transaccion(
                "C-01", "DEPOSITO", 500,
                usuario, null, ahorros,
                autenticacion, factores);

        boolean r7 = gestor.procesar(duplicada);

        comprobar("7. Identificador duplicado",
                !r7
                && duplicada.consultarEstado().equals("RECHAZADA")
                && saldosIguales(ahorros.consultarSaldo(), 799)
                && historial.contarTransacciones() == 5);


        // 8. EVITAR EJECUTAR DOS VECES

        boolean r8 = gestor.procesar(deposito);

        comprobar("8. Evitar doble ejecucion",
                !r8
                && deposito.consultarEstado().equals("EXITOSA")
                && saldosIguales(ahorros.consultarSaldo(), 799)
                && historial.contarTransacciones() == 5);


        // 9. TRANSACCION CANCELADA

        Transaccion cancelada = new Transaccion(
                "C-06", "DEPOSITO", 40,
                usuario, null, ahorros,
                autenticacion, factores);

        cancelada.cancelar();

        boolean r9 = gestor.procesar(cancelada);

        comprobar("9. Cancelacion",
                !r9
                && cancelada.consultarEstado().equals("CANCELADA")
                && saldosIguales(ahorros.consultarSaldo(), 799));


        // 10. CREDENCIAL VENCIDA

        CredencialAutenticacion vencida =
                new CredencialAutenticacion(
                        usuario.getIdUsuario(),
                        "HUELLA",
                        "HUELLA-LAURA",
                        LocalDate.now().minusDays(1));

        List<VerificacionAutenticacion> factoresVencidos =
                List.of(
                        new VerificacionAutenticacion(
                                lector, vencida)
                );

        Transaccion retiroVencido = new Transaccion(
                "C-07", "RETIRO", 30,
                usuario, ahorros, null,
                autenticacion, factoresVencidos);

        boolean r10 = gestor.procesar(retiroVencido);

        comprobar("10. Credencial vencida",
                !r10
                && retiroVencido.consultarEstado().equals("RECHAZADA")
                && saldosIguales(ahorros.consultarSaldo(), 799));


        // 11. RETIRO SIN AUTENTICACION

        Transaccion sinAutenticacion = new Transaccion(
                "C-08", "RETIRO", 30,
                usuario, ahorros, null,
                autenticacion, List.of());

        boolean r11 = gestor.procesar(sinAutenticacion);

        comprobar("11. Retiro sin autenticacion",
                !r11
                && sinAutenticacion.consultarEstado().equals("RECHAZADA")
                && saldosIguales(ahorros.consultarSaldo(), 799));


        // 12. IDENTIFICADOR CON ESPACIOS

        Transaccion idInvalido = new Transaccion(
                "   ", "DEPOSITO", 100,
                usuario, null, ahorros,
                autenticacion, factores);

        boolean r12 = gestor.procesar(idInvalido);

        comprobar("12. Identificador invalido",
                !r12
                && idInvalido.consultarEstado().equals("RECHAZADA")
                && saldosIguales(ahorros.consultarSaldo(), 799));


        // 13. COMPROBAR HISTORIAL

        comprobar("13. Estados del historial",
                historial.contarTransacciones() == 8
                && historial.contarPorEstado("EXITOSA") == 3
                && historial.contarPorEstado("RECHAZADA") == 4
                && historial.contarPorEstado("CANCELADA") == 1);


        // 14. COMPROBAR TOTALES DEL HISTORIAL

        comprobar("14. Totales del historial",
                historial.calcularTotalPorTipo("DEPOSITO") == 1000
                && historial.calcularTotalPorTipo("TRANSFERENCIA") == 200
                && historial.calcularTotalPorTipo("RETIRO") == 50);


        // PRUEBAS DE DEPOSITOS EXTREMOS

        CuentaAhorros cuentaLimite =
                new CuentaAhorros("CTA-LIMITE", "Laura", 1000);

        // Registrar la cuenta para cumplir la validacion de titularidad.

        billetera.agregarCuenta(cuentaLimite);

        HistorialTransacciones historialLimite =
                new HistorialTransacciones();

        GestorTransacciones gestorLimite =
                new GestorTransacciones(historialLimite);


        // 15. DEPOSITO MUY GRANDE PERO VALIDO

        Transaccion depositoGrande = new Transaccion(
                "L-01", "DEPOSITO", Double.MAX_VALUE,
                usuario, null, cuentaLimite,
                autenticacion, factoresCompletos);

        boolean r15 = gestorLimite.procesar(depositoGrande);

        comprobar("15. Deposito grande valido",
                r15
                && depositoGrande.consultarEstado().equals("EXITOSA")
                && cuentaLimite.consultarSaldo() == Double.MAX_VALUE);


        // 16. DEPOSITO QUE DESBORDA EL SALDO

        Transaccion desbordamiento = new Transaccion(
                "L-02", "DEPOSITO", Double.MAX_VALUE,
                usuario, null, cuentaLimite,
                autenticacion, factoresCompletos);

        boolean r16 = gestorLimite.procesar(desbordamiento);

        comprobar("16. Deposito con desbordamiento",
                !r16
                && desbordamiento.consultarEstado().equals("RECHAZADA")
                && cuentaLimite.consultarSaldo() == Double.MAX_VALUE);


        // 17. DEPOSITO QUE NO CAMBIA EL SALDO

        Transaccion montoMinimo = new Transaccion(
                "L-03", "DEPOSITO", Double.MIN_VALUE,
                usuario, null, cuentaLimite,
                autenticacion, factores);

        boolean r17 = gestorLimite.procesar(montoMinimo);

        comprobar("17. Deposito sin cambio real",
                !r17
                && montoMinimo.consultarEstado().equals("RECHAZADA")
                && cuentaLimite.consultarSaldo() == Double.MAX_VALUE);


        // 18. HISTORIAL DE OPERACIONES EXTREMAS

        comprobar("18. Historial de depositos extremos",
                historialLimite.contarTransacciones() == 3
                && historialLimite.contarPorEstado("EXITOSA") == 1
                && historialLimite.contarPorEstado("RECHAZADA") == 2);


        // 19. REGISTRO DIRECTO CON ID INVALIDO

        HistorialTransacciones historialDirecto =
                new HistorialTransacciones();

        Transaccion registroInvalido = new Transaccion(
                "   ", "DEPOSITO", 10,
                usuario, null, ahorros,
                autenticacion, factores);

        historialDirecto.registrar(registroInvalido);

        comprobar("19. Historial rechaza ID invalido",
                historialDirecto.contarTransacciones() == 0);


        // RESULTADO FINAL

        System.out.println("\n===== RESULTADO FINAL =====");
        System.out.println("Correctas: " + correctas);
        System.out.println("Total: " + total);

        if (correctas == total) {
            System.out.println("INTEGRACION FINANZAS-TRANSACCIONES CORRECTA");
        } else {
            System.out.println("HAY ERRORES POR CORREGIR");
            throw new AssertionError("Fallaron pruebas de integracion");
        }
    }
}

