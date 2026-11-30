public class Gasolinera {

    private int id;
    private String codigoInterno;
    private String nombreComercial;
    private String direccion;
    private String telefono;

    public Gasolinera(int id, String codigoInterno, String nombreComercial, String direccion, String telefono) {
        this.id = id;
        this.codigoInterno = codigoInterno;
        this.nombreComercial = nombreComercial;
        this.direccion = direccion;
        this.telefono = telefono;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCodigoInterno() { return codigoInterno; }
    public void setCodigoInterno(String codigoInterno) { this.codigoInterno = codigoInterno; }
    public String getNombreComercial() { return nombreComercial; }
    public void setNombreComercial(String nombreComercial) { this.nombreComercial = nombreComercial; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    @Override
    public String toString() {
        return "Gasolinera{id=" + id + ", codigo='" + codigoInterno + "', nombre='" + nombreComercial
                + "', direccion='" + direccion + "', telefono='" + telefono + "'}";
    }
}