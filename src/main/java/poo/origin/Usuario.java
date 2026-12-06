/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package poo.origin;

/**
 *
 * @author User
 */
public class Usuario {
    //Atributos
    private String idUsuario;
    private String nombre;
    private String correo;
    private Billetera billetera;
    //Metodos
    public Usuario(String idUsuario, String nombre, String correo, Billetera billetera) {
        if (idUsuario == null || idUsuario.isBlank()
                || nombre == null || nombre.isBlank()
                || correo == null || correo.isBlank() || billetera == null) {
            throw new IllegalArgumentException("Datos de usuario invalidos.");
        }
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.correo = correo;
        this.billetera = billetera;
    }

    public Billetera consultarBilletera() { return billetera; }

    public void actualizarCorreo(String nuevoCorreo) {
        if (nuevoCorreo != null && !nuevoCorreo.isBlank()) correo = nuevoCorreo;
    }

    /** Necesario para comprobar titularidad de cuentas antes de autorizar. */
    public boolean tieneCuenta(CuentaBancaria cuenta) {
        return "ACTIVA".equals(billetera.getEstado())
                && billetera.contieneCuenta(cuenta);
    }

    public void mostrarInformacion() {
        System.out.println("\nINFORMACION DEL USUARIO");
        System.out.println("ID: " + idUsuario);
        System.out.println("Nombre: " + nombre);
        System.out.println("Correo: " + correo);
        System.out.println("Billetera: " + billetera.getIdBilletera());
    }

    public String getIdUsuario() { return idUsuario; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
}

