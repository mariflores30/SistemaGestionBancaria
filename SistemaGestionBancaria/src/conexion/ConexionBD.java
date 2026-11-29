/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package conexion;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author maria
 */
public class ConexionBD {
    private static final String URL = "jdbc:mariadb://localhost:3306/sistema_bancario?sslMode=disable";
    private static final String USUARIO = "usuario_banco";
    private static final String CONTRASENA = "Banco2026";
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }
    public static void main(String[] args) {
        try (Connection con = getConnection()) {
            System.out.println("Conexion exitosa a MariaDB");
        } catch (SQLException e) {
            System.out.println("Error de conexion: " + e.getMessage());
        }
    }
}