import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Estación de servicio y su configuración de facturación asociada. */
public class Gasolinera {

    private int id;
    private String codigoInterno;
    private String nombreComercial;
    private String direccion;
    private String telefono;
    private LocalDate fechaApertura;
    private ConfiguracionFacturacion configuracion;
    private final List<Surtidor> surtidores = new ArrayList<>();

    /** Constructor legacy usado antes de añadir la fecha de apertura. */
    public Gasolinera(int id, String codigoInterno, String nombreComercial, String direccion, String telefono) {
        this(id, codigoInterno, nombreComercial, direccion, telefono, null);
    }

    public Gasolinera(int id, String codigoInterno, String nombreComercial, String direccion,
                      String telefono, LocalDate fechaApertura) {
        this.id = id;
        this.codigoInterno = codigoInterno;
        this.nombreComercial = nombreComercial;
        this.direccion = direccion;
        this.telefono = telefono;
        this.fechaApertura = fechaApertura;
    }

    public void setConfiguracion(ConfiguracionFacturacion configuracion) {
        if (configuracion != null && configuracion.getGasolinera() != this) {
            throw new IllegalArgumentException("La ficha debe pertenecer a esta estación.");
        }
        this.configuracion = configuracion;
    }

    public void addSurtidor(Surtidor surtidor) {
        if (surtidor.getGasolinera() != this) {
            throw new IllegalArgumentException("El surtidor debe pertenecer a esta estación.");
        }
        for (Surtidor existente : surtidores) {
            if (existente.getNumeroVisible() == surtidor.getNumeroVisible()) {
                throw new IllegalArgumentException("Número visible repetido en la estación.");
            }
        }
        surtidores.add(surtidor);
    }

    public int getId() { return id; }
    public String getCodigoInterno() { return codigoInterno; }
    public String getNombreComercial() { return nombreComercial; }
    public String getDireccion() { return direccion; }
    public String getTelefono() { return telefono; }
    public LocalDate getFechaApertura() { return fechaApertura; }
    public ConfiguracionFacturacion getConfiguracion() { return configuracion; }
    public List<Surtidor> getSurtidores() { return surtidores; }

    @Override
    public String toString() {
        return "Gasolinera{id=" + id + ", codigo='" + codigoInterno + "', nombre='"
                + nombreComercial + "', surtidores=" + surtidores.size() + "}";
    }
}
