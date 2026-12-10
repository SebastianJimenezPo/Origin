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

    private static int aprobadas = 0;
    private static int ejecutadas = 0;

    private static void verificar(String nombre, boolean condicion) {
        ejecutadas++;

        if (condicion) {
            aprobadas++;
            System.out.println("OK - " + nombre);
        } else {
            System.out.println("ERROR - " + nombre);
        }
    }

    public static void main(String[] args) {

        Usuario carlos = new Usuario(
                "USR-001", "Carlos", "carlos@origin.com",
                new Billetera("B-001")
        );

        Usuario laura = new Usuario(
                "USR-002", "Laura", "laura@origin.com",
                new Billetera("B-002")
        );

        GestorLogin login = new GestorLogin();

        verificar("Registrar Carlos",
                login.registrarAcceso(carlos, "Origin123"));

        verificar("Registrar Laura",
                login.registrarAcceso(laura, "Laura2026"));

        verificar("Rechazar correo duplicado",
                !login.registrarAcceso(carlos, "OtraClave123"));

        verificar("Rechazar contrasena corta",
                !login.registrarAcceso(
                        new Usuario(
                                "USR-003", "Ana", "ana@origin.com",
                                new Billetera("B-003")
                        ),
                        "123"
                ));

        verificar("Rechazar contrasena de siete caracteres",
                !login.registrarAcceso(
                        new Usuario(
                                "USR-004", "Eva", "eva@origin.com",
                                new Billetera("B-004")
                        ),
                        "1234567"
                ));

        verificar("Aceptar contrasena de ocho caracteres",
                login.registrarAcceso(
                        new Usuario(
                                "USR-005", "Mario", "mario@origin.com",
                                new Billetera("B-005")
                        ),
                        "12345678"
                ));

        Usuario accesoCarlos = login.iniciarSesion(
                "CARLOS@ORIGIN.COM", "Origin123"
        );

        verificar("Login correcto conserva identidad",
                accesoCarlos == carlos);

        verificar("Sesion activa de Carlos",
                login.haySesionActiva()
                && login.getUsuarioEnSesion() == carlos);

        verificar("Contrasena incorrecta rechazada",
                login.iniciarSesion(
                        "carlos@origin.com", "incorrecta"
                ) == null);

        verificar("Intento fallido no mantiene sesion",
                !login.haySesionActiva());

        verificar("Usuario inexistente rechazado",
                login.iniciarSesion(
                        "nadie@origin.com", "Origin123"
                ) == null);

        Usuario accesoLaura = login.iniciarSesion(
                "laura@origin.com", "Laura2026"
        );

        verificar("Login Laura devuelve a Laura",
                accesoLaura == laura);

        verificar("Billeteras independientes",
                accesoLaura.consultarBilletera()
                != carlos.consultarBilletera());

        login.cerrarSesion();

        verificar("Cerrar sesion",
                !login.haySesionActiva()
                && login.getUsuarioEnSesion() == null);

        System.out.println("\nRESULTADO: "
                + aprobadas + "/" + ejecutadas);

        if (aprobadas != ejecutadas) {
            throw new AssertionError(
                    "Fallaron las pruebas de login."
            );
        }
    }
}