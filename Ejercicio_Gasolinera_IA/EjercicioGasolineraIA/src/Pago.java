import java.time.LocalDate;

public class Pago {

    /** Valor que se persiste en pago.tipo_pago al migrar estos registros a MySQL. */
    public static final String TIPO_REPOSTAJE_LEGACY = "REPOSTAJE_LEGACY";

    private int id;
    private String idCliente;
    private LocalDate fecha;
    private double importe;
    private double litros;
    private String combustible;

    public Pago(int id, String idCliente, LocalDate fecha, double importe, double litros, String combustible) {
        this.id = id;
        this.idCliente = idCliente;
        this.fecha = fecha;
        this.importe = importe;
        this.litros = litros;
        this.combustible = combustible;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(String idCliente) {
        this.idCliente = idCliente;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public double getImporte() {
        return importe;
    }

    public void setImporte(double importe) {
        this.importe = importe;
    }

    public double getLitros() {
        return litros;
    }

    public void setLitros(double litros) {
        this.litros = litros;
    }

    public String getCombustible() {
        return combustible;
    }

    public void setCombustible(String combustible) {
        this.combustible = combustible;
    }

    /** Constante derivada: no cambia el formato CSV/JSON ni los campos de la clase. */
    public String getTipoPago() {
        return TIPO_REPOSTAJE_LEGACY;
    }

    @Override
    public String toString(){
        return  "ID: " + id + " ID Cliente: " + idCliente + " Fecha: " + fecha + " Importe: " + importe + " Litros: " + litros + " Combustible: " + combustible;
    }
}