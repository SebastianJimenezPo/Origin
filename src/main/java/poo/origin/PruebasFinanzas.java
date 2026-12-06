/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package poo.origin;

/**
 *
 * @author User
 */
public class PruebasFinanzas {
    private static int correctas = 0;
    private static int totales = 0;
    private static void comprobar(String nombre, boolean resultado) {
        totales++;
        if (resultado) correctas++;
        System.out.println((resultado ? "OK   " : "FALLO") + " - " + nombre);
    }

    public static void main(String[] args) {
        CuentaAhorros ahorro = new CuentaAhorros("A-1", "Ana", 1000);
        CuentaCorriente corriente = new CuentaCorriente("C-1", "Ana", 200);
        CuentaInversion inversion = new CuentaInversion("I-1", "Ana", .12, 180);
        Billetera billetera = new Billetera("B-1");
        Usuario ana = new Usuario("U-1", "Ana", "ana@ejemplo.com", billetera);

        ahorro.depositar(100);
        ahorro.depositar(-10);
        ahorro.depositar(0);
        ahorro.depositar(Double.NaN);
        ahorro.depositar(Double.POSITIVE_INFINITY);
        comprobar("F1: depositos invalidos no alteran el saldo", ahorro.consultarSaldo() == 100);
        comprobar("F1: monto enorme no produce infinito", !ahorro.retirar(Double.MAX_VALUE, false));

        ahorro.cambiarEstado("INACTIVA");
        ahorro.depositar(20);
        comprobar("F2: deposito con cuenta inactiva", ahorro.consultarSaldo() == 100);
        ahorro.cambiarEstado("ACTIVA");
        ahorro.cambiarEstado("CUALQUIERA");
        comprobar("F2: solo estados validos", "ACTIVA".equals(ahorro.getEstado()));

        comprobar("F3: ahorro sin autenticacion fuerte", ahorro.calcularComision(1000, false) == 5);
        comprobar("F3: ahorro fuerte", ahorro.calcularComision(1000, true) == 0);
        comprobar("F3: corriente ordinaria", corriente.calcularComision(1000, false) == 8);
        comprobar("F3: corriente fuerte", corriente.calcularComision(1000, true) == 3);
        comprobar("F3: inversion ordinaria", inversion.calcularComision(1000, false) == 10);
        comprobar("F3: inversion fuerte", inversion.calcularComision(1000, true) == 5);

        comprobar("F4: sobregiro valido", corriente.retirar(100, true)
                && Math.abs(corriente.consultarSaldo() + 100.30) < 0.00001);
        double antes = corriente.consultarSaldo();
        comprobar("F4: exceder cupo se rechaza", !corriente.retirar(200, false)
                && corriente.consultarSaldo() == antes);

        billetera.agregarCuenta(ahorro);
        billetera.agregarCuenta(ahorro);
        billetera.agregarCuenta(corriente);
        comprobar("F5: no duplica cuentas", billetera.getCuentas().size() == 2);
        comprobar("F5: identifica cuenta registrada", ana.tieneCuenta(ahorro)
                && !ana.tieneCuenta(inversion));
        double saldoAntes = ahorro.consultarSaldo();
        comprobar("F2: transferencia sin fondos", !ahorro.transferir(corriente, 10000, false)
                && ahorro.consultarSaldo() == saldoAntes);

        System.out.println("RESULTADO: " + correctas + "/" + totales);
        if (correctas != totales) throw new AssertionError("Fallaron pruebas de Finanzas");
    }
}
