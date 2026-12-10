package poo.origin;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Pruebas de los requisitos S1-S6 de autenticacion. */
public class PruebasAutenticacion {
    private static int correctas = 0;
    private static int total = 0;

    private static void comprobar(String nombre, boolean condicion) {
        total++;
        if (condicion) {
            correctas++;
            System.out.println("[OK] " + nombre);
        } else {
            System.out.println("[FALLO] " + nombre);
        }
    }

    private static List<VerificacionAutenticacion> factores(
            LectorHuella lh, CredencialAutenticacion ch,
            LectorTokenNFC ln, CredencialAutenticacion cn,
            LectorReconocimientoFacial lf, CredencialAutenticacion cf) {
        List<VerificacionAutenticacion> lista = new ArrayList<>();
        if (lh != null || ch != null) lista.add(new VerificacionAutenticacion(lh, ch));
        if (ln != null || cn != null) lista.add(new VerificacionAutenticacion(ln, cn));
        if (lf != null || cf != null) lista.add(new VerificacionAutenticacion(lf, cf));
        return lista;
    }

    public static void main(String[] args) {
        Usuario ana = new Usuario("USR-ANA", "Ana", "ana@origin.com", new Billetera("B-ANA"));
        Usuario otro = new Usuario("USR-OTRO", "Otro", "otro@origin.com", new Billetera("B-OTRO"));
        LocalDate vigente = LocalDate.now().plusDays(10);
        LectorHuella huella = new LectorHuella("LH-01");
        LectorTokenNFC nfc = new LectorTokenNFC("NFC-01");
        LectorReconocimientoFacial facial = new LectorReconocimientoFacial("LF-01", 90);
        CredencialAutenticacion ch = new CredencialAutenticacion("USR-ANA", "HUELLA", "H-ANA", vigente);
        CredencialAutenticacion cn = new CredencialAutenticacion("USR-ANA", "NFC", "N-ANA", vigente);
        CredencialAutenticacion cf = new CredencialAutenticacion("USR-ANA", "FACIAL", "F-ANA", vigente, 98);
        GestorAutenticacion gestor = new GestorAutenticacion(new GestorRiesgo());

        ResultadoAutenticacion normal = gestor.autenticar(ana, "RETIRO", 50000,
                factores(huella, ch, null, null, null, null));
        comprobar("S3: hasta 50.000 exige huella", normal.isAutorizada());

        ResultadoAutenticacion intermedia = gestor.autenticar(ana, "TRANSFERENCIA", 50001,
                factores(huella, ch, nfc, cn, null, null));
        comprobar("S3-S4: mas de 50.000 exige huella y NFC", intermedia.isAutorizada()
                && intermedia.isAutenticacionFuerte());

        ResultadoAutenticacion muyAlta = gestor.autenticar(ana, "TRANSFERENCIA", 150001,
                factores(huella, ch, nfc, cn, facial, cf));
        comprobar("S3-S4: mas de 150.000 exige tres factores", muyAlta.isAutorizada()
                && muyAlta.isAutenticacionFuerte());

        ResultadoAutenticacion sinToken = gestor.autenticar(ana, "TRANSFERENCIA", 80000,
                factores(huella, ch, null, null, null, null));
        comprobar("S4-S6: rechaza factor NFC faltante", !sinToken.isAutorizada());

        CredencialAutenticacion huellaAjena = new CredencialAutenticacion(
                "USR-OTRO", "HUELLA", "H-OTRO", vigente);
        ResultadoAutenticacion usuarioAjeno = gestor.autenticar(ana, "RETIRO", 1000,
                factores(huella, huellaAjena, null, null, null, null));
        comprobar("S1: rechaza credencial de otro usuario", !usuarioAjeno.isAutorizada());

        CredencialAutenticacion vencida = new CredencialAutenticacion(
                "USR-ANA", "HUELLA", "H-VENCIDA", LocalDate.now().minusDays(1));
        ResultadoAutenticacion credVencida = gestor.autenticar(ana, "RETIRO", 1000,
                factores(huella, vencida, null, null, null, null));
        comprobar("S2: rechaza credencial vencida", !credVencida.isAutorizada());

        huella.cambiarEstado("INACTIVO");
        ResultadoAutenticacion lectorInactivo = gestor.autenticar(ana, "RETIRO", 1000,
                factores(huella, ch, null, null, null, null));
        comprobar("S2: rechaza lector inactivo", !lectorInactivo.isAutorizada());
        huella.cambiarEstado("ACTIVO");

        CredencialAutenticacion tipoIncorrecto = new CredencialAutenticacion(
                "USR-ANA", "NFC", "TIPO-MAL", vigente);
        ResultadoAutenticacion tipoMal = gestor.autenticar(ana, "RETIRO", 1000,
                factores(huella, tipoIncorrecto, null, null, null, null));
        comprobar("S2: rechaza tipo de credencial incorrecto", !tipoMal.isAutorizada());

                // S5: Integracion de Transaccion con autenticacion multifactor.

        CuentaAhorros origen =
                new CuentaAhorros("CTA-ANA", "Ana", 200000);

        CuentaAhorros destino =
                new CuentaAhorros("CTA-OTRO", "Otro", 200000);

        ana.consultarBilletera().agregarCuenta(origen);
        otro.consultarBilletera().agregarCuenta(destino);

        // Saldo suficiente para realizar la transferencia.

        origen.depositar(100000);

        // Presentar solamente huella para una operacion
        // que requiere huella y token NFC.

        Transaccion trx = new Transaccion(
                "TEST-01", "TRANSFERENCIA", 80000,
                ana, origen, destino, gestor,
                factores(huella, ch, null, null, null, null));

        comprobar("S5: Transaccion recibe resultado y rechaza",
                !trx.ejecutar()
                && trx.getResultadoAutenticacion() != null
                && !trx.getResultadoAutenticacion().isAutorizada()
                && origen.consultarSaldo() == 100000
                && destino.consultarSaldo() == 0);

        System.out.println("RESULTADO S1-S6: " + correctas + "/" + total);
        if (correctas != total) throw new AssertionError("Fallaron pruebas de autenticacion.");
    }
}
