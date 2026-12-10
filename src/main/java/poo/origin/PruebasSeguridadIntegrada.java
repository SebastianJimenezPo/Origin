/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package poo.origin;

/**
 *
 * @author camilo
 */
import java.lang.reflect.Modifier;
import java.util.List;

public class PruebasSeguridadIntegrada {

    // Contadores de pruebas

    private static int correctas = 0;
    private static int total = 0;


    // Comprobar el resultado de cada prueba.

    private static void comprobar(
            String nombre, boolean condicion) {

        total++;

        if (condicion) {

            correctas++;
            System.out.println("[OK] " + nombre);

        } else {

            System.out.println("[FALLO] " + nombre);
        }
    }


    // Verificar que una operacion requiere una sesion activa.

    private static boolean requiereSesion(Runnable accion) {

        try {

            accion.run();

            return false;

        } catch (IllegalStateException ex) {

            return true;
        }
    }


    // Comprobar que un metodo no sea publico ni protegido.

    private static boolean accesoRestringido(
            String nombre, Class<?>... parametros)
            throws NoSuchMethodException {

        int modificadores = CuentaBancaria.class
                .getDeclaredMethod(nombre, parametros)
                .getModifiers();

        return !Modifier.isPublic(modificadores)
                && !Modifier.isProtected(modificadores);
    }


