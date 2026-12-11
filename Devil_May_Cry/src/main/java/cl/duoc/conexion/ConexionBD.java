package cl.duoc.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    // --- CONFIGURACIÓN DE BASE DE DATOS (XAMPP / MySQL) ---
    private static final String URL = "jdbc:mysql://localhost:3306/devil_may_cry_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago";
    private static final String USUARIO = "root";
    private static final String PASSWORD = "";

    // Constructor privado para evitar instanciar la clase utilitaria
    private ConexionBD() {
    }

    /**
     * Abre y devuelve una nueva conexión JDBC hacia MySQL.
     * Se recomienda usarla dentro de un bloque try-with-resources en los DAO
     * para garantizar que se cierre automáticamente al terminar la consulta.
     */
    public static Connection obtenerConexion() throws SQLException {
        try {
            // Carga explícita del driver (útil en proyectos Ant de NetBeans si no usa SPI automático)
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USUARIO, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Error crítico: No se encontró el driver JDBC de MySQL (mysql-connector-j). Verifica las librerías del proyecto.", e);
        } catch (SQLException e) {
            throw new SQLException("No se pudo conectar a la base de datos. Verifica que MySQL esté iniciado en XAMPP y que los datos de conexión sean correctos. Detalle: " + e.getMessage(), e);
        }
    }
}