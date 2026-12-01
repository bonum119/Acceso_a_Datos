import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Comparator;

public class GasolineraGestor {

    private List<Cliente> clientes;
    private List<Pago> pagos;
    private List<Producto> productos;
    private List<Incidencia> incidencias;
    private int contadorId;
    private int contadorPagoId;
    private int contadorProductoId;
    private int contadorIncidenciaId;
    private final GestorArchivos gestorArchivos;

    public GasolineraGestor() {
        this(cargarGestorPorDefecto());
    }

    public GasolineraGestor(GestorArchivos gestorArchivos) {
        this.gestorArchivos = gestorArchivos;
        this.clientes = gestorArchivos.leerClientes();
        this.pagos = gestorArchivos.leerPagos();
        this.productos = new ArrayList<>();
        this.incidencias = new ArrayList<>();
        this.contadorId = calcularSiguienteId();
        this.contadorPagoId = calcularSiguientePagoId();
        this.contadorProductoId = 1;
        this.contadorIncidenciaId = 1;
        cargarDatosDemo();
    }

    private void cargarDatosDemo() {
        // Datos de ejemplo en memoria para empezar a probar el modelo nuevo.
        productos.add(new Producto(contadorProductoId++, "REF-AGUA", "Agua 0.5L",
                new BigDecimal("1.20"), Producto.ACTIVO, new ModalidadEnvasado(), "0.5 L"));
        productos.add(new Producto(contadorProductoId++, "REF-CAFE", "Cafe grano",
                new BigDecimal("18.50"), Producto.ACTIVO,
                new ModalidadGranel(new BigDecimal("0.100"))));
        incidencias.add(new Incidencia(contadorIncidenciaId++, "INC-001", "Surtidor 2 lento",
                LocalDateTime.now(), "ABIERTA", null));
    }

    private static GestorArchivos cargarGestorPorDefecto() {
        String tipo = System.getProperty("gasolinera.persistencia", "json").trim().toLowerCase();
        return switch (tipo) {
            case "csv" -> new GestorArchivosCSV();
            case "mysql" -> new GestorMySQL();
            default -> new GestorArchivosJSON();
        };
    }

    private int calcularSiguienteId() {
        int maximo = 0;
        for (Cliente c : clientes) {
            if (c.getId() > maximo) {
                maximo = c.getId();
            }
        }
        return maximo + 1;
    }

    private int calcularSiguientePagoId() {
        int maximo = 0;
        for (Pago p : pagos) {
            if (p.getId() > maximo) {
                maximo = p.getId();
            }
        }
        return maximo + 1;
    }

    public boolean matriculaRegistrada(String matricula) {
        if (matricula == null) {
            return false;
        }

        for (Cliente c : clientes) {
            if (matricula.equalsIgnoreCase(c.getMatricula())) {
                return true;
            }
        }
        return false;
    }

    public void altaCliente(String nombre, String telefono, String matricula) {
        if (matriculaRegistrada(matricula)) {
            System.out.println("La matrícula ya está registrada.");

        } else{
            Cliente nuevoCliente = new Cliente(contadorId++, nombre, telefono, matricula);
            clientes.add(nuevoCliente);
            gestorArchivos.guardarClientes(clientes);
        }
    }

    public void mostrarClientes(){
        if (clientes == null || clientes.isEmpty()) {
            System.out.println("No hay clientes registrados en el sistema.\n");
            return;
        }

        for (Cliente c : clientes) {
            System.out.println(c);
        }
        System.out.println();
    }

    public void buscarCliente(String criterio) {
        String busqueda = criterio == null ? "" : criterio.trim();
        if (busqueda.isEmpty()) {
            System.out.println("Debe introducir un criterio de búsqueda.");
            return;
        }

        boolean encontrado = false;
        for (Cliente c : clientes) {
            if (coincide(c, busqueda)) {
                if (!encontrado) {
                    System.out.println("Clientes encontrados:");
                }
                System.out.println(c);
                encontrado = true;
            }
        }

        if (!encontrado) {
            System.out.println("No se ha encontrado ningún cliente con ese dato.");
        }
        System.out.println();
    }

