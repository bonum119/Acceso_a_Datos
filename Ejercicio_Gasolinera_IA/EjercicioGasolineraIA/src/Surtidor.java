/** Equipo de dispensación adscrito a una estación. */
public class Surtidor {

    private int id;
    private Gasolinera gasolinera;
    private String codigoEquipo;
    private int numeroVisible;
    private String tipoCombustible;
    private EstadoSurtidor estado;

    public Surtidor(int id, Gasolinera gasolinera, String codigoEquipo, int numeroVisible,
                    String tipoCombustible, EstadoSurtidor estado) {
        if (gasolinera == null) {
            throw new IllegalArgumentException("Un surtidor siempre pertenece a una estación.");
        }
        if (estado == null) {
            estado = EstadoSurtidor.ACTIVO;
        }
        this.id = id;
        this.gasolinera = gasolinera;
        this.codigoEquipo = codigoEquipo;
        this.numeroVisible = numeroVisible;
        this.tipoCombustible = tipoCombustible;
        this.estado = estado;
    }

    public void setEstado(EstadoSurtidor estado) { this.estado = estado; }

    public int getId() { return id; }
    public Gasolinera getGasolinera() { return gasolinera; }
    public String getCodigoEquipo() { return codigoEquipo; }
    public int getNumeroVisible() { return numeroVisible; }
    public String getTipoCombustible() { return tipoCombustible; }
    public EstadoSurtidor getEstado() { return estado; }

    @Override
    public String toString() {
        return "Surtidor{id=" + id + ", equipo='" + codigoEquipo + "', numero=" + numeroVisible
                + ", combustible='" + tipoCombustible + "', estado=" + estado + "}";
    }
}
