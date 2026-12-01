package dao;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
import conexion.ConexionBD;
import java.sql.Connection;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import modelo.Cuenta;
/**
 *
 * @author UTN
 */
public class CuentaDAO {
    public int crearCuenta(int idCliente) throws SQLException {
        String sql = "{CALL sp_crear_cuenta(?, ?)}";
        try (Connection con = ConexionBD.getConnection();
                CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idCliente);
            cs.registerOutParameter(2, Types.INTEGER);
            cs.execute();
            return cs.getInt(2);
        }
    }
    public ArrayList<Cuenta> listar(int idCliente) throws SQLException {
        ArrayList<Cuenta> cuentas = new ArrayList<>();
        String sql = "SELECT c.id_cuenta, c.id_cliente, "
                + "c.numero_cuenta, c.saldo, c.fecha_apertura, "
                + "c.estado, cl.nombre AS nombre_cliente "
                + "FROM cuentas c "
                + "INNER JOIN clientes cl "
                + "ON c.id_cliente = cl.id_cliente";

        if (idCliente != 0) {
            sql = sql + " WHERE c.id_cliente = ?";
        }
        sql = sql + " ORDER BY c.id_cuenta";
        try (Connection con = ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            if (idCliente != 0) {
                ps.setInt(1, idCliente);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cuenta cuenta = new Cuenta(
                            rs.getInt("id_cuenta"),
                            rs.getInt("id_cliente"),
                            rs.getString("numero_cuenta"),
                            rs.getBigDecimal("saldo"),
                            rs.getTimestamp("fecha_apertura").toLocalDateTime(),
                            rs.getString("estado"));

                    cuenta.setNombreCliente(
                            rs.getString("nombre_cliente"));

                    cuentas.add(cuenta);
                }
            }
        }
        return cuentas;
    }

    public int cerrarCuenta(int idCuenta) throws SQLException {
        String sql = "UPDATE cuentas SET estado = 'CERRADA' "
                + "WHERE id_cuenta = ? "
                + "AND saldo = 0 "
                + "AND estado = 'ACTIVA'";
        try (Connection con = ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCuenta);

            return ps.executeUpdate();
        }
    }
}