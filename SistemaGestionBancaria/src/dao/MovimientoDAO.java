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
import modelo.Movimiento;
/**
 *
 * @author maria
 */
public class MovimientoDAO {

    public ArrayList<Movimiento> listar(String texto)
            throws SQLException {

        ArrayList<Movimiento> movimientos = new ArrayList<>();

        String sql = "SELECT m.*, "
                + "o.numero_cuenta AS numero_origen, "
                + "d.numero_cuenta AS numero_destino "
                + "FROM movimientos m "
                + "LEFT JOIN cuentas o ON m.cuenta_origen = o.id_cuenta "
                + "LEFT JOIN cuentas d ON m.cuenta_destino = d.id_cuenta "
                + "WHERE o.numero_cuenta LIKE ? "
                + "OR d.numero_cuenta LIKE ? "
                + "ORDER BY m.fecha DESC, m.id_movimiento DESC";

        try (Connection con = ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            String patron = "%" + texto + "%";

            ps.setString(1, patron);
            ps.setString(2, patron);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Integer origen = null;
                    Integer destino = null;

                    if (rs.getString("cuenta_origen") != null) {
                        origen = rs.getInt("cuenta_origen");
                    }

                    if (rs.getString("cuenta_destino") != null) {
                        destino = rs.getInt("cuenta_destino");
                    }

                    Movimiento movimiento = new Movimiento(
                            rs.getInt("id_movimiento"),
                            origen,
                            destino,
                            rs.getString("tipo"),
                            rs.getBigDecimal("monto"),
                            rs.getTimestamp("fecha").toLocalDateTime(),
                            rs.getString("estado"),
                            rs.getString("detalle"));

                    movimiento.setNumeroOrigen(
                            rs.getString("numero_origen"));

                    movimiento.setNumeroDestino(
                            rs.getString("numero_destino"));

                    movimientos.add(movimiento);
                }
            }
        }

        return movimientos;
    }
}
