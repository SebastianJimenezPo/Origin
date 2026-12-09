package poo.origin;

public class LectorReconocimientoFacial extends LectorAutenticacion {
    private double toleranciaCoincidencia;
    public LectorReconocimientoFacial(String idDispositivo, double toleranciaCoincidencia) {
        super(idDispositivo, 3);
        if (!Double.isFinite(toleranciaCoincidencia)
                || toleranciaCoincidencia < 0 || toleranciaCoincidencia > 100)
            throw new IllegalArgumentException("Tolerancia facial invalida.");
        this.toleranciaCoincidencia = toleranciaCoincidencia;
    }
    @Override public String getTipoFactor() { return "FACIAL"; }
    @Override public boolean validarIdentidad(CredencialAutenticacion credencial, String idUsuario) {
        return super.validarIdentidad(credencial, idUsuario)
                && credencial.getNivelCoincidencia() >= toleranciaCoincidencia;
    }
    public double getToleranciaCoincidencia() { return toleranciaCoincidencia; }
}
