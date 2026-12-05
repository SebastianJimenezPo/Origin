/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package poo.origin;

/**
 *
 * @author sebas
 */
import java.time.LocalDate;

public class Pruebas{

    // Metodo para comprobar los resultados
    public static void comprobar(String nombre, boolean correcto) {

        if (correcto) {
            System.out.println(nombre + ": CORRECTO");
        } else {
            System.out.println(nombre + ": ERROR");
        }
    }

    public static void main(String[] args) {

        // Crear los objetos necesarios
        CuentaAhorros ahorros = new CuentaAhorros(
                "CTA-TEST-1", "Carlos", 1000);

        CuentaCorriente corriente = new CuentaCorriente(
                "CTA-TEST-2", "Carlos", 0);

        HistorialTransacciones historial =
                new HistorialTransacciones();

        GestorTransacciones gestor =
                new GestorTransacciones(historial);

        LectorHuella lector = new LectorHuella("HUELLA-TEST");

        CredencialAutenticacion credencial =
                new CredencialAutenticacion(
                        "HUELLA",
                        "HUELLA-CARLOS",
                        LocalDate.now().plusDays(30)
                );

        // PRUEBA 1: DEPOSITO CORRECTO

        Transaccion deposito = new Transaccion(
                "TEST-1", "DEPOSITO", 100,
                false, null, ahorros, null, null);

        boolean resultado1 = gestor.procesar(deposito);

        comprobar("1. Deposito correcto",
                resultado1 && ahorros.consultarSaldo() == 100);


        // PRUEBA 2: EJECUTAR DOS VECES LA MISMA TRANSACCION

        boolean resultado2 = gestor.procesar(deposito);

        comprobar("2. Evitar doble ejecucion",
                !resultado2 && ahorros.consultarSaldo() == 100);


        // PRUEBA 3: IDENTIFICADOR REPETIDO

        Transaccion repetida = new Transaccion(
                "TEST-1", "DEPOSITO", 500,
                false, null, ahorros, null, null);

        boolean resultado3 = gestor.procesar(repetida);

        comprobar("3. Identificador repetido",
                !resultado3
                && repetida.consultarEstado().equals("RECHAZADA"));


        // PRUEBA 4: MONTO NEGATIVO

        Transaccion negativa = new Transaccion(
                "TEST-2", "DEPOSITO", -50,
                false, null, ahorros, null, null);

        boolean resultado4 = gestor.procesar(negativa);

        comprobar("4. Monto negativo",
                !resultado4
                && negativa.consultarEstado().equals("RECHAZADA"));


        // PRUEBA 5: TRANSACCION CANCELADA

        Transaccion cancelada = new Transaccion(
                "TEST-3", "DEPOSITO", 200,
                false, null, ahorros, null, null);

        cancelada.cancelar();

        boolean resultado5 = gestor.procesar(cancelada);

        comprobar("5. Cancelacion",
                !resultado5
                && cancelada.consultarEstado().equals("CANCELADA"));


        // PRUEBA 6: RETIRO SIN AUTENTICACION

        Transaccion sinAutenticacion = new Transaccion(
                "TEST-4", "RETIRO", 20,
                false, ahorros, null, null, null);

        boolean resultado6 = gestor.procesar(sinAutenticacion);

        comprobar("6. Retiro sin autenticacion",
                !resultado6
                && sinAutenticacion.consultarEstado().equals("RECHAZADA"));


        // PRUEBA 7: TRANSFERENCIA CORRECTA

        Transaccion transferencia = new Transaccion(
                "TEST-5", "TRANSFERENCIA", 30,
                true, ahorros, corriente, lector, credencial);

        boolean resultado7 = gestor.procesar(transferencia);

        comprobar("7. Transferencia correcta",
                resultado7
                && ahorros.consultarSaldo() == 70
                && corriente.consultarSaldo() == 30);


        // PRUEBA 8: TRANSFERENCIA A LA MISMA CUENTA

        Transaccion mismaCuenta = new Transaccion(
                "TEST-6", "TRANSFERENCIA", 10,
                true, ahorros, ahorros, lector, credencial);

        boolean resultado8 = gestor.procesar(mismaCuenta);

        comprobar("8. Misma cuenta",
                !resultado8
                && mismaCuenta.consultarEstado().equals("RECHAZADA"));


        // PRUEBA 9: CREDENCIAL VENCIDA

        CredencialAutenticacion vencida =
                new CredencialAutenticacion(
                        "HUELLA",
                        "HUELLA-CARLOS",
                        LocalDate.now().minusDays(1)
                );

        Transaccion pruebaVencida = new Transaccion(
                "TEST-7", "RETIRO", 10,
                true, ahorros, null, lector, vencida);

        boolean resultado9 = gestor.procesar(pruebaVencida);

        comprobar("9. Credencial vencida",
                !resultado9
                && pruebaVencida.consultarEstado().equals("RECHAZADA"));


        // PRUEBA 10: FONDOS INSUFICIENTES

        Transaccion sinFondos = new Transaccion(
                "TEST-8", "RETIRO", 1000,
                true, ahorros, null, lector, credencial);

        boolean resultado10 = gestor.procesar(sinFondos);

        comprobar("10. Fondos insuficientes",
                !resultado10
                && sinFondos.consultarEstado().equals("RECHAZADA"));


        // COMPROBACIONES FINALES

        System.out.println("\n===== COMPROBACIONES FINALES =====");

        comprobar("11. Saldo final correcto",
                ahorros.consultarSaldo() == 70
                && corriente.consultarSaldo() == 30);

        comprobar("12. Cantidad de registros",
                historial.contarTransacciones() == 8);

        comprobar("13. Estados del historial",
                historial.contarPorEstado("EXITOSA") == 2
                && historial.contarPorEstado("RECHAZADA") == 5
                && historial.contarPorEstado("CANCELADA") == 1);

        comprobar("14. Totales del historial",
                historial.calcularTotalPorTipo("DEPOSITO") == 100
                && historial.calcularTotalPorTipo("TRANSFERENCIA") == 30
                && historial.calcularTotalPorTipo("RETIRO") == 0);
    }
}

