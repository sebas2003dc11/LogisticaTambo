package ERPLogistica.dao;

import ERPLogistica.conexion.ConexionBD;
import ERPLogistica.modelo.Tarea;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class TareaDAO {

   
    public List<Tarea> listarTareas() {
        List<Tarea> lista = new ArrayList<>();
        String sql = "SELECT t.ID_TAREA, t.CODIGO, t.DESCRIPCION, t.ESTADO, t.ACCION, "
                + "       t.PRIORIDAD, t.ID_OPERARIO, o.NOMBRE AS NOMBRE_OPERARIO, "
                + "       t.FECHA_CREACION "
                + "FROM TAREA t "
                + "LEFT JOIN OPERARIO o ON o.ID_OPERARIO = t.ID_OPERARIO "
                + "ORDER BY "
                + "  CASE t.ESTADO "
                + "    WHEN 'Urgente'    THEN 1 "
                + "    WHEN 'En Proceso' THEN 2 "
                + "    WHEN 'Pendiente'  THEN 3 "
                + "    WHEN 'Completado' THEN 4 "
                + "  END, t.FECHA_CREACION DESC";

        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Tarea t = new Tarea();
                t.setIdTarea(rs.getInt("ID_TAREA"));
                t.setCodigo(rs.getString("CODIGO"));
                t.setDescripcion(rs.getString("DESCRIPCION"));
                t.setEstado(rs.getString("ESTADO"));
                t.setAccion(rs.getString("ACCION"));
                t.setPrioridad(rs.getString("PRIORIDAD"));
                t.setIdOperario(rs.getInt("ID_OPERARIO"));
                t.setNombreOperario(rs.getString("NOMBRE_OPERARIO"));
                t.setFechaCreacion(rs.getDate("FECHA_CREACION"));
                lista.add(t);
            }
        } catch (SQLException e) {
            System.out.println("Error al listar tareas: " + e.getMessage());
        }
        return lista;
    }

    public List<Tarea> listarTareasPaginado(int pagina, int tamanoPagina) {
        List<Tarea> todas = listarTareas();
        List<Tarea> pagina_resultado = new ArrayList<>();
        int inicio = (pagina - 1) * tamanoPagina;
        int fin = Math.min(inicio + tamanoPagina, todas.size());
        if (inicio < todas.size()) {
            pagina_resultado.addAll(todas.subList(inicio, fin));
        }
        return pagina_resultado;
    }

    
    public boolean insertarTarea(String descripcion, String prioridad, int idOperario) {
        String sqlSecuencia = "SELECT SEQ_CODIGO_TAREA.NEXTVAL FROM DUAL";
        String sqlInsert = "INSERT INTO TAREA (CODIGO, DESCRIPCION, ESTADO, ACCION, PRIORIDAD, ID_OPERARIO) "
                + "VALUES (?, ?, 'Pendiente', 'Gestionar', ?, ?)";

        try (Connection con = ConexionBD.obtenerConexion()) {
            String codigo;
            try (PreparedStatement psSeq = con.prepareStatement(sqlSecuencia); ResultSet rs = psSeq.executeQuery()) {
                rs.next();
                codigo = "#TK-" + rs.getInt(1);
            }

            try (PreparedStatement ps = con.prepareStatement(sqlInsert)) {
                ps.setString(1, codigo);
                ps.setString(2, descripcion);
                ps.setString(3, prioridad);
                ps.setInt(4, idOperario);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error al insertar tarea: " + e.getMessage());
            return false;
        }
    }

   
    public boolean actualizarEstado(int idTarea, String nuevoEstado) {
        String sql = "UPDATE TAREA SET ESTADO = ? "
                + (nuevoEstado.equals("Completado") ? ", FECHA_CIERRE = SYSDATE " : "")
                + "WHERE ID_TAREA = ?";
        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setInt(2, idTarea);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al actualizar estado: " + e.getMessage());
            return false;
        }
    }

    
    public int contarTareas() {
        String sql = "SELECT COUNT(*) FROM TAREA";
        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("Error al contar tareas: " + e.getMessage());
        }
        return 0;
    }

    
    public int contarOrdenesActivas() {
        String sql = "SELECT COUNT(*) FROM ORDEN_PICKING "
                + "WHERE ESTADO IN ('Pendiente','En Proceso')";
        return ejecutarConteo(sql);
    }

    public int contarAlertasStock() {
        String sql = "SELECT COUNT(*) FROM VW_SKU_ESTADO WHERE ESTADO IN ('Stock Bajo','Sin Stock')";
        return ejecutarConteo(sql);
    }

    
    public int contarDespachosActivos() {
        String sql = "SELECT COUNT(*) FROM DESPACHO WHERE TRUNC(FECHA_SALIDA) = TRUNC(SYSDATE)";
        return ejecutarConteo(sql);
    }

    
    public int contarDespachosEnTransito() {
        String sql = "SELECT COUNT(*) FROM DESPACHO WHERE ESTADO = 'Despachado - En tránsito'";
        return ejecutarConteo(sql);
    }

    
    public int contarDespachosCargando() {
        String sql = "SELECT COUNT(*) FROM DESPACHO WHERE ESTADO = 'Programado' "
                + "AND TRUNC(FECHA_SALIDA) = TRUNC(SYSDATE)";
        return ejecutarConteo(sql);
    }

    
    private int ejecutarConteo(String sql) {
        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("Error en conteo: " + e.getMessage());
        }
        return 0;
    }
}
