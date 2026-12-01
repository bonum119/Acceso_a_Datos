/** Ficha de emisión de tickets de una estación (1:1 con Gasolinera). */
public class ConfiguracionFacturacion {

    private int id;
    private Gasolinera gasolinera;
    private String codigoConfiguracion;
    private String serieTickets;
    private int siguienteNumeroTicket;
    private String textoPie;

    public ConfiguracionFacturacion(int id, Gasolinera gasolinera, String codigoConfiguracion,
                                    String serieTickets, int siguienteNumeroTicket, String textoPie) {
        if (gasolinera == null) {
            throw new IllegalArgumentException("La ficha necesita una estación.");
        }
        if (siguienteNumeroTicket <= 0) {
            throw new IllegalArgumentException("El siguiente número de ticket debe ser positivo.");
        }
        this.id = id;
        this.gasolinera = gasolinera;
        this.codigoConfiguracion = codigoConfiguracion;
        this.serieTickets = serieTickets;
        this.siguienteNumeroTicket = siguienteNumeroTicket;
        this.textoPie = textoPie;
    }

    /** Reserva el número actual y deja preparado el siguiente. */
    public String reservarNumeroTicket() {
        String ticket = serieTickets + "-" + siguienteNumeroTicket;
        siguienteNumeroTicket++;
        return ticket;
    }

    public int getId() { return id; }
    public Gasolinera getGasolinera() { return gasolinera; }
    public String getCodigoConfiguracion() { return codigoConfiguracion; }
    public String getSerieTickets() { return serieTickets; }
    public int getSiguienteNumeroTicket() { return siguienteNumeroTicket; }
    public String getTextoPie() { return textoPie; }

    @Override
    public String toString() {
        return "ConfiguracionFacturacion{id=" + id + ", codigo='" + codigoConfiguracion
                + "', serie='" + serieTickets + "', siguiente=" + siguienteNumeroTicket + "}";
    }
}
