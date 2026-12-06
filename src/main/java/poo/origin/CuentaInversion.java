/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package poo.origin;

/**
 *
 * @author User
 */
public class CuentaInversion extends CuentaBancaria {
    //Atributos
    private final double tasaRendimiento;
    private final int plazoDias;
    //Metodos
    public CuentaInversion(String numeroCuenta, String titular,
                           double tasaRendimiento, int plazoDias) {
        super(numeroCuenta, titular);
        if (!Double.isFinite(tasaRendimiento) || tasaRendimiento < 0
                || plazoDias <= 0) {
            throw new IllegalArgumentException("Tasa o plazo invalidos.");
        }
        this.tasaRendimiento = tasaRendimiento;
        this.plazoDias = plazoDias;
    }

    public double calcularRendimiento() {
        return consultarSaldo() * tasaRendimiento * plazoDias / 360;
    }

    @Override public double calcularComision(double monto, boolean autenticacionFuerte) {
        if (!montoValido(monto)) return Double.NaN;
        return monto * (autenticacionFuerte ? 0.005 : 0.01);
    }

    public double getTasaRendimiento() { return tasaRendimiento; }
    public int getPlazoDias() { return plazoDias; }
    public void mostrarRendimiento() {
        System.out.printf("Tasa de rendimiento: %.2f%%%n", tasaRendimiento * 100);
        System.out.println("Plazo: " + plazoDias + " dias");
        System.out.printf("Rendimiento estimado: $%.2f%n", calcularRendimiento());
    }
}
