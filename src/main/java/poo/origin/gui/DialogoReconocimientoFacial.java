package poo.origin.gui;

import java.awt.Component;

/** Dialogo de demostracion del factor Reconocimiento facial. */
public final class DialogoReconocimientoFacial {

    private DialogoReconocimientoFacial() {
    }

    public static boolean mostrar(Component padre) {
        return DialogoFactor.mostrar(
                padre,
                "Reconocimiento facial",
                "Simula una comprobacion facial mediante el nivel de coincidencia de una credencial de prueba.",
                "/imagenes/autenticacion/faceid.jpeg"
        );
    }
}