    private boolean coincide(Cliente c, String busqueda) {
        return String.valueOf(c.getId()).equals(busqueda)
                || c.getNombre().toLowerCase().contains(busqueda.toLowerCase())
                || c.getTelefono().trim().equals(busqueda)
                || c.getMatricula().equalsIgnoreCase(busqueda);
    }

    public boolean buscarId(String id) {
        try {
            int idNum = Integer.parseInt(id);
            for (Cliente c : clientes) {
                if (c.getId() == idNum) {
                    System.out.println("Cliente encontrado: ");
                    System.out.println(c);
                    return true;
                }
            }
        } catch (NumberFormatException ex){
            return false;
        }
        return false;
    }

    public void altaPago(String idCliente, LocalDate fecha, double importe, double litros, String combustible) {
        Pago nuevoPago = new Pago(contadorPagoId++, idCliente, fecha, importe, litros, combustible);
        pagos.add(nuevoPago);
        gestorArchivos.guardarPagos(pagos);
    }

    public void mostrarPagos() {
        if (pagos.isEmpty()) {
            System.out.println("No hay pagos registrados en el sistema.\n");
            return;
        }

        List<Pago> ordenados = new ArrayList<>(pagos);
        ordenados.sort((a, b) -> b.getFecha().compareTo(a.getFecha()));

        for (Pago p : ordenados) {
            String nombreCliente = obtenerNombreCliente(p.getIdCliente());
            System.out.printf("ID: %d Cliente: %s Fecha: %s Importe: %.2f € Litros: %.2f Combustible: %s%n",
                    p.getId(), nombreCliente, p.getFecha(), p.getImporte(), p.getLitros(), p.getCombustible());
        }
        System.out.println();
    }

    private String obtenerNombreCliente(String idCliente) {
        int idNum = Integer.parseInt(idCliente);
        for (Cliente c : clientes) {
            if (c.getId() == idNum) {
                return c.getNombre();
            }
        }
        return "Desconocido";
    }

    // --- Nuevas funcionalidades (fase inicial) ---

    public void altaProducto(String referencia, String descripcion, double precio) {
        Producto p = new Producto(contadorProductoId++, referencia, descripcion, BigDecimal.valueOf(precio), true);
        productos.add(p);
        System.out.println("Producto registrado: " + p);
    }

    public void listarProductos() {
        if (productos.isEmpty()) {
            System.out.println("No hay productos registrados.\n");
            return;
        }
        for (Producto p : productos) {
            System.out.println(p);
        }
        System.out.println();
    }

    public void altaIncidencia(String descripcion) {
        String ref = String.format("INC-%03d", contadorIncidenciaId);
        Incidencia i = new Incidencia(contadorIncidenciaId++, ref, descripcion, LocalDateTime.now(), "ABIERTA", null);
        incidencias.add(i);
        System.out.println("Incidencia registrada: " + i);
    }

    public void listarIncidencias() {
        if (incidencias.isEmpty()) {
            System.out.println("No hay incidencias registradas.\n");
            return;
        }
        for (Incidencia i : incidencias) {
            System.out.println(i);
        }
        System.out.println();
    }

    public void crearVentaDemo() {
        // Demo simple en memoria: no persiste aún en MySQL/CSV/JSON.
        if (productos.isEmpty()) {
            System.out.println("No hay productos para crear una venta demo.");
            return;
        }
        Venta venta = new Venta(1, "TCK-DEMO-001", LocalDateTime.now(), null);
        Producto p = productos.get(0);
        venta.addLinea(new LineaVenta(1, p, 1, new BigDecimal("2"), p.getPrecioVenta()));
        System.out.println("Venta demo creada: " + venta);
        for (LineaVenta l : venta.getLineas()) {
            System.out.println("  - " + l);
        }
    }
}