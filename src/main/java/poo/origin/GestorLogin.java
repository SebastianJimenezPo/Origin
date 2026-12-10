/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package poo.origin;

/**
 *
 * @author camilo
 */
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class GestorLogin {

    private static final int ITERACIONES = 210_000;
    private static final int LONGITUD_CLAVE = 256;
    private static final int LONGITUD_SAL = 16;

    private static final String ALGORITMO =
            "PBKDF2WithHmacSHA256";

    private static class RegistroAcceso {

        private final Usuario usuario;
        private final byte[] sal;
        private final byte[] hash;

        private RegistroAcceso(
                Usuario usuario, byte[] sal, byte[] hash) {
            this.usuario = usuario;
            this.sal = sal.clone();
            this.hash = hash.clone();
        }
    }

    private final Map<String, RegistroAcceso> registros;
    private final SecureRandom generadorAleatorio;

    private Usuario usuarioEnSesion;

    public GestorLogin() {
        registros = new HashMap<>();
        generadorAleatorio = new SecureRandom();
        usuarioEnSesion = null;
    }

    public boolean registrarAcceso(
            Usuario usuario, String contrasena) {

        if (usuario == null || !contrasenaValida(contrasena)) {
            return false;
        }

        String correo = normalizarCorreo(usuario.getCorreo());

        if (correo.isEmpty() || registros.containsKey(correo)) {
            return false;
        }

        // Evita registrar dos veces el mismo usuario.
        for (RegistroAcceso registro : registros.values()) {
            if (registro.usuario.getIdUsuario()
                    .equals(usuario.getIdUsuario())) {
                return false;
            }
        }

        byte[] sal = new byte[LONGITUD_SAL];
        generadorAleatorio.nextBytes(sal);

        byte[] hash = generarHash(contrasena, sal);

        registros.put(
                correo,
                new RegistroAcceso(usuario, sal, hash)
        );

        return true;
    }

    public Usuario iniciarSesion(
            String correo, String contrasena) {

        // Un intento de acceso no conserva una sesion anterior.
        usuarioEnSesion = null;

        if (correo == null || contrasena == null) {
            return null;
        }

        RegistroAcceso registro =
                registros.get(normalizarCorreo(correo));

        if (registro == null) {
            return null;
        }

        byte[] hashIngresado =
                generarHash(contrasena, registro.sal);

        boolean coincide = MessageDigest.isEqual(
                registro.hash, hashIngresado
        );

        Arrays.fill(hashIngresado, (byte) 0);

        if (!coincide) {
            return null;
        }

        usuarioEnSesion = registro.usuario;
        return usuarioEnSesion;
    }

    public Usuario getUsuarioEnSesion() {
        return usuarioEnSesion;
    }

    public boolean haySesionActiva() {
        return usuarioEnSesion != null;
    }

    public void cerrarSesion() {
        usuarioEnSesion = null;
    }

    private boolean contrasenaValida(String contrasena) {
        return contrasena != null
                && !contrasena.isBlank()
                && contrasena.length() >= 8;
    }

    private String normalizarCorreo(String correo) {
        return correo == null
                ? ""
                : correo.trim().toLowerCase(Locale.ROOT);
    }

    private byte[] generarHash(
            String contrasena, byte[] sal) {

        char[] caracteres = contrasena.toCharArray();

        PBEKeySpec especificacion = new PBEKeySpec(
                caracteres,
                sal,
                ITERACIONES,
                LONGITUD_CLAVE
        );

        try {
            SecretKeyFactory fabrica =
                    SecretKeyFactory.getInstance(ALGORITMO);

            return fabrica.generateSecret(
                    especificacion
            ).getEncoded();

        } catch (Exception ex) {
            throw new IllegalStateException(
                    "No fue posible procesar la contrasena.", ex
            );

        } finally {
            especificacion.clearPassword();
            Arrays.fill(caracteres, '\0');
        }
    }
}
