import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Implementación MySQL del gestor de persistencia.
 *
 * Nota: funciona aunque no tengas MySQL instalado en este momento: el código
 * compila y la app puede seguir usando CSV/JSON. Para usar MySQL necesitas
 * tener un servidor MySQL accesible y un fichero db.properties.
 */
public class GestorMySQL implements GestorArchivos {

    private static final Path RUTA_CONFIG = Path.of("db.properties");

    public GestorMySQL() {
        // No abre conexión aquí para no romper la app si MySQL no está disponible.
    }

    private Connection obtenerConexion() throws SQLException {
        Properties props = cargarConfiguracion();
        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password");

        if (url == null || url.isBlank()) {
            throw new SQLException("Falta db.url en " + RUTA_CONFIG.toAbsolutePath());
        }
        return DriverManager.getConnection(url, user, password);
    }

    private Properties cargarConfiguracion() throws SQLException {
        Properties props = new Properties();
        if (Files.notExists(RUTA_CONFIG)) {
            throw new SQLException("No existe " + RUTA_CONFIG.toAbsolutePath()
                    + ". Crea el fichero con db.url, db.user y db.password.");
        }

        try (var in = Files.newInputStream(RUTA_CONFIG)) {
            props.load(in);
            return props;
        } catch (Exception e) {
            throw new SQLException("No se pudo leer " + RUTA_CONFIG.toAbsolutePath(), e);
        }
    }

    @Override
    public List<Cliente> leerClientes() {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT id, nombre, telefono, matricula, codigo_cliente FROM cliente ORDER BY id";

        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String nombre = rs.getString("nombre");
                String telefono = rs.getString("telefono");
                String matricula = rs.getString("matricula");
                clientes.add(new Cliente(id, nombre, telefono, matricula));
            }
        } catch (SQLException e) {
            System.err.println("Error leyendo clientes desde MySQL: " + e.getMessage());
        }
        return clientes;
    }

    @Override
    public void guardarClientes(List<Cliente> clientes) {
        String upsert = "INSERT INTO cliente (id, codigo_cliente, nombre, telefono, matricula) "
                + "VALUES (?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "codigo_cliente = VALUES(codigo_cliente), "
                + "nombre = VALUES(nombre), "
                + "telefono = VALUES(telefono), "
                + "matricula = VALUES(matricula)";

        try (Connection con = obtenerConexion()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(upsert)) {
                for (Cliente c : clientes) {
                    ps.setInt(1, c.getId());
                    ps.setString(2, generarCodigoCliente(c.getId()));
                    ps.setString(3, c.getNombre());
                    ps.setString(4, c.getTelefono());
                    ps.setString(5, c.getMatricula());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            ajustarAutoIncrement(con, "cliente", clientes.stream().mapToInt(Cliente::getId).max().orElse(0));
            con.commit();
        } catch (SQLException e) {
            System.err.println("Error guardando clientes en MySQL: " + e.getMessage());
        }
    }

    @Override
    public List<Pago> leerPagos() {
        List<Pago> pagos = new ArrayList<>();
        String sql = "SELECT id, cliente_id, fecha_hora, importe, litros, combustible "
                + "FROM pago WHERE tipo_pago = 'REPOSTAJE_LEGACY' ORDER BY id";

        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String idCliente = String.valueOf(rs.getInt("cliente_id"));
                Timestamp ts = rs.getTimestamp("fecha_hora");
                LocalDate fecha = ts != null ? ts.toLocalDateTime().toLocalDate() : LocalDate.now();
                double importe = rs.getBigDecimal("importe") != null ? rs.getBigDecimal("importe").doubleValue() : 0.0;
                double litros = rs.getBigDecimal("litros") != null ? rs.getBigDecimal("litros").doubleValue() : 0.0;
                String combustible = rs.getString("combustible");
                pagos.add(new Pago(id, idCliente, fecha, importe, litros, combustible));
            }
        } catch (SQLException e) {
            System.err.println("Error leyendo pagos desde MySQL: " + e.getMessage());
        }
        return pagos;
    }

    @Override
    public void guardarPagos(List<Pago> pagos) {
        String upsert = "INSERT INTO pago (id, tipo_pago, venta_id, cliente_id, fecha_hora, importe, medio_pago, litros, combustible) "
                + "VALUES (?, 'REPOSTAJE_LEGACY', NULL, ?, ?, ?, NULL, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "cliente_id = VALUES(cliente_id), "
                + "fecha_hora = VALUES(fecha_hora), "
                + "importe = VALUES(importe), "
                + "litros = VALUES(litros), "
                + "combustible = VALUES(combustible)";

        try (Connection con = obtenerConexion()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(upsert)) {
                for (Pago p : pagos) {
                    ps.setInt(1, p.getId());
                    ps.setInt(2, parseEntero(p.getIdCliente()));
                    ps.setTimestamp(3, Timestamp.valueOf(p.getFecha().atStartOfDay()));
                    ps.setBigDecimal(4, java.math.BigDecimal.valueOf(p.getImporte()));
                    ps.setBigDecimal(5, java.math.BigDecimal.valueOf(p.getLitros()));
                    ps.setString(6, p.getCombustible());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            ajustarAutoIncrement(con, "pago", pagos.stream().mapToInt(Pago::getId).max().orElse(0));
            con.commit();
        } catch (SQLException e) {
            System.err.println("Error guardando pagos en MySQL: " + e.getMessage());
        }
    }

    private void ajustarAutoIncrement(Connection con, String tabla, int maxId) {
        if (maxId < 0) return;
        String sql = "ALTER TABLE " + tabla + " AUTO_INCREMENT = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, maxId + 1);
            ps.execute();
        } catch (SQLException e) {
            // No es crítico para guardar datos; solo afecta a IDs futuros generados por BD.
            System.err.println("Aviso: no se pudo ajustar AUTO_INCREMENT de " + tabla + ": " + e.getMessage());
        }
    }

    private int parseEntero(String valor) {
        try {
            return Integer.parseInt(valor);
        } catch (Exception e) {
            return 0;
        }
    }

    private String generarCodigoCliente(int id) {
        return String.format("CLI-%04d", id);
    }
}