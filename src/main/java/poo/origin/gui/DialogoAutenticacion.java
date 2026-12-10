package poo.origin.gui;

import java.awt.Component;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.JOptionPane;

/**
 * Punto de entrada para que las ventanas de Operaciones soliciten
 * los factores requeridos por SistemaOrigin.
 */
public final class DialogoAutenticacion {

    private DialogoAutenticacion() {
    }

    /**
     * Muestra, en orden, los dialogos correspondientes a los factores
     * requeridos. Devuelve unicamente los factores que el usuario acepto
     * simular. Si cancela uno, se detiene el flujo.
     */
    public static List<String> solicitarFactores(
            Component padre, List<String> factoresRequeridos) {

        List<String> presentados = new ArrayList<>();

        if (factoresRequeridos == null) {
            return presentados;
        }

        for (String factor : factoresRequeridos) {
            if (factor == null) {
                continue;
            }

            boolean correcto;
            switch (factor.toUpperCase()) {
                case "HUELLA":
                    correcto = DialogoHuella.mostrar(padre);
                    break;
                case "NFC":
                    correcto = DialogoNFC.mostrar(padre);
                    break;
                case "FACIAL":
                    correcto = DialogoReconocimientoFacial.mostrar(padre);
                    break;
                default:
                    JOptionPane.showMessageDialog(
                            padre,
                            "Factor de autenticacion no reconocido: " + factor,
                            "Origin",
                            JOptionPane.ERROR_MESSAGE
                    );
                    return Collections.unmodifiableList(presentados);
            }

            if (!correcto) {
                break;
            }

            presentados.add(factor.toUpperCase());
        }

        return Collections.unmodifiableList(presentados);
    }
}
