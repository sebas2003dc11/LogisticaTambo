package ERPLogistica.modelo;

import java.sql.Date;

public class Tarea {

    private int idTarea;
    private String codigo;
    private String descripcion;
    private String estado;
    private String accion;
    private String prioridad;
    private int idOperario;
    private String nombreOperario;
    private Date fechaCreacion;
    private Date fechaCierre;

    public Tarea() {
    }

    public Tarea(int idTarea, String codigo, String descripcion, String estado, String accion) {
        this.idTarea = idTarea;
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.estado = estado;
        this.accion = accion;
    }

    // ── Getters y Setters ────────────────────────────────────────────────────
    public int getIdTarea() {
        return idTarea;
    }

    public void setIdTarea(int idTarea) {
        this.idTarea = idTarea;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getAccion() {
        return accion;
    }

    public void setAccion(String accion) {
        this.accion = accion;
    }

    public String getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(String prioridad) {
        this.prioridad = prioridad;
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

    public Date getFechaCierre() {
        return fechaCierre;
    }

    public void setFechaCierre(Date fechaCierre) {
        this.fechaCierre = fechaCierre;
    }

    @Override
    public String toString() {
        return codigo + " - " + descripcion + " [" + estado + "]";
    }
}
