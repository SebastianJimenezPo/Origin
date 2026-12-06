/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package poo.origin;

/**
 *
 * @author User
 */
public class CuentaAhorros extends CuentaBancaria {
    private double metaAhorro;

    public CuentaAhorros(String numeroCuenta, String titular, double metaAhorro) {
        super(numeroCuenta, titular);
        if (!Double.isFinite(metaAhorro) || metaAhorro <= 0) {
            throw new IllegalArgumentException("Meta de ahorro invalida.");
        }
        this.metaAhorro = metaAhorro;
    }

    public void establecerMeta(double nuevaMeta) {
        if (Double.isFinite(nuevaMeta) && nuevaMeta > 0) metaAhorro = nuevaMeta;
    }

    public double calcularProgreso() {
        return (consultarSaldo() / metaAhorro) * 100;
    }

    @Override public double calcularComision(double monto, boolean autenticacionFuerte) {
        if (!montoValido(monto)) return Double.NaN;
        return autenticacionFuerte ? 0 : monto * 0.005;
    }

    public double getMetaAhorro() { return metaAhorro; }
    public void mostrarMeta() {
        System.out.println("Meta de ahorro: $" + metaAhorro);
        System.out.printf("Progreso: %.2f%%%n", calcularProgreso());
    }
}

