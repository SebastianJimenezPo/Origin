/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package poo.origin;

/**
 *
 * @author camilo
 */

public class PruebasLogin {

    public static void main(String[] args) {

        Billetera billetera = new Billetera("B-001");

        Usuario usuario = new Usuario(
                "USR-001",
                "Carlos",
                "carlos@origin.com",
                billetera
        );

        GestorLogin login = new GestorLogin();

        boolean registrado =
                login.registrarAcceso(usuario, "Origin123");

        Usuario correcto = login.iniciarSesion(
                "carlos@origin.com", "Origin123"
        );

        Usuario incorrecto = login.iniciarSesion(
                "carlos@origin.com", "claveIncorrecta"
        );

        Usuario inexistente = login.iniciarSesion(
                "nadie@origin.com", "Origin123"
        );

        boolean duplicado =
                login.registrarAcceso(usuario, "OtraClave");

        System.out.println("Registro correcto: " + registrado);
        System.out.println("Login correcto: " + (correcto == usuario));
        System.out.println("Clave incorrecta rechazada: "
                + (incorrecto == null));
        System.out.println("Usuario inexistente rechazado: "
                + (inexistente == null));
        System.out.println("Registro duplicado rechazado: "
                + !duplicado);
    }
}

