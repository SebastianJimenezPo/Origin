/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package poo.origin;

/**
 *
 * @author User
 */
public class CuentaCorriente extends CuentaBancaria {
    //Atributos
    private final double cupoSobregiro;
    //Metodos
    public CuentaCorriente(String numeroCuenta, String titular, double cupoSobregiro) {
        super(numeroCuenta, titular);
        if (!Double.isFinite(cupoSobregiro) || cupoSobregiro < 0) {
            throw new IllegalArgumentException("Cupo de sobregiro invalido.");
        }
        this.cupoSobregiro = cupoSobregiro;
    }

    @Override boolean puedeDebitar(double monto) {
        return estaActiva() && montoValido(monto)
                && Double.isFinite(consultarSaldo() - monto)
                && consultarSaldo() - monto >= -cupoSobregiro;
    }

    public double consultarCupoDisponible() { return cupoSobregiro + consultarSaldo(); }

    @Override public double calcularComision(double monto, boolean autenticacionFuerte) {
        if (!montoValido(monto)) return Double.NaN;
        return monto * (autenticacionFuerte ? 0.003 : 0.008);
    }

    public double getCupoSobregiro() { return cupoSobregiro; }
    public void mostrarCupo() {
        System.out.println("Cupo de sobregiro: $" + cupoSobregiro);
        System.out.println("Cupo disponible: $" + consultarCupoDisponible());
    }
}

