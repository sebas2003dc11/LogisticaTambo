package ERPLogistica.dao;

import ERPLogistica.conexion.ConexionBD;
import ERPLogistica.modelo.Sku;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SkuDAO {

    public List<Sku> listarSkus() {
        List<Sku> lista = new ArrayList<>();
        String sql = "SELECT ID_SKU, CODIGO, NOMBRE, CATEGORIA, STOCK, STOCK_MINIMO, "
                + "       PRECIO_UNITARIO, VALOR_TOTAL, ESTADO "
                + "FROM VW_SKU_ESTADO "
                + "ORDER BY CODIGO";

        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearSku(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar SKUs: " + e.getMessage());
        }
        return lista;
    }

    public List<Sku> listarSkusPaginado(int pagina, int tamanoPagina) {
        List<Sku> lista = new ArrayList<>();
        String sql = "SELECT * FROM ( "
                + "  SELECT v.*, ROWNUM AS RN FROM ( "
                + "    SELECT ID_SKU, CODIGO, NOMBRE, CATEGORIA, STOCK, STOCK_MINIMO, "
                + "           PRECIO_UNITARIO, VALOR_TOTAL, ESTADO "
                + "    FROM VW_SKU_ESTADO ORDER BY CODIGO "
                + "  ) v WHERE ROWNUM <= ? "
                + ") WHERE RN > ?";

        int hasta = pagina * tamanoPagina;
        int desde = (pagina - 1) * tamanoPagina;

        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, hasta);
            ps.setInt(2, desde);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearSku(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al paginar SKUs: " + e.getMessage());
        }
        return lista;
    }

    public List<Sku> buscarSkus(String texto) {
        List<Sku> lista = new ArrayList<>();
        String sql = "SELECT ID_SKU, CODIGO, NOMBRE, CATEGORIA, STOCK, STOCK_MINIMO, "
                + "       PRECIO_UNITARIO, VALOR_TOTAL, ESTADO "
                + "FROM VW_SKU_ESTADO "
                + "WHERE UPPER(NOMBRE) LIKE UPPER(?) OR UPPER(CODIGO) = UPPER(?) "
                + "ORDER BY CODIGO";

        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + texto + "%");
            ps.setString(2, texto);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearSku(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar SKUs: " + e.getMessage());
        }
        return lista;
    }

    public boolean actualizarStock(int idSku, int nuevoStock) {
        String sql = "UPDATE SKU SET STOCK = ? WHERE ID_SKU = ?";
        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, nuevoStock);
            ps.setInt(2, idSku);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al actualizar stock: " + e.getMessage());
            return false;
        }
    }

    public boolean insertarSku(String codigo, String nombre, String categoria,
            int stockApertura, int stockMinimo, double precioUnitario) {
        String sql = "INSERT INTO SKU (CODIGO, NOMBRE, CATEGORIA, STOCK, STOCK_MINIMO, PRECIO_UNITARIO) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.setString(2, nombre);
            ps.setString(3, categoria);
            ps.setInt(4, stockApertura);
            ps.setInt(5, stockMinimo);
            ps.setDouble(6, precioUnitario);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al insertar SKU: " + e.getMessage());
            return false;
        }
    }

    public Sku obtenerPorCodigo(String codigo) {
        String sql = "SELECT ID_SKU, CODIGO, NOMBRE, CATEGORIA, STOCK, STOCK_MINIMO, "
                + "       PRECIO_UNITARIO, VALOR_TOTAL, ESTADO "
                + "FROM VW_SKU_ESTADO WHERE CODIGO = ?";
        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearSku(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener SKU: " + e.getMessage());
        }
        return null;
    }

    public int contarTotalSkus() {
        return ejecutarConteo("SELECT COUNT(*) FROM SKU");
    }

    public int contarStockBajo() {
        return ejecutarConteo("SELECT COUNT(*) FROM VW_SKU_ESTADO WHERE ESTADO IN ('Stock Bajo','Sin Stock')");
    }

    public int contarCategorias() {
        return ejecutarConteo("SELECT COUNT(DISTINCT CATEGORIA) FROM SKU");
    }

    public double calcularValorTotalInventario() {
        String sql = "SELECT NVL(SUM(VALOR_TOTAL), 0) FROM VW_SKU_ESTADO";
        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.out.println("Error al calcular valor total: " + e.getMessage());
        }
        return 0;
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

    private Sku mapearSku(ResultSet rs) throws SQLException {
        Sku s = new Sku();
        s.setIdSku(rs.getInt("ID_SKU"));
        s.setCodigo(rs.getString("CODIGO"));
        s.setNombre(rs.getString("NOMBRE"));
        s.setCategoria(rs.getString("CATEGORIA"));
        s.setStock(rs.getInt("STOCK"));
        s.setStockMinimo(rs.getInt("STOCK_MINIMO"));
        s.setPrecioUnitario(rs.getDouble("PRECIO_UNITARIO"));
        s.setValorTotal(rs.getDouble("VALOR_TOTAL"));
        s.setEstado(rs.getString("ESTADO"));
        return s;
    }
}
