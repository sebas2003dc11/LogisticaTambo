package ERPLogistica.dao;

import ERPLogistica.conexion.ConexionBD;
import ERPLogistica.modelo.OrdenPicking;
import ERPLogistica.modelo.PickingItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PickingDAO {

    public OrdenPicking obtenerOrdenActual() {
        String sql = "SELECT o.ID_ORDEN, o.CODIGO, o.TIENDA_DESTINO, o.DIRECCION, "
                + "       o.FECHA_ENTREGA, o.PRIORIDAD, o.ESTADO, o.ID_OPERARIO, "
                + "       op.NOMBRE AS NOMBRE_OPERARIO "
                + "FROM ORDEN_PICKING o "
                + "LEFT JOIN OPERARIO op ON op.ID_OPERARIO = o.ID_OPERARIO "
                + "WHERE o.ESTADO IN ('Pendiente','En Proceso') "
                + "ORDER BY CASE WHEN o.PRIORIDAD = 'Urgente' THEN 1 ELSE 2 END, "
                + "         o.FECHA_ENTREGA ASC "
                + "FETCH FIRST 1 ROWS ONLY";

        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return mapearOrden(rs);
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener orden actual: " + e.getMessage());
        }
        return null;
    }

    public List<PickingItem> listarItems(int idOrden) {
        List<PickingItem> lista = new ArrayList<>();
        String sql = "SELECT i.ID_ITEM, i.ID_ORDEN, i.ID_SKU, s.CODIGO AS CODIGO_SKU, "
                + "       s.NOMBRE AS DESCRIPCION_SKU, i.PASILLO, i.CANTIDAD, i.COMPLETADO "
                + "FROM PICKING_ITEM i "
                + "JOIN SKU s ON s.ID_SKU = i.ID_SKU "
                + "WHERE i.ID_ORDEN = ? "
                + "ORDER BY i.PASILLO ASC";

        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idOrden);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearItem(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar ítems de picking: " + e.getMessage());
        }
        return lista;
    }

    public int validarSku(int idOrden, String codigoSku) {
        String sqlBuscar = "SELECT i.ID_ITEM FROM PICKING_ITEM i "
                + "JOIN SKU s ON s.ID_SKU = i.ID_SKU "
                + "WHERE i.ID_ORDEN = ? AND UPPER(s.CODIGO) = UPPER(?)";
        String sqlUpdate = "UPDATE PICKING_ITEM SET COMPLETADO = 1 WHERE ID_ITEM = ?";

        try (Connection con = ConexionBD.obtenerConexion()) {
            int idItem = -1;
            try (PreparedStatement ps = con.prepareStatement(sqlBuscar)) {
                ps.setInt(1, idOrden);
                ps.setString(2, codigoSku);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        idItem = rs.getInt("ID_ITEM");
                    }
                }
            }

            if (idItem == -1) {
                return 0;
            }

            try (PreparedStatement ps = con.prepareStatement(sqlUpdate)) {
                ps.setInt(1, idItem);
                ps.executeUpdate();
            }
            return 1;
        } catch (SQLException e) {
            System.out.println("Error al validar SKU: " + e.getMessage());
            return -1;
        }
    }

    public boolean marcarItemManual(int idItem, boolean completado) {
        String sql = "UPDATE PICKING_ITEM SET COMPLETADO = ? WHERE ID_ITEM = ?";
        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, completado ? 1 : 0);
            ps.setInt(2, idItem);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al marcar ítem manual: " + e.getMessage());
            return false;
        }
    }

    public int[] obtenerProgreso(int idOrden) {
        String sql = "SELECT TOTAL_ITEMS, ITEMS_COMPLETADOS FROM VW_PICKING_PROGRESO WHERE ID_ORDEN = ?";
        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idOrden);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new int[]{rs.getInt("ITEMS_COMPLETADOS"), rs.getInt("TOTAL_ITEMS")};
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener progreso: " + e.getMessage());
        }
        return new int[]{0, 0};
    }

    public boolean cancelarPicking(int idOrden) {
        String sqlReset = "UPDATE PICKING_ITEM SET COMPLETADO = 0 WHERE ID_ORDEN = ?";
        String sqlLiberar = "UPDATE ORDEN_PICKING SET ID_OPERARIO = NULL, ESTADO = 'Pendiente' WHERE ID_ORDEN = ?";

        try (Connection con = ConexionBD.obtenerConexion()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps1 = con.prepareStatement(sqlReset); PreparedStatement ps2 = con.prepareStatement(sqlLiberar)) {
                ps1.setInt(1, idOrden);
                ps1.executeUpdate();
                ps2.setInt(1, idOrden);
                ps2.executeUpdate();
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                System.out.println("Error al cancelar picking, se hizo rollback: " + e.getMessage());
                return false;
            }
        } catch (SQLException e) {
            System.out.println("Error de conexión al cancelar picking: " + e.getMessage());
            return false;
        }
    }

    public int confirmarCierre(int idOrden) {
        int[] progreso = obtenerProgreso(idOrden);
        int completados = progreso[0];
        int total = progreso[1];

        if (total == 0 || completados < total) {
            return 0;
        }

        String sql = "UPDATE ORDEN_PICKING SET ESTADO = 'Lista para Despacho' WHERE ID_ORDEN = ?";
        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idOrden);
            return ps.executeUpdate() > 0 ? 1 : -1;
        } catch (SQLException e) {
            System.out.println("Error al confirmar cierre: " + e.getMessage());
            return -1;
        }
    }

    public boolean asignarOperario(int idOrden, int idOperario) {
        String sql = "UPDATE ORDEN_PICKING SET ID_OPERARIO = ?, ESTADO = 'En Proceso' WHERE ID_ORDEN = ?";
        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idOperario);
            ps.setInt(2, idOrden);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al asignar operario: " + e.getMessage());
            return false;
        }
    }

    private OrdenPicking mapearOrden(ResultSet rs) throws SQLException {
        OrdenPicking o = new OrdenPicking();
        o.setIdOrden(rs.getInt("ID_ORDEN"));
        o.setCodigo(rs.getString("CODIGO"));
        o.setTiendaDestino(rs.getString("TIENDA_DESTINO"));
        o.setDireccion(rs.getString("DIRECCION"));
        o.setFechaEntrega(rs.getDate("FECHA_ENTREGA"));
        o.setPrioridad(rs.getString("PRIORIDAD"));
        o.setEstado(rs.getString("ESTADO"));
        o.setIdOperario(rs.getInt("ID_OPERARIO"));
        o.setNombreOperario(rs.getString("NOMBRE_OPERARIO"));
        return o;
    }

    private PickingItem mapearItem(ResultSet rs) throws SQLException {
        PickingItem i = new PickingItem();
        i.setIdItem(rs.getInt("ID_ITEM"));
        i.setIdOrden(rs.getInt("ID_ORDEN"));
        i.setIdSku(rs.getInt("ID_SKU"));
        i.setCodigoSku(rs.getString("CODIGO_SKU"));
        i.setDescripcionSku(rs.getString("DESCRIPCION_SKU"));
        i.setPasillo(rs.getString("PASILLO"));
        i.setCantidad(rs.getInt("CANTIDAD"));
        i.setCompletado(rs.getInt("COMPLETADO") == 1);
        return i;
    }
}
