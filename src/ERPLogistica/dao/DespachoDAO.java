package ERPLogistica.dao;

import ERPLogistica.conexion.ConexionBD;
import ERPLogistica.modelo.Bahia;
import ERPLogistica.modelo.Despacho;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DespachoDAO {

    public Despacho obtenerProximoDespacho() {
        String sql = "SELECT * FROM ( "
                + "  SELECT ID_DESPACHO, ID_RUTA, HUB_DESTINO, FECHA_SALIDA, HORA_SALIDA, "
                + "         PEDIDOS_TOTALES, PROGRESO_CARGA, ESTADO, ID_BAHIA "
                + "  FROM DESPACHO "
                + "  WHERE ESTADO = 'Programado' AND TRUNC(FECHA_SALIDA) = TRUNC(SYSDATE) "
                + "  ORDER BY HORA_SALIDA ASC "
                + ") WHERE ROWNUM = 1";

        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return mapearDespacho(rs);
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener próximo despacho: " + e.getMessage());
        }
        return null;
    }

    public List<Despacho> listarCronograma(int diasOffset) {
        List<Despacho> lista = new ArrayList<>();
        String sql = "SELECT ID_DESPACHO, ID_RUTA, HUB_DESTINO, FECHA_SALIDA, HORA_SALIDA, "
                + "       PEDIDOS_TOTALES, PROGRESO_CARGA, ESTADO, ID_BAHIA "
                + "FROM DESPACHO "
                + "WHERE TRUNC(FECHA_SALIDA) = TRUNC(SYSDATE) + ? "
                + "ORDER BY HORA_SALIDA ASC";

        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, diasOffset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearDespacho(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar cronograma: " + e.getMessage());
        }
        return lista;
    }

    public boolean actualizarProgreso(int idDespacho, int nuevoProgreso) {
        String sql = "UPDATE DESPACHO SET PROGRESO_CARGA = ? WHERE ID_DESPACHO = ?";
        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, Math.min(100, Math.max(0, nuevoProgreso)));
            ps.setInt(2, idDespacho);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al actualizar progreso: " + e.getMessage());
            return false;
        }
    }

    public Despacho obtenerDespachoPorId(int idDespacho) {
        String sql = "SELECT ID_DESPACHO, ID_RUTA, HUB_DESTINO, FECHA_SALIDA, HORA_SALIDA, "
                + "       PEDIDOS_TOTALES, PROGRESO_CARGA, ESTADO, ID_BAHIA "
                + "FROM DESPACHO WHERE ID_DESPACHO = ?";
        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idDespacho);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearDespacho(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener despacho: " + e.getMessage());
        }
        return null;
    }

    public boolean despacharAhora(int idDespacho) {
        String sqlDespacho = "UPDATE DESPACHO SET ESTADO = 'Despachado - En tránsito' WHERE ID_DESPACHO = ?";
        String sqlLiberarBahia = "UPDATE BAHIA SET ESTADO = 'Libre', ID_OPERARIO = NULL, "
                + "ID_DESPACHO = NULL, PROXIMA_SALIDA = NULL "
                + "WHERE ID_DESPACHO = ?";

        try (Connection con = ConexionBD.obtenerConexion()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps1 = con.prepareStatement(sqlDespacho); PreparedStatement ps2 = con.prepareStatement(sqlLiberarBahia)) {

                ps1.setInt(1, idDespacho);
                ps1.executeUpdate();

                ps2.setInt(1, idDespacho);
                ps2.executeUpdate();

                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                System.out.println("Error al despachar, se hizo rollback: " + e.getMessage());
                return false;
            }
        } catch (SQLException e) {
            System.out.println("Error de conexión al despachar: " + e.getMessage());
            return false;
        }
    }

    public List<Bahia> listarBahias() {
        List<Bahia> lista = new ArrayList<>();
        String sql = "SELECT b.ID_BAHIA, b.NUMERO, b.ESTADO, b.ID_OPERARIO, "
                + "       o.NOMBRE AS NOMBRE_OPERARIO, b.ID_DESPACHO, "
                + "       d.ID_RUTA, b.PROXIMA_SALIDA "
                + "FROM BAHIA b "
                + "LEFT JOIN OPERARIO o ON o.ID_OPERARIO = b.ID_OPERARIO "
                + "LEFT JOIN DESPACHO d ON d.ID_DESPACHO = b.ID_DESPACHO "
                + "ORDER BY b.NUMERO ASC";

        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearBahia(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar bahías: " + e.getMessage());
        }
        return lista;
    }

    public Bahia obtenerDetalleBahia(int idBahia) {
        String sql = "SELECT b.ID_BAHIA, b.NUMERO, b.ESTADO, b.ID_OPERARIO, "
                + "       o.NOMBRE AS NOMBRE_OPERARIO, b.ID_DESPACHO, "
                + "       d.ID_RUTA, b.PROXIMA_SALIDA "
                + "FROM BAHIA b "
                + "LEFT JOIN OPERARIO o ON o.ID_OPERARIO = b.ID_OPERARIO "
                + "LEFT JOIN DESPACHO d ON d.ID_DESPACHO = b.ID_DESPACHO "
                + "WHERE b.ID_BAHIA = ?";

        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idBahia);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearBahia(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener detalle de bahía: " + e.getMessage());
        }
        return null;
    }

    public boolean asignarBahia(int idBahia, int idDespacho, int idOperario, String proximaSalida) {
        String sql = "UPDATE BAHIA SET ESTADO = 'Ocupado', ID_DESPACHO = ?, "
                + "ID_OPERARIO = ?, PROXIMA_SALIDA = ? WHERE ID_BAHIA = ?";
        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idDespacho);
            ps.setInt(2, idOperario);
            ps.setString(3, proximaSalida);
            ps.setInt(4, idBahia);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al asignar bahía: " + e.getMessage());
            return false;
        }
    }

    private Despacho mapearDespacho(ResultSet rs) throws SQLException {
        Despacho d = new Despacho();
        d.setIdDespacho(rs.getInt("ID_DESPACHO"));
        d.setIdRuta(rs.getString("ID_RUTA"));
        d.setHubDestino(rs.getString("HUB_DESTINO"));
        d.setFechaSalida(rs.getDate("FECHA_SALIDA"));
        d.setHoraSalida(rs.getString("HORA_SALIDA"));
        d.setPedidosTotales(rs.getInt("PEDIDOS_TOTALES"));
        d.setProgresoCarga(rs.getInt("PROGRESO_CARGA"));
        d.setEstado(rs.getString("ESTADO"));
        int idBahia = rs.getInt("ID_BAHIA");
        d.setIdBahia(rs.wasNull() ? null : idBahia);
        return d;
    }

    private Bahia mapearBahia(ResultSet rs) throws SQLException {
        Bahia b = new Bahia();
        b.setIdBahia(rs.getInt("ID_BAHIA"));
        b.setNumero(rs.getString("NUMERO"));
        b.setEstado(rs.getString("ESTADO"));

        int idOperario = rs.getInt("ID_OPERARIO");
        b.setIdOperario(rs.wasNull() ? null : idOperario);
        b.setNombreOperario(rs.getString("NOMBRE_OPERARIO"));

        int idDespacho = rs.getInt("ID_DESPACHO");
        b.setIdDespacho(rs.wasNull() ? null : idDespacho);
        b.setIdRutaAsignada(rs.getString("ID_RUTA"));
        b.setProximaSalida(rs.getString("PROXIMA_SALIDA"));
        return b;
    }
}
