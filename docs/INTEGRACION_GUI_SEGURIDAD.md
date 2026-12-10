# Integracion del modulo GUI de seguridad

## Primera entrega: login de demostracion

El sistema conserva `PBKDF2WithHmacSHA256`, sal aleatoria por usuario y comparacion de hashes. `GestorLogin` ahora rechaza contrasenas de menos de ocho caracteres.

Credenciales locales de demostracion:

| Usuario | Correo | Contrasena |
|---|---|---|
| Carlos Rodriguez | `carlos@origin.com` | `Origin#2026` |
| Laura | `laura@origin.com` | `Laura#2026` |

Estas credenciales son unicamente para la demostracion academica. No reutilizarlas en servicios reales.

## Ventanas de factores

Las clases publicas disponibles son:

- `DialogoHuella.mostrar(Component padre)`
- `DialogoNFC.mostrar(Component padre)`
- `DialogoReconocimientoFacial.mostrar(Component padre)`

Cada metodo devuelve `true` si el usuario pulsa **Simular verificacion** y `false` si cancela. Los dialogos informan que no se consulta ningun sensor, camara ni dispositivo NFC real.

Para pedir una lista de factores de forma secuencial, usar:

```java
List<String> factoresRequeridos =
        sistema.obtenerFactoresRequeridos(tipo, monto);

List<String> factoresPresentados =
        DialogoAutenticacion.solicitarFactores(this, factoresRequeridos);
```

## Contrato para la ventana de Operaciones

La ventana de Operaciones no debe crear `Transaccion` directamente ni modificar saldos por su cuenta. Debe solicitar los factores a `SistemaOrigin` y entregar los factores simulados al sistema:

```java
List<String> factoresRequeridos =
        sistema.obtenerFactoresRequeridos(tipo, monto);

List<String> factoresPresentados =
        DialogoAutenticacion.solicitarFactores(this, factoresRequeridos);

Transaccion transaccion = sistema.realizarOperacion(
        tipo,
        monto,
        cuentaOrigen,
        cuentaDestino,
        factoresPresentados
);

JOptionPane.showMessageDialog(
        this,
        "Estado: " + transaccion.consultarEstado()
        + "\\nResultado: " + transaccion.getResultadoAutenticacion()
);
```

Parametros:

- `tipo`: `"DEPOSITO"`, `"RETIRO"` o `"TRANSFERENCIA"`.
- `monto`: valor positivo de la operacion.
- `cuentaOrigen`: cuenta de origen; puede ser `null` para deposito.
- `cuentaDestino`: cuenta destino; puede ser `null` para retiro.
- `factoresPresentados`: lista devuelta por `DialogoAutenticacion`.

Si el usuario cancela un dialogo, la lista queda incompleta. `SistemaOrigin.realizarOperacion()` crea y procesa la transaccion, y la autenticacion la rechaza cuando falte un factor obligatorio. No se debe omitir esta llamada ni ejecutar operaciones financieras directamente.

## Politica de riesgo actual

| Tipo valido y monto | Factores |
|---|---|
| Deposito, retiro o transferencia hasta $50.000 | HUELLA |
| Mas de $50.000 y hasta $150.000 | HUELLA + NFC |
| Mas de $150.000 | HUELLA + NFC + FACIAL |

`SistemaOrigin.obtenerFactoresRequeridos(tipo, monto)` ya expone esta politica y exige que exista una sesion activa.

## Contrato para el integrador: cerrar sesion

`PantallaSeguridad` conserva el constructor de cuatro `Runnable` para compatibilidad y agrega una sobrecarga que recibe un quinto `Runnable cerrarSesion`.

El integrador debe conectar el cierre real al crear la pantalla. En `VentanaPrincipal.mostrarSeguridad()`, la llamada debe pasar una accion que cierre la sesion y navegue al login:

```java
setContentPane(new PantallaSeguridad(
        this::mostrarInicio,
        this::mostrarOperaciones,
        this::mostrarHistorial,
        this::mostrarPerfil,
        () -> {
            sistema.cerrarSesion();
            setContentPane(new PantallaLogin(sistema, this::mostrarInicio));
            pack();
            setLocationRelativeTo(null);
            revalidate();
            repaint();
        }
));
```

Este cambio de integracion debe realizarlo el responsable de `VentanaPrincipal`; el modulo GUI no modifica ese archivo. Mientras no se conecte el quinto parametro, la pantalla informa que el cierre debe conectarse desde el integrador.

## Pruebas ejecutadas

Compilacion de todos los archivos Java con JDK 21 y ejecucion de:

- `PruebasLogin`: 14/14.
- `PruebasSistemaOrigin`: 22/22.
- `PruebasAutenticacion`: 9/9.
- `PruebasSeguridadIntegrada`: 27/27.

Los dialogos Swing deben probarse manualmente desde la interfaz grafica.
