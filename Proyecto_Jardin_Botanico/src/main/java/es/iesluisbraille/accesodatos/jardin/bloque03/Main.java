/*
 * Recibo la conexión por argumentos para no dejar en el código el host, la base
 * de datos, el usuario ni la contraseña. Así puedo cambiar de equipo sin
 * recompilar y no subo credenciales al repositorio.
 *
 * Gestor: MySQL/MariaDB (driver com.mysql.cj.jdbc.Driver).
 * Orden: host puerto base_de_datos usuario contraseña.
 * Ejemplo: localhost 3306 ra2_botanico botanico 1234
 */
package es.iesluisbraille.accesodatos.jardin.bloque03;

import es.iesluisbraille.accesodatos.Arbol;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Main {

    private static final int ID_ARBOL_BUSCADO = 4;

    public static void main(String[] args) {
        if (args.length != 5) {
            System.out.println("Uso:");
            System.out.println("  java -cp \"out;lib/mysql-connector-j-8.4.0.jar\" "
                    + "es.iesluisbraille.accesodatos.jardin.bloque03.Main "
                    + "host puerto base_de_datos usuario contraseña");
            System.out.println("Ejemplo:");
            System.out.println("  java -cp \"out;lib/mysql-connector-j-8.4.0.jar\" "
                    + "es.iesluisbraille.accesodatos.jardin.bloque03.Main "
                    + "localhost 3306 ra2_botanico botanico 1234");
            return;
        }

        String url = "jdbc:mysql://" + args[0] + ":" + args[1] + "/" + args[2]
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
                + "&useUnicode=true&characterEncoding=UTF-8";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("No se ha encontrado el driver JDBC de MySQL en el classpath.");
            return;
        }

        try (Connection conexion = DriverManager.getConnection(url, args[3], args[4])) {
            System.out.println("Conectado a " + url);

            consulta1(conexion);
            consulta2(conexion);
            consulta3(conexion);
            consulta4(conexion);

            System.out.println("\n5. Árbol con id = " + ID_ARBOL_BUSCADO);
            Arbol arbol = buscarArbol(conexion);
            if (arbol != null) {
                System.out.println(arbol);
            } else {
                System.out.println("No se ha encontrado el árbol con id = " + ID_ARBOL_BUSCADO);
            }
        } catch (SQLException e) {
            System.out.println("Error SQL: " + e.getMessage());
        }
    }

    private static void consulta1(Connection conexion) throws SQLException {
        System.out.println("\n1. Árboles con 20 años o más");
        String sql = "SELECT id, nombre, especie, edad FROM arbol "
                + "WHERE edad >= 20 ORDER BY edad DESC, id LIMIT 10";

        try (Statement st = conexion.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.printf("%-5s %-25s %-20s %5s%n", "ID", "NOMBRE", "ESPECIE", "EDAD");
            boolean hay = false;
            while (rs.next()) {
                hay = true;
                System.out.printf("%-5d %-25s %-20s %5d%n",
                        rs.getInt("id"), rs.getString("nombre"),
                        rs.getString("especie"), rs.getInt("edad"));
            }
            if (!hay) {
                System.out.println("No hay árboles con 20 años o más.");
            }
        }
    }

    private static void consulta2(Connection conexion) throws SQLException {
        System.out.println("\n2. Parcela de cada árbol");
        String sql = "SELECT a.id AS id_arbol, a.nombre AS nombre_arbol, "
                + "p.nombre AS nombre_parcela "
                + "FROM arbol a JOIN parcela p ON a.parcela_id = p.id "
                + "ORDER BY a.id LIMIT 10";

        try (Statement st = conexion.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.printf("%-8s %-25s %-25s%n",
                    "ID_ARBOL", "NOMBRE_ARBOL", "NOMBRE_PARCELA");
            boolean hay = false;
            while (rs.next()) {
                hay = true;
                System.out.printf("%-8d %-25s %-25s%n",
                        rs.getInt("id_arbol"), rs.getString("nombre_arbol"),
                        rs.getString("nombre_parcela"));
            }
            if (!hay) {
                System.out.println("No hay árboles con parcela.");
            }
        }
    }

    private static void consulta3(Connection conexion) throws SQLException {
        System.out.println("\n3. Especies con 100 árboles o más");
        String sql = "SELECT especie, COUNT(*) AS total FROM arbol "
                + "GROUP BY especie HAVING COUNT(*) >= 100 "
                + "ORDER BY total DESC, especie";

        try (Statement st = conexion.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.printf("%-30s %8s%n", "ESPECIE", "TOTAL");
            boolean hay = false;
            while (rs.next()) {
                hay = true;
                System.out.printf("%-30s %8d%n",
                        rs.getString("especie"), rs.getInt("total"));
            }
            if (!hay) {
                System.out.println("No hay especies con 100 árboles o más.");
            }
        }
    }

    private static void consulta4(Connection conexion) throws SQLException {
        System.out.println("\n4. Árboles por encima de la altura media");
        String sql = "SELECT id, nombre, altura FROM arbol "
                + "WHERE altura > (SELECT AVG(altura) FROM arbol) "
                + "ORDER BY altura DESC, id LIMIT 10";

        try (Statement st = conexion.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.printf("%-5s %-25s %8s%n", "ID", "NOMBRE", "ALTURA");
            boolean hay = false;
            while (rs.next()) {
                hay = true;
                System.out.printf("%-5d %-25s %8.2f%n",
                        rs.getInt("id"), rs.getString("nombre"), rs.getDouble("altura"));
            }
            if (!hay) {
                System.out.println("No hay árboles por encima de la altura media.");
            }
        }
    }

    static Arbol buscarArbol(Connection conexion) throws SQLException {
        String sql = "SELECT id, nombre, especie, edad, altura FROM arbol WHERE id = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, ID_ARBOL_BUSCADO);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Arbol(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getString("especie"),
                            rs.getInt("edad"),
                            rs.getDouble("altura"));
                }
                return null;
            }
        }
    }
}
