/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package poo.origin;

/**
 *
 * @author sebas
 */
import java.util.ArrayList;

public class HistorialTransacciones {

    // Atributos
    private ArrayList<Transaccion> transacciones;

    // Constructor
    public HistorialTransacciones() {
        transacciones = new ArrayList<>();
    }

    public void registrar(Transaccion transaccion) {

        if (transaccion == null) {
        System.out.println("La transaccion no es valida.");
        return;
        }
        String id = transaccion.getIdTransaccion();
        if (id == null || id.trim().isEmpty()) {
        System.out.println("El identificador no es valido.");
        return;
        }
        if (buscarPorId(id) != null) {
        System.out.println("La transaccion ya esta registrada.");
        return;
        }
        transacciones.add(transaccion);
        System.out.println("Transaccion registrada correctamente.");
    }
    public Transaccion buscarPorId(String id) {

        if (id == null) {
            return null;
        }

        for (Transaccion transaccion : transacciones) {

         if (id.equals(transaccion.getIdTransaccion())) {
            return transaccion;
            }
        }

        return null;
    }
    public void mostrarHistorial() {

        System.out.println("\nHISTORIAL DE TRANSACCIONES");

        if (transacciones.isEmpty()) {
             System.out.println("No hay transacciones registradas.");
          return;
        }   

        for (Transaccion transaccion : transacciones) {
          transaccion.mostrarInformacion();
        }
    }
    
    public ArrayList<Transaccion> getTransacciones() {
        return new ArrayList<>(transacciones);
    }
    
    public ArrayList<Transaccion> buscarPorEstado(String estado) {

             ArrayList<Transaccion> resultados = new ArrayList<>();

         if (estado == null) {
               return resultados;
            }

        for (Transaccion transaccion : transacciones) {

            if (estado.equalsIgnoreCase(
                transaccion.consultarEstado())) {

            resultados.add(transaccion);
        }
    }   

    return resultados;
    }
    
    public ArrayList<Transaccion> buscarPorTipo(String tipo) {

            ArrayList<Transaccion> resultados = new ArrayList<>();

            if (tipo == null) {
                  return resultados;
            }

            for (Transaccion transaccion : transacciones) {

                 if (tipo.equalsIgnoreCase(transaccion.getTipo())) {
                 resultados.add(transaccion);
            }
    }

        return resultados;
    }
    
    public int contarTransacciones() {
         return transacciones.size();
    }
    
public void mostrarResumen() {

    int exitosas = 0;
    int rechazadas = 0;
    int canceladas = 0;
    int pendientes = 0;

    double totalDepositos = 0;
    double totalRetiros = 0;
    double totalTransferencias = 0;

    for (Transaccion transaccion : transacciones) {

        String estado = transaccion.consultarEstado();
        String tipo = transaccion.getTipo();
        double monto = transaccion.getMonto();

        if (estado.equals("EXITOSA")) {

            exitosas++;

            if (tipo.equals("DEPOSITO")) {
                totalDepositos += monto;

            } else if (tipo.equals("RETIRO")) {
                totalRetiros += monto;

            } else if (tipo.equals("TRANSFERENCIA")) {
                totalTransferencias += monto;
            }

        } else if (estado.equals("RECHAZADA")) {
            rechazadas++;

        } else if (estado.equals("CANCELADA")) {
            canceladas++;

        } else if (estado.equals("PENDIENTE")) {
            pendientes++;
        }
    }

    System.out.println("\n===== RESUMEN DE TRANSACCIONES =====");

    System.out.println("Total registradas: "
            + transacciones.size());

    System.out.println("Exitosas: " + exitosas);
    System.out.println("Rechazadas: " + rechazadas);
    System.out.println("Canceladas: " + canceladas);
    System.out.println("Pendientes: " + pendientes);

    System.out.println("\nMONTOS DE OPERACIONES EXITOSAS");

    System.out.println("Depositos: $" + totalDepositos);
    System.out.println("Retiros: $" + totalRetiros);
    System.out.println("Transferencias: $" + totalTransferencias);
}

public int contarPorEstado(String estado) {

    int contador = 0;

    if (estado == null) {
        return 0;
    }

    for (Transaccion transaccion : transacciones) {

        if (transaccion.consultarEstado()
                .equalsIgnoreCase(estado)) {

            contador++;
        }
    }

    return contador;
}

public double calcularTotalPorTipo(String tipo) {

    double total = 0;

    if (tipo == null) {
        return 0;
    }

    for (Transaccion transaccion : transacciones) {

        if (transaccion.getTipo().equalsIgnoreCase(tipo)&& transaccion.consultarEstado().equals("EXITOSA")) {

            total = total + transaccion.getMonto();
        }
    }

    return total;
}

public ArrayList<Transaccion> buscarPorCuenta(CuentaBancaria cuenta) {

    ArrayList<Transaccion> resultados = new ArrayList<>();

    if (cuenta == null) {
        return resultados;
    }

    for (Transaccion transaccion : transacciones) {

        if (transaccion.getCuentaOrigen() == cuenta
                || transaccion.getCuentaDestino() == cuenta) {

            resultados.add(transaccion);
        }
    }

    return resultados;
}


    
        
}
