package poo.origin;

/** Un factor presentado para autenticar una operacion. */
public class VerificacionAutenticacion {
    private final LectorAutenticacion lector;
    private final CredencialAutenticacion credencial;

    public VerificacionAutenticacion(LectorAutenticacion lector,
            CredencialAutenticacion credencial) {
        this.lector = lector;
        this.credencial = credencial;
    }
    public LectorAutenticacion getLector() { return lector; }
    public CredencialAutenticacion getCredencial() { return credencial; }
    public String getTipoFactor() { return lector == null ? "DESCONOCIDO" : lector.getTipoFactor(); }
}
