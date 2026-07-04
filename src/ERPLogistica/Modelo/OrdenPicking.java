package ERPLogistica.modelo;

import java.sql.Date;

public class OrdenPicking {

    private int idOrden;
    private String codigo;        
    private String tiendaDestino;
    private String direccion;
    private Date fechaEntrega;
    private String prioridad;       
    private String estado;         
    private int idOperario;
    private String nombreOperario;
    private Date fechaCreacion;

    public OrdenPicking() {
    }

    public OrdenPicking(String codigo, String tiendaDestino, String direccion,
            Date fechaEntrega, String prioridad) {
        this.codigo = codigo;
        this.tiendaDestino = tiendaDestino;
        this.direccion = direccion;
        this.fechaEntrega = fechaEntrega;
        this.prioridad = prioridad;
    }

    public int getIdOrden() {
        return idOrden;
    }

    public void setIdOrden(int idOrden) {
        this.idOrden = idOrden;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getTiendaDestino() {
        return tiendaDestino;
    }

    public void setTiendaDestino(String tiendaDestino) {
        this.tiendaDestino = tiendaDestino;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public Date getFechaEntrega() {
        return fechaEntrega;
    }

    public void setFechaEntrega(Date fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }

    public String getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(String prioridad) {
        this.prioridad = prioridad;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int getIdOperario() {
        return idOperario;
    }

    public void setIdOperario(int idOperario) {
        this.idOperario = idOperario;
    }

    public String getNombreOperario() {
        return nombreOperario;
    }

    public void setNombreOperario(String nombreOperario) {
        this.nombreOperario = nombreOperario;
    }

    public Date getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(Date fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    @Override
    public String toString() {
        return codigo + " - " + tiendaDestino + " [" + estado + "]";
    }
}
