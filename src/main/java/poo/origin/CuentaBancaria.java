/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package poo.origin;

/**
 *
 * @author User
 */

/** Reglas financieras comunes. No realiza comprobaciones de identidad. */
public abstract class CuentaBancaria {
    private final String numeroCuenta;
    private final String titular;
    private double saldo;
    private String estado;

    public CuentaBancaria(String numeroCuenta, String titular) {
        if (numeroCuenta == null || numeroCuenta.isBlank()
                || titular == null || titular.isBlank()) {
            throw new IllegalArgumentException("Numero y titular son obligatorios.");
        }
        this.numeroCuenta = numeroCuenta;
        this.titular = titular;
        this.saldo = 0;
        this.estado = "ACTIVA";
    }

    /** Valida importes de entrada, incluidos NaN e infinito. */
    public static boolean montoValido(double monto) {
        return Double.isFinite(monto) && monto > 0;
    }

    public double consultarSaldo() { return saldo; }

    // Se conserva void por compatibilidad con Transaccion.java actual.
    public void depositar(double monto) {
        if (!montoValido(monto) || !estaActiva()
                || !Double.isFinite(saldo + monto)) {
            System.out.println("Deposito rechazado: monto o estado invalido.");
            return;
        }
        saldo += monto;
    }

    /** El llamador debe haber realizado previamente la autorizacion. */
    public boolean retirar(double monto, boolean autenticacionFuerte) {
        if (!montoValido(monto) || !estaActiva()) return false;
        double comision = calcularComision(monto, autenticacionFuerte);
        double total = monto + comision;
        if (!montoValido(total) || !Double.isFinite(comision)
                || comision < 0 || !puedeDebitar(total)) return false;
        aplicarDebito(total);
        return true;
    }

    /** No duplica ni realiza la autorizacion; verifica las reglas financieras. */
    public boolean transferir(CuentaBancaria destino, double monto,
                              boolean autenticacionFuerte) {
        if (destino == null || destino == this || !montoValido(monto)
                || !estaActiva() || !destino.estaActiva()) return false;
        double comision = calcularComision(monto, autenticacionFuerte);
        double total = monto + comision;
        if (!Double.isFinite(comision) || comision < 0
                || !montoValido(total) || !puedeDebitar(total)
                || !Double.isFinite(destino.saldo + monto)) return false;
        // Ambas comprobaciones ocurren antes de modificar cualquiera de las cuentas.
        aplicarDebito(total);
        destino.aplicarCredito(monto);
        return true;
    }

    public abstract double calcularComision(double monto, boolean autenticacionFuerte);

    boolean puedeDebitar(double monto) {
        return estaActiva() && montoValido(monto) && saldo >= monto;
    }

    // Acceso de paquete conservado para no romper el codigo existente.
    // IMPORTANTE: no es una barrera de autorizacion frente a otras clases del paquete.
    void aplicarDebito(double monto) { saldo -= monto; }
    void aplicarCredito(double monto) { saldo += monto; }

    public String getNumeroCuenta() { return numeroCuenta; }
    public String getTitular() { return titular; }
    public String getEstado() { return estado; }
    public boolean estaActiva() { return "ACTIVA".equals(estado); }

    public void cambiarEstado(String nuevoEstado) {
        if (nuevoEstado == null) return;
        if (nuevoEstado.equalsIgnoreCase("ACTIVA")) estado = "ACTIVA";
        else if (nuevoEstado.equalsIgnoreCase("INACTIVA")) estado = "INACTIVA";
        else System.out.println("Estado de cuenta no permitido.");
    }

    public void mostrarInformacion() {
        System.out.println("Numero de cuenta: " + numeroCuenta);
        System.out.println("Titular: " + titular);
        System.out.println("Saldo: $" + String.format("%.2f", saldo));
        System.out.println("Estado: " + estado);
    }

    @Override public String toString() {
        return "Cuenta " + numeroCuenta + " | Titular: " + titular
                + " | Saldo: $" + String.format("%.2f", saldo);
    }
}