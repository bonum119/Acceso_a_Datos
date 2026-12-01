/**
 * Cliente. Los cuatro primeros campos son los del ejercicio legacy (CSV/JSON);
 * el resto son opcionales y solo se usan en el modelo ampliado.
 */
public class Cliente {

    private int id;
    private String nombre;
    private String telefono;
    private String matricula;

    private String codigoCliente;
    private String email;
    private String direccion;
    private TarjetaFidelizacion tarjeta;

    /** Constructor legacy: no altera la lectura/escritura CSV ni JSON. */
    public Cliente(int id, String nombre, String telefono, String matricula) {
        this(id, nombre, telefono, matricula, null, null, null);
    }

    public Cliente(int id, String nombre, String telefono, String matricula,
                   String codigoCliente, String email, String direccion) {
        this.id = id;
        this.nombre = nombre;
        this.telefono = telefono;
        this.matricula = matricula;
        this.codigoCliente = codigoCliente;
        this.email = email;
        this.direccion = direccion;
    }

    public boolean tieneAlgunMedioContacto() {
        return esTexto(email) || esTexto(telefono) || esTexto(direccion);
    }

    private static boolean esTexto(String valor) {
        return valor != null && !valor.isBlank();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }

    public String getCodigoCliente() { return codigoCliente; }
    public void setCodigoCliente(String codigoCliente) { this.codigoCliente = codigoCliente; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public TarjetaFidelizacion getTarjeta() { return tarjeta; }
    public void setTarjeta(TarjetaFidelizacion tarjeta) { this.tarjeta = tarjeta; }

    @Override
    public String toString(){
        return  "ID: " + id + " Nombre: " + nombre + " teléfono: " + telefono + " matricula: " + matricula;
    }
}
