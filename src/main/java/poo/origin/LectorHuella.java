package poo.origin;

public class LectorHuella extends LectorAutenticacion {
    public LectorHuella(String idDispositivo) { super(idDispositivo, 2); }
    @Override public String getTipoFactor() { return "HUELLA"; }
}