    public static void main(String[] args)
            throws NoSuchMethodException {

        System.out.println(
                "===== PRUEBAS DE SEGURIDAD INTEGRADA ====="
        );


        // CREAR EL SISTEMA

        SistemaOrigin sistema = new SistemaOrigin();


        // 1. IMPEDIR CONSULTAS SIN SESION

        comprobar("1. Consultar cuentas sin sesion",
                requiereSesion(() -> sistema.consultarCuentas()));


        // 2. IMPEDIR CONSULTAR HISTORIAL SIN SESION

        comprobar("2. Consultar historial sin sesion",
                requiereSesion(() -> sistema.consultarHistorial()));


        // 3. IMPEDIR OPERACIONES SIN SESION

        comprobar("3. Operar sin sesion",
                requiereSesion(() -> sistema.realizarOperacion(
                        "DEPOSITO", 1000,
                        null, null,
                        List.of("HUELLA")
                )));


        // INICIAR SESION

        comprobar("4. Iniciar sesion correctamente",
                sistema.iniciarSesion(
                        "carlos@origin.com", "Origin#2026"
                ));


        // OBTENER LAS CUENTAS DEL USUARIO

        List<CuentaBancaria> cuentas =
                sistema.consultarCuentas();

        CuentaBancaria ahorros = cuentas.get(0);
        CuentaBancaria corriente = cuentas.get(1);


        // PRUEBAS DE LIMITES DE AUTENTICACION


        // 5. LIMITE DE RIESGO BAJO

        comprobar("5. Exactamente 50000 exige huella",
                sistema.obtenerFactoresRequeridos(
                        "RETIRO", 50000
                ).equals(List.of("HUELLA")));


        // 6. INICIO DE RIESGO MEDIO

        comprobar("6. 50001 exige huella y NFC",
                sistema.obtenerFactoresRequeridos(
                        "RETIRO", 50001
                ).equals(List.of("HUELLA", "NFC")));


        // 7. LIMITE DE RIESGO MEDIO

        comprobar("7. Exactamente 150000 exige dos factores",
                sistema.obtenerFactoresRequeridos(
                        "TRANSFERENCIA", 150000
                ).equals(List.of("HUELLA", "NFC")));


        // 8. INICIO DE RIESGO ALTO

        comprobar("8. 150001 exige tres factores",
                sistema.obtenerFactoresRequeridos(
                        "TRANSFERENCIA", 150001
                ).equals(List.of("HUELLA", "NFC", "FACIAL")));


        // GUARDAR SALDOS ANTES DE LAS OPERACIONES

        double saldoAhorros = ahorros.consultarSaldo();
        double saldoCorriente = corriente.consultarSaldo();


        // 9. TRANSFERENCIA CON AUTENTICACION INCOMPLETA

        Transaccion incompleta = sistema.realizarOperacion(
                "TRANSFERENCIA",
                75000,
                ahorros,
                corriente,
                List.of("HUELLA")
        );

        comprobar("9. Rechazar autenticacion incompleta",
                "RECHAZADA".equals(
                        incompleta.consultarEstado())
                && incompleta.getResultadoAutenticacion() != null
                && !incompleta.getResultadoAutenticacion()
                        .isAutorizada());


        // 10. COMPROBAR QUE NO SE MODIFICARON LOS SALDOS

        comprobar("10. Rechazo conserva ambos saldos",
                ahorros.consultarSaldo() == saldoAhorros
                && corriente.consultarSaldo() == saldoCorriente);


        // 11. TRANSFERENCIA A LA MISMA CUENTA

        Transaccion mismaCuenta = sistema.realizarOperacion(
                "TRANSFERENCIA",
                10000,
                ahorros,
                ahorros,
                List.of("HUELLA")
        );

        comprobar("11. Rechazar transferencia a si misma",
                "RECHAZADA".equals(
                        mismaCuenta.consultarEstado())
                && ahorros.consultarSaldo() == saldoAhorros);


        // 12. INTENTAR SUSTITUIR UN FACTOR POR REPETICIONES

        Transaccion factoresRepetidos = sistema.realizarOperacion(
                "TRANSFERENCIA",
                200000,
                ahorros,
                corriente,
                List.of("HUELLA", "HUELLA", "HUELLA")
        );

        comprobar("12. Repetir huella no sustituye otros factores",
                "RECHAZADA".equals(
                        factoresRepetidos.consultarEstado())
                && ahorros.consultarSaldo() == saldoAhorros
                && corriente.consultarSaldo() == saldoCorriente);


        // 13. OPERACION CON MONTO INVALIDO

        Transaccion montoInvalido = sistema.realizarOperacion(
                "RETIRO",
                Double.NaN,
                ahorros,
                null,
                List.of("HUELLA")
        );

        comprobar("13. Rechazar monto NaN",
                "RECHAZADA".equals(
                        montoInvalido.consultarEstado())
                && ahorros.consultarSaldo() == saldoAhorros);


        // 14. OPERACION CON MONTO NEGATIVO

        Transaccion montoNegativo = sistema.realizarOperacion(
                "DEPOSITO",
                -50000,
                null,
                ahorros,
                List.of("HUELLA")
        );

        comprobar("14. Rechazar monto negativo",
                "RECHAZADA".equals(
                        montoNegativo.consultarEstado())
                && ahorros.consultarSaldo() == saldoAhorros);


        // 15. COMPROBAR COPIA DEFENSIVA DE LAS CUENTAS

        cuentas.clear();

        comprobar("15. Modificar lista no elimina cuentas",
                sistema.consultarCuentas().size() == 3);


        // 16. COMPROBAR COPIA DEFENSIVA DEL HISTORIAL

        List<Transaccion> historial =
                sistema.consultarHistorial();

        int cantidad = historial.size();

        historial.clear();

        comprobar("16. Modificar lista no elimina historial",
                cantidad == 5
                && sistema.consultarHistorial().size() == cantidad);


        // 17. CERRAR SESION

        sistema.cerrarSesion();

        comprobar("17. Sesion cerrada correctamente",
                !sistema.haySesionActiva());


        // 18. IMPEDIR OPERACIONES DESPUES DEL CIERRE

        comprobar("18. Bloquear operaciones despues del cierre",
                requiereSesion(() -> sistema.realizarOperacion(
                        "RETIRO", 1000,
                        ahorros, null,
                        List.of("HUELLA")
                ))
                && ahorros.consultarSaldo() == saldoAhorros);


        // INICIAR SESION CON OTRO USUARIO

        comprobar("19. Acceso del segundo usuario",
                sistema.iniciarSesion(
                        "laura@origin.com", "Laura#2026"
                ));


        // 20. INTENTAR DEPOSITAR EN UNA CUENTA AJENA

        Transaccion depositoAjeno = sistema.realizarOperacion(
                "DEPOSITO",
                10000,
                null,
                ahorros,
                List.of("HUELLA")
        );

        comprobar("20. Rechazar deposito en cuenta ajena",
                "RECHAZADA".equals(
                        depositoAjeno.consultarEstado())
                && ahorros.consultarSaldo() == saldoAhorros);


        // 21. INTENTAR RETIRAR DE UNA CUENTA AJENA

        Transaccion retiroAjeno = sistema.realizarOperacion(
                "RETIRO",
                10000,
                ahorros,
                null,
                List.of("HUELLA")
        );

        comprobar("21. Rechazar retiro de cuenta ajena",
                "RECHAZADA".equals(
                        retiroAjeno.consultarEstado())
                && ahorros.consultarSaldo() == saldoAhorros);


        // 22. COMPROBAR AISLAMIENTO DEL HISTORIAL

        comprobar("22. Historial independiente por usuario",
                sistema.consultarHistorial().size() == 2);


        // PRUEBAS DE ENCAPSULAMIENTO FINANCIERO
        // Reflection permite consultar los modificadores
        // de acceso declarados en una clase.


        // 23. RESTRINGIR DEPOSITOS DIRECTOS

        comprobar("23. Depositar no es publico ni protegido",
                accesoRestringido(
                        "depositar", double.class
                ));


        // 24. RESTRINGIR RETIROS DIRECTOS

        comprobar("24. Retirar no es publico ni protegido",
                accesoRestringido(
                        "retirar", double.class, boolean.class
                ));


        // 25. RESTRINGIR TRANSFERENCIAS DIRECTAS

        comprobar("25. Transferir no es publico ni protegido",
                accesoRestringido(
                        "transferir",
                        CuentaBancaria.class,
                        double.class,
                        boolean.class
                ));


        // 26. PROTEGER LA MODIFICACION DIRECTA DEL SALDO

        comprobar("26. Aplicar debito es privado",
                Modifier.isPrivate(
                        CuentaBancaria.class
                                .getDeclaredMethod(
                                        "aplicarDebito", double.class
                                ).getModifiers()
                ));


        // 27. PROTEGER EL CREDITO DIRECTO DEL SALDO

        comprobar("27. Aplicar credito es privado",
                Modifier.isPrivate(
                        CuentaBancaria.class
                                .getDeclaredMethod(
                                        "aplicarCredito", double.class
                                ).getModifiers()
                ));


        // CERRAR LA SESION FINAL

        sistema.cerrarSesion();


        // RESULTADO FINAL

        System.out.println(
                "\n===== RESULTADO SEGURIDAD INTEGRADA ====="
        );

        System.out.println("Correctas: " + correctas);
        System.out.println("Total: " + total);

        if (correctas == total) {

            System.out.println(
                    "PRUEBAS DE SEGURIDAD CORRECTAS"
            );

        } else {

            throw new AssertionError(
                    "Fallaron pruebas de seguridad integrada."
            );
        }
    }
}

