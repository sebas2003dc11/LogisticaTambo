package ERPLogistica.modelo;

public class Bahia {

    private int idBahia;
    private String numero;
    private String estado;
    private Integer idOperario;
    private String nombreOperario;
    private Integer idDespacho;
    private String idRutaAsignada;
    private String proximaSalida;

    public Bahia() {
    }

    public Bahia(String numero, String estado) {
        this.numero = numero;
        this.estado = estado;
    }

    public int getIdBahia() {
        return idBahia;
    }

    public void setIdBahia(int idBahia) {
        this.idBahia = idBahia;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Integer getIdOperario() {
        return idOperario;
    }

    public void setIdOperario(Integer idOperario) {
        this.idOperario = idOperario;
    }

    public String getNombreOperario() {
        return nombreOperario;
    }

    public void setNombreOperario(String nombreOperario) {
        this.nombreOperario = nombreOperario;
    }

    public Integer getIdDespacho() {
        return idDespacho;
    }

    public void setIdDespacho(Integer idDespacho) {
        this.idDespacho = idDespacho;
    }

    public String getIdRutaAsignada() {
        return idRutaAsignada;
    }

    public void setIdRutaAsignada(String idRutaAsignada) {
        this.idRutaAsignada = idRutaAsignada;
    }

    public String getProximaSalida() {
        return proximaSalida;
    }

    public void setProximaSalida(String proximaSalida) {
        this.proximaSalida = proximaSalida;
    }

    public boolean isOcupado() {
        return "Ocupado".equals(estado);
    }

    @Override
    public String toString() {
        return "Bahía " + numero + " (" + estado + ")";
    }
}
