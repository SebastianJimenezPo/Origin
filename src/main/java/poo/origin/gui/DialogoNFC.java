package poo.origin.gui;

import java.awt.Component;

/** Dialogo de demostracion del factor Token NFC. */
public final class DialogoNFC {

    private DialogoNFC() {
    }

    public static boolean mostrar(Component padre) {
        return DialogoFactor.mostrar(
                padre,
                "Token NFC",
                "Simula la presentacion y validacion de un token NFC.",
                "/imagenes/autenticacion/nfc.jpeg"
        );
    }
}
