import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Persistencia MySQL para las clases que ya existen (Cliente y Pago).
 * No requiere tener MySQL instalado para compilar; para usarlo hace falta
 * un servidor MySQL accesible y un db.properties con la conexión.
 */
public class GestorMySQL implements GestorArchivos {

    private static final Path RUTA_CONFIG = Path.of("db.properties");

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
                    + ". Crea db.properties con db.url, db.user y db.password.");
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
        String sql = "SELECT id, nombre, telefono, matricula FROM clientes ORDER BY id";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(new Cliente(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("telefono"),
                        rs.getString("matricula")));
            }
        } catch (SQLException e) {
            System.err.println("Error leyendo clientes desde MySQL: " + e.getMessage());
        }
        return clientes;
    }

    @Override
    public void guardarClientes(List<Cliente> clientes) {
        String sql = "INSERT INTO clientes (id, nombre, telefono, matricula) VALUES (?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE nombre=VALUES(nombre), telefono=VALUES(telefono), matricula=VALUES(matricula)";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (Cliente c : clientes) {
                ps.setInt(1, c.getId());
                ps.setString(2, c.getNombre());
                ps.setString(3, c.getTelefono());
                ps.setString(4, c.getMatricula());
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            System.err.println("Error guardando clientes en MySQL: " + e.getMessage());
        }
    }

    @Override
    public List<Pago> leerPagos() {
        List<Pago> pagos = new ArrayList<>();
        String sql = "SELECT id, id_cliente, fecha, importe, litros, combustible FROM pagos ORDER BY id";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("fecha");
                LocalDate fecha = ts != null ? ts.toLocalDateTime().toLocalDate() : LocalDate.now();
                pagos.add(new Pago(
                        rs.getInt("id"),
                        rs.getString("id_cliente"),
                        fecha,
                        rs.getDouble("importe"),
                        rs.getDouble("litros"),
                        rs.getString("combustible")));
            }
        } catch (SQLException e) {
            System.err.println("Error leyendo pagos desde MySQL: " + e.getMessage());
        }
        return pagos;
    }

    @Override
    public void guardarPagos(List<Pago> pagos) {
        String sql = "INSERT INTO pagos (id, id_cliente, fecha, importe, litros, combustible) VALUES (?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE id_cliente=VALUES(id_cliente), fecha=VALUES(fecha), importe=VALUES(importe), litros=VALUES(litros), combustible=VALUES(combustible)";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (Pago p : pagos) {
                ps.setInt(1, p.getId());
                ps.setString(2, p.getIdCliente());
                ps.setTimestamp(3, Timestamp.valueOf(p.getFecha().atStartOfDay()));
                ps.setDouble(4, p.getImporte());
                ps.setDouble(5, p.getLitros());
                ps.setString(6, p.getCombustible());
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            System.err.println("Error guardando pagos en MySQL: " + e.getMessage());
        }
    }
}