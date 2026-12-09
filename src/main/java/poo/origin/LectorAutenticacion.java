package poo.origin;

public abstract class LectorAutenticacion {
    private String idDispositivo;
    private int nivelSeguridad;
    private String estado;

    public LectorAutenticacion(String idDispositivo, int nivelSeguridad) {
        if (idDispositivo == null || idDispositivo.isBlank())
            throw new IllegalArgumentException("ID de lector invalido.");
        this.idDispositivo = idDispositivo;
        this.nivelSeguridad = nivelSeguridad;
        this.estado = "ACTIVO";
    }

    public boolean verificarEstado() { return "ACTIVO".equalsIgnoreCase(estado); }
    public abstract String getTipoFactor();

    /** Valida tipo, vigencia, estado y propietario de la credencial. */
    public boolean validarIdentidad(CredencialAutenticacion credencial, String idUsuario) {
        return verificarEstado() && credencial != null && idUsuario != null
                && credencial.estaVigente()
                && credencial.getTipo().equalsIgnoreCase(getTipoFactor())
                && credencial.perteneceA(idUsuario);
    }

    /** Metodo legado; no debe usarse para operaciones nuevas. */
    @Deprecated
    public boolean validarIdentidad(CredencialAutenticacion credencial) {
        return validarIdentidad(credencial, credencial == null ? null : credencial.getIdUsuario());
    }

    public String getIdDispositivo() { return idDispositivo; }
    public int getNivelSeguridad() { return nivelSeguridad; }
    public String getEstado() { return estado; }
    public void cambiarEstado(String nuevoEstado) {
        if ("ACTIVO".equalsIgnoreCase(nuevoEstado)) estado = "ACTIVO";
        else if ("INACTIVO".equalsIgnoreCase(nuevoEstado)) estado = "INACTIVO";
    }
    @Override public String toString() {
        return "Lector: " + idDispositivo + " | Nivel de seguridad: "
                + nivelSeguridad + " | Estado: " + estado;
    }
}
