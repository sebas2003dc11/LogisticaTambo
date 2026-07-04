package ERPLogistica.modelo;

public class PickingItem {

    private int idItem;
    private int idOrden;
    private int idSku;
    private String codigoSku;
    private String descripcionSku;
    private String pasillo;
    private int cantidad;
    private boolean completado;

    public PickingItem() {
    }

    public PickingItem(int idSku, String codigoSku, String descripcionSku,
            String pasillo, int cantidad) {
        this.idSku = idSku;
        this.codigoSku = codigoSku;
        this.descripcionSku = descripcionSku;
        this.pasillo = pasillo;
        this.cantidad = cantidad;
        this.completado = false;
    }

    public int getIdItem() {
        return idItem;
    }

    public void setIdItem(int idItem) {
        this.idItem = idItem;
    }

    public int getIdOrden() {
        return idOrden;
    }

    public void setIdOrden(int idOrden) {
        this.idOrden = idOrden;
    }

    public int getIdSku() {
        return idSku;
    }

    public void setIdSku(int idSku) {
        this.idSku = idSku;
    }

    public String getCodigoSku() {
        return codigoSku;
    }

    public void setCodigoSku(String codigoSku) {
        this.codigoSku = codigoSku;
    }

    public String getDescripcionSku() {
        return descripcionSku;
    }

    public void setDescripcionSku(String descripcionSku) {
        this.descripcionSku = descripcionSku;
    }

    public String getPasillo() {
        return pasillo;
    }

    public void setPasillo(String pasillo) {
        this.pasillo = pasillo;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public boolean isCompletado() {
        return completado;
    }

    public void setCompletado(boolean completado) {
        this.completado = completado;
    }

    @Override
    public String toString() {
        return codigoSku + " - " + descripcionSku + " (" + pasillo + ") x" + cantidad;
    }
}
