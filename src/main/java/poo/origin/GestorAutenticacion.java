package poo.origin;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Coordina las validaciones sin trasladar su logica a Transaccion. */
public class GestorAutenticacion {
    private final GestorRiesgo gestorRiesgo;
    public GestorAutenticacion(GestorRiesgo gestorRiesgo) {
        if (gestorRiesgo == null) throw new IllegalArgumentException("Gestor de riesgo requerido.");
        this.gestorRiesgo = gestorRiesgo;
    }

    public ResultadoAutenticacion autenticar(Usuario usuario, String tipoOperacion,
            double monto, List<VerificacionAutenticacion> verificaciones) {
        if (usuario == null) return new ResultadoAutenticacion(false, false, "Usuario no valido.");
        List<String> requeridos = gestorRiesgo.obtenerFactoresRequeridos(tipoOperacion, monto);
        if (requeridos.isEmpty())
            return new ResultadoAutenticacion(false, false, "Operacion o monto invalido.");
        if (verificaciones == null)
            return new ResultadoAutenticacion(false, false, "No se presentaron factores de autenticacion.");

        Set<String> aprobados = new HashSet<>();
        for (String factor : requeridos) {
            VerificacionAutenticacion encontrada = null;
            for (VerificacionAutenticacion v : verificaciones) {
                if (v != null && factor.equalsIgnoreCase(v.getTipoFactor())) {
                    encontrada = v;
                    break;
                }
            }
            if (encontrada == null)
                return new ResultadoAutenticacion(false, false, "Falta el factor obligatorio: " + factor + ".");
            LectorAutenticacion lector = encontrada.getLector();
            CredencialAutenticacion credencial = encontrada.getCredencial();
            if (lector == null || credencial == null)
                return new ResultadoAutenticacion(false, false, "Lector o credencial ausente para " + factor + ".");
            if (!lector.verificarEstado())
                return new ResultadoAutenticacion(false, false, "El lector " + factor + " esta inactivo.");
            if (!credencial.estaVigente())
                return new ResultadoAutenticacion(false, false, "La credencial " + factor + " esta vencida.");
            if (!credencial.perteneceA(usuario.getIdUsuario()))
                return new ResultadoAutenticacion(false, false, "La credencial " + factor + " pertenece a otro usuario.");
            if (!lector.validarIdentidad(credencial, usuario.getIdUsuario()))
                return new ResultadoAutenticacion(false, false, "La validacion del factor " + factor + " fallo.");
            aprobados.add(factor);
        }
        // Se considera fuerte cuando se completan al menos dos factores obligatorios.
        boolean fuerte = aprobados.size() >= 2;
        return new ResultadoAutenticacion(true, fuerte, "Todos los factores obligatorios fueron validados.");
    }
}
