package ERPLogistica.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class ConexionBD {

    
    private static final String HOST = "localhost";
    private static final String PUERTO = "1521";
    private static final String SERVICIO = "xe";
    private static final String USUARIO = "erp";
    private static final String PASSWORD = "erp";

    private static final String URL
            = "jdbc:oracle:thin:@" + HOST + ":" + PUERTO + ":" + SERVICIO;

    
    static {
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
        } catch (ClassNotFoundException e) {
            System.out.println("Error: No se encontró el driver de Oracle (ojdbc). "
                    + "Verifica que el .jar esté agregado a las Librerías del proyecto.");
            e.printStackTrace();
        }
    }

    
    public static Connection obtenerConexion() {
        try {
            return DriverManager.getConnection(URL, USUARIO, PASSWORD);
        } catch (SQLException e) {
            System.out.println("Error al conectar con Oracle XE: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    
    public static void cerrarConexion(Connection con) {
        if (con != null) {
            try {
                con.close();
            } catch (SQLException e) {
                System.out.println("Error al cerrar la conexión: " + e.getMessage());
            }
        }
    }

    
    public static void main(String[] args) {
        Connection con = obtenerConexion();
        if (con != null) {
            System.out.println("✔ Conexión exitosa a Oracle XE (erp@xe)");
            cerrarConexion(con);
        } else {
            System.out.println("✘ No se pudo conectar. Revisa usuario, password o el driver.");
        }
    }
}
