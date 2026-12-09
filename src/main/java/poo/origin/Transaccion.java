/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package poo.origin;

import java.time.LocalDateTime;
import java.util.List;

/**
 *
 * @author User
 */
public class Transaccion {
    //Atributos
    private String idTransaccion;
    private String tipo;
    private double monto;
    private LocalDateTime fecha;
    private String estado;
    private boolean autenticacionRequerida;
    private CuentaBancaria cuentaOrigen;
    private CuentaBancaria cuentaDestino;
    private LectorAutenticacion lector;
    private CredencialAutenticacion credencial;
    private Usuario usuario;
    private GestorAutenticacion gestorAutenticacion;
    private List<VerificacionAutenticacion> verificaciones;
    private ResultadoAutenticacion resultadoAutenticacion;
    //Metodos
    public Transaccion(String idTransaccion, String tipo, double monto,
            boolean autenticacionRequerida,CuentaBancaria cuentaOrigen,
            CuentaBancaria cuentaDestino,LectorAutenticacion lector,
            CredencialAutenticacion credencial) {
        this.idTransaccion = idTransaccion;
        if (tipo == null) {
               this.tipo = "";
        } else {
               this.tipo = tipo.toUpperCase();
        }
        this.monto = monto;
        this.autenticacionRequerida = autenticacionRequerida;
        this.cuentaOrigen = cuentaOrigen;
        this.cuentaDestino = cuentaDestino;
        this.lector = lector;
        this.credencial = credencial;
        this.fecha = LocalDateTime.now();
        this.estado = "PENDIENTE";
    }

    /** Constructor recomendado: aplica automaticamente la politica de riesgo y MFA. */
    public Transaccion(String idTransaccion, String tipo, double monto,
            Usuario usuario, CuentaBancaria cuentaOrigen, CuentaBancaria cuentaDestino,
            GestorAutenticacion gestorAutenticacion,
            List<VerificacionAutenticacion> verificaciones) {
        this(idTransaccion, tipo, monto, true, cuentaOrigen, cuentaDestino, null, null);
        this.usuario = usuario;
        this.gestorAutenticacion = gestorAutenticacion;
        this.verificaciones = verificaciones;
    }

    public boolean requiereAutenticacion() {
        return autenticacionRequerida;
    }

    private boolean autenticar() {
        if (gestorAutenticacion != null) {
            resultadoAutenticacion = gestorAutenticacion.autenticar(
                    usuario, tipo, monto, verificaciones);
            System.out.println(resultadoAutenticacion);
            return resultadoAutenticacion.isAutorizada();
        }
        if (!autenticacionRequerida) return true;
        if (lector == null || credencial == null) return false;
        return lector.validarIdentidad(credencial);
    }

    private boolean esAutenticacionFuerte() {
        if (resultadoAutenticacion != null)
            return resultadoAutenticacion.isAutenticacionFuerte();
        return autenticacionRequerida && lector != null && credencial != null
                && lector.getNivelSeguridad() >= 2;
    }

    public ResultadoAutenticacion getResultadoAutenticacion() {
        return resultadoAutenticacion;
    }

    public boolean ejecutar() {
        if (!estado.equals("PENDIENTE")) {
            System.out.println("La transaccion ya fue procesada.");
            return false;
        }
        if (!Double.isFinite(monto) || monto <= 0) {
        estado = "RECHAZADA";
        return false;
       }
        
        if (usuario == null || gestorAutenticacion == null) {
                System.out.println("La transaccion requiere el nuevo sistema de seguridad.");
                estado = "RECHAZADA";
            return false;
        }
        
        if (tipo.equals("DEPOSITO")) {

        if (!usuario.tieneCuenta(cuentaDestino)) {
        System.out.println("La cuenta de deposito no pertenece al usuario.");
        estado = "RECHAZADA";
        return false;
    }

        } else if (tipo.equals("RETIRO")
            || tipo.equals("TRANSFERENCIA")) {

            if (!usuario.tieneCuenta(cuentaOrigen)) {
            System.out.println("El usuario no puede operar esta cuenta.");
            estado = "RECHAZADA";
        return false;
        }
    }



        if (("RETIRO".equals(tipo) ||"TRANSFERENCIA".equals(tipo)) && !autenticacionRequerida) {

            estado = "RECHAZADA";
            return false;
        }
        if (!autenticar()) {
            System.out.println("Autenticacion fallida.");
            estado = "RECHAZADA";
            return false;
        }
        boolean autenticacionFuerte = esAutenticacionFuerte();
        
        switch (tipo) {

              
        case "DEPOSITO":

              if (cuentaDestino == null) {
                      estado = "RECHAZADA";
                 return false;
               }

              if (!cuentaDestino.estaActiva()) {
                     estado = "RECHAZADA";
                 return false;
                }

         double saldoAnterior = cuentaDestino.consultarSaldo();

                 if (!Double.isFinite(saldoAnterior + monto)) {
                      estado = "RECHAZADA";
                     return false;
                 }       

             cuentaDestino.depositar(monto);

             if (cuentaDestino.consultarSaldo() > saldoAnterior) {
                       estado = "EXITOSA";
                 return true;
            } else {
                     estado = "RECHAZADA";
                 return false;
            }

             case "RETIRO":

                if (cuentaOrigen == null) {
                 estado = "RECHAZADA";
                     return false;
                }

                 boolean retiroExitoso = cuentaOrigen.retirar(monto, autenticacionFuerte);

                if (retiroExitoso) {
                   estado = "EXITOSA";
                 return true;
                } else {
                      estado = "RECHAZADA";
                     return false;
                }


             case "TRANSFERENCIA":

                    if (cuentaOrigen == null || cuentaDestino == null) {
                      estado = "RECHAZADA";
                      return false;
                    }

                 boolean transferenciaExitosa = cuentaOrigen.transferir(
                cuentaDestino, monto, autenticacionFuerte);

                if (transferenciaExitosa) {
                   estado = "EXITOSA";
                     return true;
                } else {
                   estado = "RECHAZADA";
                 return false;
                }


            default:

                System.out.println("Tipo de transaccion desconocido.");
                estado = "RECHAZADA";
                return false;
        }

    }

    public void cancelar() {
        if (estado.equals("PENDIENTE")) {
            estado = "CANCELADA";
        }
    }
    
    public void rechazar() {
        if (estado.equals("PENDIENTE")) {
        estado = "RECHAZADA";
        }
    }


    public String consultarEstado() {
        return estado;
    }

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

    public void mostrarInformacion() {
        System.out.println("\nINFORMACION DE TRANSACCION");
        System.out.println("ID: " + idTransaccion);
        System.out.println("Tipo: " + tipo);
        System.out.println("Monto: $" + monto);
        System.out.println("Fecha: " + fecha);
        System.out.println("Estado: " + estado);
    }
    
public CuentaBancaria getCuentaOrigen() {
    return cuentaOrigen;
}

public CuentaBancaria getCuentaDestino() {
    return cuentaDestino;
}

}

