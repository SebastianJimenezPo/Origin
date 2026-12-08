package poo.origin;

/** Resultado independiente de los detalles internos de cada lector. */
public class ResultadoAutenticacion {
    private final boolean autorizada;
    private final boolean autenticacionFuerte;
    private final String motivo;

    public ResultadoAutenticacion(boolean autorizada, boolean autenticacionFuerte, String motivo) {
        this.autorizada = autorizada;
        this.autenticacionFuerte = autorizada && autenticacionFuerte;
        this.motivo = motivo;
    }
    public boolean isAutorizada() { return autorizada; }
    public boolean isAutenticacionFuerte() { return autenticacionFuerte; }
    public String getMotivo() { return motivo; }
    @Override public String toString() {
        return "Autorizada: " + autorizada + " | Autenticacion fuerte: "
                + autenticacionFuerte + " | Motivo: " + motivo;
    }
}
