package ERPLogistica.modelo;

import java.sql.Date;

public class Despacho {

    private int idDespacho;
    private String idRuta;
    private String hubDestino;
    private Date fechaSalida;
    private String horaSalida;
    private int pedidosTotales;
    private int progresoCarga;
    private String estado;
    private Integer idBahia;

    public Despacho() {
    }

    public Despacho(String idRuta, String hubDestino, Date fechaSalida,
            String horaSalida, int pedidosTotales, int progresoCarga) {
        this.idRuta = idRuta;
        this.hubDestino = hubDestino;
        this.fechaSalida = fechaSalida;
        this.horaSalida = horaSalida;
        this.pedidosTotales = pedidosTotales;
        this.progresoCarga = progresoCarga;
    }

    public int getIdDespacho() {
        return idDespacho;
    }

    public void setIdDespacho(int idDespacho) {
        this.idDespacho = idDespacho;
    }

    public String getIdRuta() {
        return idRuta;
    }

    public void setIdRuta(String idRuta) {
        this.idRuta = idRuta;
    }

    public String getHubDestino() {
        return hubDestino;
    }

    public void setHubDestino(String hubDestino) {
        this.hubDestino = hubDestino;
    }

    public Date getFechaSalida() {
        return fechaSalida;
    }

    public void setFechaSalida(Date fechaSalida) {
        this.fechaSalida = fechaSalida;
    }

    public String getHoraSalida() {
        return horaSalida;
    }

    public void setHoraSalida(String horaSalida) {
        this.horaSalida = horaSalida;
    }

    public int getPedidosTotales() {
        return pedidosTotales;
    }

    public void setPedidosTotales(int pedidosTotales) {
        this.pedidosTotales = pedidosTotales;
    }

    public int getProgresoCarga() {
        return progresoCarga;
    }

    public void setProgresoCarga(int progresoCarga) {
        this.progresoCarga = progresoCarga;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Integer getIdBahia() {
        return idBahia;
    }

    public void setIdBahia(Integer idBahia) {
        this.idBahia = idBahia;
    }

    @Override
    public String toString() {
        return idRuta + " - " + hubDestino + " (" + horaSalida + ") " + progresoCarga + "%";
    }
}
