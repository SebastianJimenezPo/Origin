package poo.origin;

public class LectorTokenNFC extends LectorAutenticacion {
    public LectorTokenNFC(String idDispositivo) { super(idDispositivo, 1); }
    @Override public String getTipoFactor() { return "NFC"; }
}
