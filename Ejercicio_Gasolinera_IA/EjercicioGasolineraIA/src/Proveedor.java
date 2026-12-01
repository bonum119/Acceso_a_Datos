import java.util.ArrayList;
import java.util.List;

/** Proveedor con al menos un acuerdo de suministro registrado. */
public class Proveedor {

    private int id;
    private String codigoInterno;
    private String identificacionFiscal;
    private String razonSocial;
    private String datosContacto;
    private final List<AcuerdoSuministro> acuerdos = new ArrayList<>();

    public Proveedor(int id, String codigoInterno, String identificacionFiscal,
                     String razonSocial, String datosContacto) {
        this.id = id;
        this.codigoInterno = codigoInterno;
        this.identificacionFiscal = identificacionFiscal;
        this.razonSocial = razonSocial;
        this.datosContacto = datosContacto;
    }

    public void addAcuerdo(AcuerdoSuministro acuerdo) {
        if (acuerdo.getProveedor() != this) {
            throw new IllegalArgumentException("El acuerdo debe pertenecer a este proveedor.");
        }
        for (AcuerdoSuministro existente : acuerdos) {
            if (existente.getProducto() == acuerdo.getProducto()) {
                throw new IllegalStateException("Ya existe un acuerdo vigente para ese producto.");
            }
        }
        acuerdos.add(acuerdo);
    }

    public int getId() { return id; }
    public String getCodigoInterno() { return codigoInterno; }
    public String getIdentificacionFiscal() { return identificacionFiscal; }
    public String getRazonSocial() { return razonSocial; }
    public String getDatosContacto() { return datosContacto; }
    public List<AcuerdoSuministro> getAcuerdos() { return acuerdos; }

    @Override
    public String toString() {
        return "Proveedor{id=" + id + ", codigo='" + codigoInterno + "', razon='" + razonSocial + "'}";
    }
}
