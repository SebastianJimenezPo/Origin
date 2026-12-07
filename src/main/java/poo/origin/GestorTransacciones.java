/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package poo.origin;

/**
 *
 * @author sebas
 */

public class GestorTransacciones {

    // Atributos
    private HistorialTransacciones historial;
    private int consecutivo;

    // Constructor
    public GestorTransacciones(HistorialTransacciones historial) {
    this.historial = historial;
    consecutivo = 1;
}

    public boolean procesar(Transaccion transaccion) {

        if (transaccion == null) {
            System.out.println("La transaccion no es valida.");
            return false;
        }
        String id = transaccion.getIdTransaccion();
        if (id == null || id.trim().isEmpty()) {
            System.out.println("El identificador no es valido.");
            transaccion.rechazar();
            return false;
        }
        if (historial.buscarPorId(id) != null) {
            System.out.println("La transaccion ya fue registrada.");
            transaccion.rechazar();
            return false;
        }
        
        
        String estado = transaccion.consultarEstado();

        if (estado.equals("CANCELADA") || estado.equals("RECHAZADA")) {

             historial.registrar(transaccion);
              return false;
        }

        if (!estado.equals("PENDIENTE")) {
            System.out.println("La transaccion ya fue ejecutada.");
             return false;
        }



        boolean resultado = transaccion.ejecutar();
        historial.registrar(transaccion);
        return resultado;
    }
    
    public String generarId() {

            String id = "TRX-AUTO-" + consecutivo;

            while (historial.buscarPorId(id) != null) {
                consecutivo++;
              id = "TRX-AUTO-" + consecutivo;
            }

            consecutivo++;

            return id;
        }

}

