/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package poo.origin;

/**
 *
 * @author camilo
 */
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class GestorLogin {

    private static class RegistroAcceso {
        private final Usuario usuario;
        private final String contrasena;

        private RegistroAcceso(Usuario usuario, String contrasena) {
            this.usuario = usuario;
            this.contrasena = contrasena;
        }
    }

    private final Map<String, RegistroAcceso> registros;

    public GestorLogin() {
        registros = new HashMap<>();
    }

    public boolean registrarAcceso(Usuario usuario, String contrasena) {
        if (usuario == null || contrasena == null
                || contrasena.isBlank()) {
            return false;
        }

        String correo = normalizarCorreo(usuario.getCorreo());

        if (correo.isEmpty() || registros.containsKey(correo)) {
            return false;
        }

        registros.put(correo, new RegistroAcceso(usuario, contrasena));
        return true;
    }

    public Usuario iniciarSesion(String correo, String contrasena) {
        if (correo == null || contrasena == null) {
            return null;
        }

        RegistroAcceso registro = registros.get(normalizarCorreo(correo));

        if (registro == null) {
            return null;
        }

        if (!Objects.equals(registro.contrasena, contrasena)) {
            return null;
        }

        return registro.usuario;
    }

    private String normalizarCorreo(String correo) {
        return correo == null
                ? ""
                : correo.trim().toLowerCase(java.util.Locale.ROOT);
    }
}

