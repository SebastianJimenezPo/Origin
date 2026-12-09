/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package poo.origin;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 *
 * @author User
 */
public class Transaccion {

    // Atributos

    private final String idTransaccion;
    private final String tipo;
    private final double monto;
    private final LocalDateTime fecha;

    private String estado;

    private final CuentaBancaria cuentaOrigen;
    private final CuentaBancaria cuentaDestino;

    // Atributos de seguridad

    private final Usuario usuario;
    private final GestorAutenticacion gestorAutenticacion;

    private final List<VerificacionAutenticacion> verificaciones;

    private ResultadoAutenticacion resultadoAutenticacion;


    // Constructor

    public Transaccion(
            String idTransaccion,
            String tipo,
            double monto,
            Usuario usuario,
            CuentaBancaria cuentaOrigen,
            CuentaBancaria cuentaDestino,
            GestorAutenticacion gestorAutenticacion,
            List<VerificacionAutenticacion> verificaciones) {

        this.idTransaccion = idTransaccion;

        if (tipo == null) {
            this.tipo = "";
        } else {
            this.tipo = tipo.trim().toUpperCase(Locale.ROOT);
        }

        this.monto = monto;
        this.usuario = usuario;

        this.cuentaOrigen = cuentaOrigen;
        this.cuentaDestino = cuentaDestino;

        this.gestorAutenticacion = gestorAutenticacion;

        // Copia defensiva para evitar cambios externos en la lista.

        this.verificaciones = verificaciones == null
                ? new ArrayList<>()
                : new ArrayList<>(verificaciones);

        this.fecha = LocalDateTime.now();
        this.estado = "PENDIENTE";
    }

    // Todas las transacciones requieren autenticacion.

    public boolean requiereAutenticacion() {
        return true;
    }


    // Verificar la identidad del usuario mediante los factores requeridos.

    private boolean autenticar() {

        resultadoAutenticacion = gestorAutenticacion.autenticar(
                usuario,
                tipo,
                monto,
                verificaciones
        );

        System.out.println(resultadoAutenticacion);

        return resultadoAutenticacion.isAutorizada();
    }
    // Comprobar si se obtuvo autenticacion fuerte.

    private boolean esAutenticacionFuerte() {
        return resultadoAutenticacion != null
                && resultadoAutenticacion.isAutenticacionFuerte();
    }

    // Validar las condiciones iniciales de la transaccion.

    private boolean validarDatos() {

        if (idTransaccion == null || idTransaccion.isBlank()) {

            System.out.println("Identificador invalido.");

            return false;
        }

        if (!CuentaBancaria.montoValido(monto)) {

            System.out.println("Monto invalido.");

            return false;
        }

        if (usuario == null || gestorAutenticacion == null) {

            System.out.println(
                    "La transaccion requiere autenticacion."
            );

            return false;
        }

        return tipo.equals("DEPOSITO")
                || tipo.equals("RETIRO")
                || tipo.equals("TRANSFERENCIA");
    }


    // Validar titularidad y cuentas necesarias para la operacion.

    private boolean validarCuentas() {

        switch (tipo) {

            case "DEPOSITO":

                if (cuentaDestino == null
                        || !usuario.tieneCuenta(cuentaDestino)) {

                    System.out.println(
                            "La cuenta de deposito no pertenece al usuario."
                    );

                    return false;
                }

                return cuentaDestino.estaActiva();


            case "RETIRO":

                if (cuentaOrigen == null
                        || !usuario.tieneCuenta(cuentaOrigen)) {

                    System.out.println(
                            "El usuario no puede operar esta cuenta."
                    );

                    return false;
                }
                return cuentaOrigen.estaActiva();


            case "TRANSFERENCIA":

                if (cuentaOrigen == null || cuentaDestino == null) {
                    return false;
                }

                if (cuentaOrigen == cuentaDestino) {

                    System.out.println(
                            "Las cuentas deben ser diferentes."
                    );

                    return false;
                }
                if (!usuario.tieneCuenta(cuentaOrigen)) {

                    System.out.println(
                            "La cuenta de origen no pertenece al usuario."
                    );

                    return false;
                }

                return cuentaOrigen.estaActiva()
                        && cuentaDestino.estaActiva();


            default:

                return false;
        }
    }


    // Ejecutar la transaccion.

    public boolean ejecutar() {

        // Evitar que una transaccion sea procesada dos veces.

        if (!estado.equals("PENDIENTE")) {

            System.out.println(
                    "La transaccion ya fue procesada."
            );

            return false;
        }


        // Validar los datos y la titularidad.

        if (!validarDatos() || !validarCuentas()) {

            rechazar();

            return false;
        }


        // Verificar la autenticacion multifactor.

        if (!autenticar()) {

            System.out.println("Autenticacion fallida.");

            rechazar();

            return false;
        }


        // Ejecutar la operacion financiera correspondiente.

        boolean operacionExitosa;

        switch (tipo) {

            case "DEPOSITO":

                operacionExitosa = ejecutarDeposito();

                break;


            case "RETIRO":

                operacionExitosa = ejecutarRetiro();

                break;


            case "TRANSFERENCIA":

                operacionExitosa = ejecutarTransferencia();

                break;


            default:

                operacionExitosa = false;

                break;
        }


        // Actualizar el estado de acuerdo con el resultado.

        if (operacionExitosa) {

            estado = "EXITOSA";

        } else {

            estado = "RECHAZADA";
        }

        return operacionExitosa;
    }


    // Ejecutar un deposito.

    private boolean ejecutarDeposito() {

        double saldoAnterior =
                cuentaDestino.consultarSaldo();

        // Evitar desbordamientos numericos.

        if (!Double.isFinite(saldoAnterior + monto)) {

            return false;
        }

        cuentaDestino.depositar(monto);

        // Confirmar que el saldo realmente cambio.

        return cuentaDestino.consultarSaldo() > saldoAnterior;
    }


    // Ejecutar un retiro.

    private boolean ejecutarRetiro() {

        return cuentaOrigen.retirar(
                monto,
                esAutenticacionFuerte()
        );
    }


    // Ejecutar una transferencia.

    private boolean ejecutarTransferencia() {

        return cuentaOrigen.transferir(
                cuentaDestino,
                monto,
                esAutenticacionFuerte()
        );
    }


    // Cancelar una transaccion pendiente.

    public void cancelar() {

        if (estado.equals("PENDIENTE")) {

            estado = "CANCELADA";
        }
    }


    // Rechazar una transaccion pendiente.

    public void rechazar() {

        if (estado.equals("PENDIENTE")) {

            estado = "RECHAZADA";
        }
    }


    // Consultar el estado de la transaccion.

    public String consultarEstado() {
        return estado;
    }


    // Metodos accesores.

    public String getIdTransaccion() {
        return idTransaccion;
    }

    public String getTipo() {
        return tipo;
    }

    public double getMonto() {
        return monto;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public CuentaBancaria getCuentaOrigen() {
        return cuentaOrigen;
    }

    public CuentaBancaria getCuentaDestino() {
        return cuentaDestino;
    }

    public ResultadoAutenticacion getResultadoAutenticacion() {
        return resultadoAutenticacion;
    }


    // Mostrar informacion de la transaccion.

    public void mostrarInformacion() {

        System.out.println("\nINFORMACION DE TRANSACCION");

        System.out.println("ID: " + idTransaccion);
        System.out.println("Tipo: " + tipo);
        System.out.println("Monto: $" + monto);
        System.out.println("Fecha: " + fecha);
        System.out.println("Estado: " + estado);
    }
}