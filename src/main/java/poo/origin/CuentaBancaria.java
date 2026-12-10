/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package poo.origin;

/**
 *
 * @author User
 */
/**
 * Reglas financieras comunes. No realiza comprobaciones de identidad.
 */
public abstract class CuentaBancaria {

    // Atributos

    private final String numeroCuenta;
    private final String titular;

    private double saldo;
    private String estado;


    // Constructor

    public CuentaBancaria(String numeroCuenta, String titular) {

        if (numeroCuenta == null || numeroCuenta.isBlank()
                || titular == null || titular.isBlank()) {

            throw new IllegalArgumentException(
                    "Numero y titular son obligatorios."
            );
        }

        this.numeroCuenta = numeroCuenta;
        this.titular = titular;

        this.saldo = 0;
        this.estado = "ACTIVA";
    }


    // Validar montos, incluidos NaN e infinito.

    public static boolean montoValido(double monto) {

        return Double.isFinite(monto) && monto > 0;
    }


    // Consultar el saldo de la cuenta.

    public double consultarSaldo() {
        return saldo;
    }


    // OPERACIONES FINANCIERAS INTERNAS
    // Acceso de paquete: no pueden invocarse desde la GUI
    // si esta se encuentra en un paquete diferente.


    // Realizar un deposito.

    final void depositar(double monto) {

        if (!montoValido(monto)
                || !estaActiva()
                || !Double.isFinite(saldo + monto)) {

            System.out.println(
                    "Deposito rechazado: monto o estado invalido."
            );

            return;
        }

        aplicarCredito(monto);
    }


    // Realizar un retiro.
    // La autenticacion debe realizarse previamente
    // mediante Transaccion.

    final boolean retirar(
            double monto,
            boolean autenticacionFuerte) {

        if (!montoValido(monto) || !estaActiva()) {
            return false;
        }

        double comision =
                calcularComision(monto, autenticacionFuerte);

        double total = monto + comision;


        // Validar la comision y el valor total del retiro.

        if (!montoValido(total)
                || !Double.isFinite(comision)
                || comision < 0
                || !puedeDebitar(total)) {

            return false;
        }


        // Evitar retiros que no produzcan un cambio real.

        if (saldo - total >= saldo) {
            return false;
        }


        // Modificar el saldo solamente despues de validar.

        aplicarDebito(total);

        return true;
    }


    // Realizar una transferencia entre cuentas.

    final boolean transferir(
            CuentaBancaria destino,
            double monto,
            boolean autenticacionFuerte) {


        // Validar las cuentas y el monto.

        if (destino == null
                || destino == this
                || !montoValido(monto)
                || !estaActiva()
                || !destino.estaActiva()) {

            return false;
        }


        // Calcular el valor total incluyendo la comision.

        double comision =
                calcularComision(monto, autenticacionFuerte);

        double total = monto + comision;


        // Validar antes de modificar cualquiera de las cuentas.

        if (!Double.isFinite(comision)
                || comision < 0
                || !montoValido(total)
                || !puedeDebitar(total)
                || !Double.isFinite(destino.saldo + monto)) {

            return false;
        }


        // Evitar movimientos que no produzcan cambios reales
        // debido a los limites de precision de double.

        if (saldo - total >= saldo
                || destino.saldo + monto <= destino.saldo) {

            return false;
        }


        // Aplicar los movimientos despues de validar ambas cuentas.

        aplicarDebito(total);
        destino.aplicarCredito(monto);

        return true;
    }


    // Calcular la comision segun el tipo de cuenta.
    // Cada subclase implementa su propia politica.

    public abstract double calcularComision(
            double monto,
            boolean autenticacionFuerte);


    // Comprobar si la cuenta permite realizar un debito.
    // CuentaCorriente redefine este metodo para el sobregiro.

    boolean puedeDebitar(double monto) {

        return estaActiva()
                && montoValido(monto)
                && saldo >= monto;
    }


    // MODIFICACION PRIVADA DEL SALDO
    // Ninguna otra clase puede invocar estos metodos directamente.

    private void aplicarDebito(double monto) {
        saldo -= monto;
    }

    private void aplicarCredito(double monto) {
        saldo += monto;
    }


    // Metodos accesores

    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public String getTitular() {
        return titular;
    }

    public String getEstado() {
        return estado;
    }

    public boolean estaActiva() {
        return "ACTIVA".equals(estado);
    }


    // Cambiar el estado de la cuenta.
    // Operacion administrativa interna.

    final void cambiarEstado(String nuevoEstado) {

        if (nuevoEstado == null) {
            return;
        }

        if (nuevoEstado.equalsIgnoreCase("ACTIVA")) {

            estado = "ACTIVA";

        } else if (nuevoEstado.equalsIgnoreCase("INACTIVA")) {

            estado = "INACTIVA";

        } else {

            System.out.println(
                    "Estado de cuenta no permitido."
            );
        }
    }


    // Mostrar informacion de la cuenta.

    public void mostrarInformacion() {

        System.out.println(
                "Numero de cuenta: " + numeroCuenta
        );

        System.out.println(
                "Titular: " + titular
        );

        System.out.println(
                "Saldo: $" + String.format("%.2f", saldo)
        );

        System.out.println(
                "Estado: " + estado
        );
    }

    // Representacion textual del objeto.

    @Override
    public String toString() {

        return "Cuenta " + numeroCuenta
                + " | Titular: " + titular
                + " | Saldo: $"
                + String.format("%.2f", saldo);
    }
}
