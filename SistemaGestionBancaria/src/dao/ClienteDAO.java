/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;
import conexion.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import modelo.Cliente;
/**
 *
 * @author maria
 */
public class ClienteDAO {

    public ArrayList<Cliente> listar(String texto) throws SQLException {

        ArrayList<Cliente> clientes = new ArrayList<>();

        String sql = "SELECT * FROM clientes "
                + "WHERE nombre LIKE ? OR identificacion LIKE ? "
                + "ORDER BY id_cliente";

        try (Connection con = ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            String patron = "%" + texto + "%";

            ps.setString(1, patron);
            ps.setString(2, patron);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Cliente cliente = new Cliente(
                            rs.getInt("id_cliente"),
                            rs.getString("identificacion"),
                            rs.getString("nombre"),
                            rs.getString("telefono"),
                            rs.getString("correo"));

                    clientes.add(cliente);
                }
            }
        }

        return clientes;
    }

    public int insertar(Cliente cliente) throws SQLException {

        String sql = "INSERT INTO clientes "
                + "(identificacion, nombre, telefono, correo) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cliente.getIdentificacion());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());

            return ps.executeUpdate();
        }
    }

    public int actualizar(Cliente cliente) throws SQLException {

        String sql = "UPDATE clientes SET "
                + "identificacion = ?, "
                + "nombre = ?, "
                + "telefono = ?, "
                + "correo = ? "
                + "WHERE id_cliente = ?";

        try (Connection con = ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cliente.getIdentificacion());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());
            ps.setInt(5, cliente.getIdCliente());

            return ps.executeUpdate();
        }
    }

    public int eliminar(int idCliente) throws SQLException {

        String sql = "DELETE FROM clientes WHERE id_cliente = ?";

        try (Connection con = ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCliente);

            return ps.executeUpdate();
        }
    }

    public boolean existeIdentificacion(String identificacion,
            int idExcluido) throws SQLException {

        String sql = "SELECT COUNT(*) FROM clientes "
                + "WHERE identificacion = ? AND id_cliente <> ?";

        try (Connection con = ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, identificacion);
            ps.setInt(2, idExcluido);

            try (ResultSet rs = ps.executeQuery()) {

                rs.next();

                return rs.getInt(1) > 0;
            }
        }
    }

    public boolean tieneCuentas(int idCliente) throws SQLException {

        String sql = "SELECT COUNT(*) FROM cuentas "
                + "WHERE id_cliente = ?";

        try (Connection con = ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCliente);

            try (ResultSet rs = ps.executeQuery()) {

                rs.next();

                return rs.getInt(1) > 0;
            }
        }
    }
}