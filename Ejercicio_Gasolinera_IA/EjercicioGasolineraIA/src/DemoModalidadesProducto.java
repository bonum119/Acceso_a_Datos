import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Demostración del modelo ampliado sin JDBC: muestra que las reglas de dominio
 * se cumplen en Java y deja claro qué parte ejecuta MySQL (trigger de precios).
 */
public class DemoModalidadesProducto {

    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 5, 10, 10, 0);

    public static void main(String[] args) {
        titulo("1. PRODUCTOS Y MODALIDADES");
        Producto agua = new Producto(1, "REF-AGUA-05", "Agua 0.5 L", bd("1.20"),
                Producto.ACTIVO, new ModalidadEnvasado(), "0.5 L");
        Producto cafe = new Producto(2, "REF-CAFE-01", "Café grano", bd("18.50"),
                Producto.ACTIVO, new ModalidadGranel(bd("0.100")));
        System.out.println("  " + agua);
        System.out.println("  " + cafe);
        probarCantidad(agua, "3");
        probarCantidad(agua, "2.5");
        probarCantidad(cafe, "1.200");
        probarCantidad(cafe, "1.250");

        titulo("2. LÍNEAS: PRECIO COBRADO Y REDONDEO");
        LineaVenta lineaAgua = new LineaVenta(1, agua, 1, bd("3"), bd("1.20"));
        LineaVenta lineaCafe = new LineaVenta(2, cafe, 2, bd("1.200"), bd("18.50"));
        System.out.println("  " + lineaAgua);
        System.out.println("  " + lineaCafe);

        titulo("3. CAMBIO DE PRECIO E HISTORIAL (MySQL lo crea con trigger)");
        BigDecimal precioAnterior = agua.getPrecioVenta();
        agua.setPrecioVenta(bd("1.35"));
        HistorialPrecioProducto historial = new HistorialPrecioProducto(
                1, agua, precioAnterior, agua.getPrecioVenta(), AHORA.plusMinutes(1));
        System.out.println("  Historial: " + historial);
        System.out.println("  La línea antigua sigue cobrando " + lineaAgua.getPrecioUnitarioAplicado()
                + " e importe " + lineaAgua.getImporte() + " (no se recalcula).");
        esperado("historial con precio igual", () -> new HistorialPrecioProducto(
                2, agua, bd("1.35"), bd("1.35"), AHORA));

        titulo("4. ESTACIÓN, FICHA Y SURTIDORES");
        Gasolinera estacion = new Gasolinera(1, "G-001", "Gasolinera Norte",
                "Calle Mayor 1", "900000001", LocalDate.of(2020, 1, 15));
        ConfiguracionFacturacion configuracion = new ConfiguracionFacturacion(
                1, estacion, "CFG-001", "A", 1, "Gracias");
        estacion.setConfiguracion(configuracion);
        estacion.addSurtidor(new Surtidor(1, estacion, "EQ-001", 1, "Gasolina 95", EstadoSurtidor.ACTIVO));
        estacion.addSurtidor(new Surtidor(2, estacion, "EQ-002", 2, "Diésel", EstadoSurtidor.ACTIVO));
        System.out.println("  " + estacion);
        System.out.println("  " + configuracion + " -> ticket " + configuracion.reservarNumeroTicket());
        esperado("número de surtidor repetido", () -> estacion.addSurtidor(
                new Surtidor(3, estacion, "EQ-003", 1, "Gasolina 95", EstadoSurtidor.ACTIVO)));

        titulo("5. EMPLEADOS, FUNCIONES Y SUPERVISIÓN");
        LocalDate inicio = LocalDate.of(2026, 1, 1);
        Empleado jefe = new Empleado(1, estacion, "E-001", "12345678Z", "Luis", "luis@example.com", inicio);
        Empleado cajero = new Empleado(2, estacion, "E-002", "87654321X", "Ana", "ana@example.com", inicio);
        jefe.asignarFuncion(new AsignacionFuncion(1, jefe, TipoFuncion.JEFE_ESTACION,
                inicio, null, new DetalleJefeEstacion("NIVEL-2")));
        cajero.asignarFuncion(new AsignacionFuncion(2, cajero, TipoFuncion.CAJERO,
                inicio, null, new DetalleCajero(bd("100.00"))));
        cajero.asignarFuncion(new AsignacionFuncion(3, cajero, TipoFuncion.EXPENDEDOR,
                inicio, LocalDate.of(2026, 6, 30),
                new DetalleExpendedor("ACR-001", LocalDate.of(2026, 12, 31))));
        System.out.println("  Funciones vigentes de Ana: " + cajero.getFuncionesVigentes(LocalDate.of(2026, 5, 10)));
        System.out.println("  Acreditación vigente: "
                + cajero.<DetalleExpendedor>getDetalleFuncion(TipoFuncion.EXPENDEDOR)
                        .estaVigente(LocalDate.of(2026, 5, 10)));
        esperado("solape de la misma función", () -> cajero.asignarFuncion(
                new AsignacionFuncion(4, cajero, TipoFuncion.CAJERO,
                        LocalDate.of(2026, 3, 1), null, new DetalleCajero(bd("50.00")))));
        jefe.setSupervisor(cajero);
        System.out.println("  " + jefe + " supervisor=" + jefe.getSupervisor().getNumeroInterno());
        esperado("ciclo de supervisión", () -> cajero.setSupervisor(jefe));

        titulo("6. CLIENTE, TARJETA Y CAMPAÑA");
        Cliente cliente = new Cliente(1, "Marta", "600000001", "1234ABC",
                "CLI-001", "marta@example.com", "Calle Sol 3");
        Cliente otro = new Cliente(2, "Pedro", "600000002", "5678DEF",
                "CLI-002", null, null);
        Cliente sinContacto = new Cliente(3, "Sin contacto", null, null,
                "CLI-003", null, null);
        TarjetaFidelizacion tarjeta = new TarjetaFidelizacion(1, "TARJ-0001", inicio);
        tarjeta.asignar(cliente, inicio.plusDays(2));
        CampanaPromocional campana = new CampanaPromocional(1, "CAMP-01", "Café de verano",
                "Descuento en café", inicio, LocalDate.of(2026, 8, 31));
        campana.inscribir(cliente, inicio.plusDays(3));
        System.out.println("  " + cliente + " -> " + tarjeta);
        System.out.println("  " + campana + " -> " + campana.getInscripciones());
        System.out.println("  Contacto parcial (Pedro, solo teléfono): " + otro.tieneAlgunMedioContacto());
        System.out.println("  Sin ningún medio de contacto: " + sinContacto.tieneAlgunMedioContacto());
        esperado("inscripción duplicada", () -> campana.inscribir(cliente, inicio.plusDays(4)));

        titulo("7. PROVEEDOR Y ACUERDO");
        Proveedor proveedor = new Proveedor(1, "PROV-01", "B12345678", "Cafés del Norte", "pedidos@example.com");
        AcuerdoSuministro acuerdo = new AcuerdoSuministro(1, proveedor, cafe,
                "CAF-REF-01", bd("12.00"), 2);
        proveedor.addAcuerdo(acuerdo);
        System.out.println("  " + proveedor + " -> " + proveedor.getAcuerdos());
        esperado("acuerdo duplicado proveedor-producto", () -> proveedor.addAcuerdo(
                new AcuerdoSuministro(2, proveedor, cafe, "OTRA", bd("11.00"), 1)));

        titulo("8. VENTA, COBRO Y DEVOLUCIÓN");
        Venta venta = new Venta(2, "TCK-DEMO-002", AHORA, estacion, cajero, cliente);
        venta.addLinea(lineaAgua);
        venta.addLinea(lineaCafe);
        System.out.println("  " + venta + " total=" + venta.calcularTotal());
        venta.registrarPago(new CobroVenta(1, venta, cliente, AHORA.plusMinutes(1),
                bd("10.00"), MedioPago.EFECTIVO));
        venta.registrarPago(new CobroVenta(2, venta, cliente, AHORA.plusMinutes(2),
                bd("15.80"), MedioPago.TARJETA));
        venta.confirmarPago();
        System.out.println("  Pagos=" + venta.getPagos() + " estado=" + venta.getEstadoPago());

        Venta incompleta = new Venta(3, "TCK-ERR", AHORA, estacion, cajero, cliente);
        incompleta.addLinea(new LineaVenta(3, agua, 1, bd("1"), bd("1.20")));
        incompleta.registrarPago(new CobroVenta(3, incompleta, cliente, AHORA,
                bd("1.00"), MedioPago.EFECTIVO));
        esperado("pago inferior al total", incompleta::confirmarPago);

        Devolucion devolucion = new Devolucion(1, lineaAgua, cajero, bd("1"),
                "Botella defectuosa", AHORA.plusMinutes(5), false);
        venta.addDevolucion(devolucion);
        System.out.println("  " + devolucion + " (precio de la línea original)");
        esperado("devolver más de lo comprado", () -> new Devolucion(2, lineaAgua, cajero,
                bd("9"), "Error", AHORA.plusMinutes(6), true));

        titulo("9. INCIDENCIA Y PAGO LEGACY");
        Incidencia incidencia = new Incidencia(1, "INC-DEMO-01", "Surtidor 2 lento",
                estacion, AHORA, EstadoIncidencia.ABIERTA, null, null);
        incidencia.asignarResponsable(cajero);
        incidencia.cerrar(AHORA.plusMinutes(30));
        System.out.println("  " + incidencia);
        Pago repostaje = new Pago(1, "1", LocalDate.of(2026, 5, 10), 50.0, 26.0, "Diésel");
        System.out.println("  Pago legacy: " + repostaje + " -> tipo=" + repostaje.getTipoPago());
        System.out.println("  Los cobros de tienda son CobroVenta, no se mezclan con Pago legacy.");

        titulo("FIN DE LA DEMO");
        System.out.println("Dominio Java sin java.sql.*: MySQL solo añade el historial de precios"
                + " mediante trigger; Java no lo inserta.");
    }

    private static BigDecimal bd(String valor) {
        return new BigDecimal(valor);
    }

    private static void titulo(String texto) {
        System.out.println("\n=== " + texto + " ===");
    }

    private static void probarCantidad(Producto producto, String cantidad) {
        try {
            BigDecimal validada = producto.validarCantidad(bd(cantidad));
            System.out.println("  " + producto.getReferencia() + " cantidad " + cantidad
                    + " -> válida (" + validada + "), importe "
                    + producto.calcularImporte(validada, producto.getPrecioVenta()) + " €");
        } catch (IllegalArgumentException ex) {
            System.out.println("  " + producto.getReferencia() + " cantidad " + cantidad
                    + " -> RECHAZADA: " + ex.getMessage());
        }
    }

    private static void esperado(String descripcion, Runnable accion) {
        try {
            accion.run();
            System.out.println("  " + descripcion + " -> NO SE HA RECHAZADO (revisar)");
        } catch (RuntimeException ex) {
            System.out.println("  " + descripcion + " -> rechazado: " + ex.getMessage());
        }
    }

}
