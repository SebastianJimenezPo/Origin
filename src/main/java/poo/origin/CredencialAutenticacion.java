package poo.origin;

import java.time.LocalDate;

/** Credencial asociada a un usuario y a un factor de autenticacion. */
public class CredencialAutenticacion {
    private String idUsuario;
    private String tipo;
    private String identificador;
    private LocalDate fechaExpiracion;
    private double nivelCoincidencia;

    public CredencialAutenticacion(String idUsuario, String tipo,
            String identificador, LocalDate fechaExpiracion,
            double nivelCoincidencia) {
        if (idUsuario == null || idUsuario.isBlank()
                || tipo == null || tipo.isBlank()
                || identificador == null || identificador.isBlank()
                || fechaExpiracion == null
                || !Double.isFinite(nivelCoincidencia)
                || nivelCoincidencia < 0 || nivelCoincidencia > 100) {
            throw new IllegalArgumentException("Datos de credencial invalidos.");
        }
        this.idUsuario = idUsuario;
        this.tipo = tipo.toUpperCase();
        this.identificador = identificador;
        this.fechaExpiracion = fechaExpiracion;
        this.nivelCoincidencia = nivelCoincidencia;
    }

    public CredencialAutenticacion(String idUsuario, String tipo,
            String identificador, LocalDate fechaExpiracion) {
        this(idUsuario, tipo, identificador, fechaExpiracion, 100);
    }

    /** Constructor antiguo conservado para compatibilidad con el proyecto. */
    @Deprecated
    public CredencialAutenticacion(String tipo, String identificador,
            LocalDate fechaExpiracion, double nivelCoincidencia) {
        this("USUARIO-LEGACY", tipo, identificador, fechaExpiracion, nivelCoincidencia);
    }

    @Deprecated
    public CredencialAutenticacion(String tipo, String identificador,
            LocalDate fechaExpiracion) {
        this("USUARIO-LEGACY", tipo, identificador, fechaExpiracion, 100);
    }

    public boolean estaVigente() {
        return fechaExpiracion != null && !LocalDate.now().isAfter(fechaExpiracion);
    }
    public boolean perteneceA(String id) { return idUsuario.equals(id); }
    public String getIdUsuario() { return idUsuario; }
    public String getTipo() { return tipo; }
    public String getIdentificador() { return identificador; }
    public LocalDate getFechaExpiracion() { return fechaExpiracion; }
    public double getNivelCoincidencia() { return nivelCoincidencia; }

    @Override public String toString() {
        return "Credencial: " + tipo + " | Usuario: " + idUsuario
                + " | Identificador: " + identificador
                + " | Vence: " + fechaExpiracion;
    }
}
