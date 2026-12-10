package poo.origin.gui;

import java.awt.Component;

/** Dialogo de demostracion del factor Huella digital. */
public final class DialogoHuella {

    private DialogoHuella() {
    }

    public static boolean mostrar(Component padre) {
        return DialogoFactor.mostrar(
                padre,
                "Huella digital",
                "Simula la validacion de una credencial de huella dactilar.",
                "/imagenes/autenticacion/huella.jpeg"
        );
    }
}
