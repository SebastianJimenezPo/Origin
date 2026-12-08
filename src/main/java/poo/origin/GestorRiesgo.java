package poo.origin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Define los factores obligatorios de acuerdo con el monto de la operacion. */
public class GestorRiesgo {
    public List<String> obtenerFactoresRequeridos(String tipoOperacion, double monto) {
        if (tipoOperacion == null || tipoOperacion.isBlank()
                || !Double.isFinite(monto) || monto <= 0)
            return Collections.emptyList();
        String tipo = tipoOperacion.toUpperCase();
        if (!tipo.equals("DEPOSITO") && !tipo.equals("RETIRO")
                && !tipo.equals("TRANSFERENCIA"))
            return Collections.emptyList();

        List<String> factores = new ArrayList<>();
        factores.add("HUELLA");
        if (monto > 50000) factores.add("NFC");
        if (monto > 150000) factores.add("FACIAL");
        return Collections.unmodifiableList(factores);
    }
}
