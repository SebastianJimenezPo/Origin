package poo.origin;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Origin {
    public static void main(String[] args) {
        System.out.println("BIENVENIDO A ORIGIN");
        Billetera billetera = new Billetera("BILL-001");
        Usuario usuario = new Usuario("USR-001", "Carlos Rodriguez", "carlos@origin.com", billetera);
        usuario.mostrarInformacion();

        CuentaAhorros ahorros = new CuentaAhorros("CTA-001", "Carlos Rodriguez", 10000);
        CuentaCorriente corriente = new CuentaCorriente("CTA-002", "Carlos Rodriguez", 2000);
        CuentaInversion inversion = new CuentaInversion("CTA-003", "Carlos Rodriguez", 0.12, 180);
        billetera.agregarCuenta(ahorros);
        billetera.agregarCuenta(corriente);
        billetera.agregarCuenta(inversion);
        
        // Saldos iniciales para la demostracion
        ahorros.depositar(300000);
        corriente.depositar(100000);


        HistorialTransacciones historial = new HistorialTransacciones();
        GestorTransacciones gestor = new GestorTransacciones(historial);

        // Lectores y credenciales vinculados al mismo usuario.
        LectorHuella lectorHuella = new LectorHuella("HUELLA-001");
        LectorReconocimientoFacial lectorFacial = new LectorReconocimientoFacial("FACIAL-001", 90);
        LectorTokenNFC lectorNFC = new LectorTokenNFC("NFC-001");
        LocalDate vencimiento = LocalDate.now().plusDays(30);
        CredencialAutenticacion credencialHuella = new CredencialAutenticacion(
                usuario.getIdUsuario(), "HUELLA", "HUELLA-CARLOS", vencimiento);
        CredencialAutenticacion credencialFacial = new CredencialAutenticacion(
                usuario.getIdUsuario(), "FACIAL", "ROSTRO-CARLOS", vencimiento, 98);
        CredencialAutenticacion credencialNFC = new CredencialAutenticacion(
                usuario.getIdUsuario(), "NFC", "TOKEN-CARLOS", vencimiento);

        GestorRiesgo riesgo = new GestorRiesgo();
        GestorAutenticacion autenticacion = new GestorAutenticacion(riesgo);

        // Operacion normal: solo huella.
        List<VerificacionAutenticacion> factoresNormales = new ArrayList<>();
        factoresNormales.add(new VerificacionAutenticacion(lectorHuella, credencialHuella));
        Transaccion deposito = new Transaccion("TRX-001", "DEPOSITO", 5000,
                usuario, null, ahorros, autenticacion, factoresNormales);
        gestor.procesar(deposito);
        deposito.mostrarInformacion();

        // Alto valor intermedio: huella + token NFC.
        List<VerificacionAutenticacion> factoresAltos = new ArrayList<>();
        factoresAltos.add(new VerificacionAutenticacion(lectorHuella, credencialHuella));
        factoresAltos.add(new VerificacionAutenticacion(lectorNFC, credencialNFC));
        Transaccion transferencia = new Transaccion("TRX-002", "TRANSFERENCIA", 75000,
                usuario, ahorros, corriente, autenticacion, factoresAltos);
        gestor.procesar(transferencia);
        transferencia.mostrarInformacion();

        // Valor superior a 150.000: huella + NFC + reconocimiento facial.
        List<VerificacionAutenticacion> factoresMuyAltos = new ArrayList<>();
        factoresMuyAltos.add(new VerificacionAutenticacion(lectorHuella, credencialHuella));
        factoresMuyAltos.add(new VerificacionAutenticacion(lectorNFC, credencialNFC));
        factoresMuyAltos.add(new VerificacionAutenticacion(lectorFacial, credencialFacial));
        Transaccion retiro = new Transaccion("TRX-003", "RETIRO", 160000,
                usuario, corriente, null, autenticacion, factoresMuyAltos);
        gestor.procesar(retiro);
        retiro.mostrarInformacion();

        System.out.println("\nSALDOS FINALES");
        ahorros.mostrarInformacion();
        corriente.mostrarInformacion();
        inversion.mostrarInformacion();
        System.out.println("\nRESUMEN DE LA BILLETERA");
        billetera.listarCuentas();
        
        // Verificacion final de la demostracion

        boolean operacionesCorrectas =
                deposito.consultarEstado().equals("EXITOSA")
                && transferencia.consultarEstado().equals("EXITOSA")
                && retiro.consultarEstado().equals("EXITOSA");

        boolean saldosCorrectos =
                Math.abs(ahorros.consultarSaldo() - 230000) < 0.000001
                && Math.abs(corriente.consultarSaldo() - 14520) < 0.000001
                && inversion.consultarSaldo() == 0;

        if (operacionesCorrectas && saldosCorrectos) {
            System.out.println("INTEGRACION GENERAL CORRECTA");
        } else {
            System.out.println("ERROR EN LA INTEGRACION GENERAL");
            throw new AssertionError("Fallaron operaciones o saldos");
        }

    }
}
