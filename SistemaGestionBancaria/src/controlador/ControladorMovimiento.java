/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;
import dao.MovimientoDAO;
import java.sql.SQLException;
import java.util.ArrayList;
import modelo.Movimiento;
import vista.PanelMovimiento;

/**
 *
 * @author maria
 */
public class ControladorMovimiento {

    private final PanelMovimiento vista;
    private final MovimientoDAO movimientoDAO;

    public ControladorMovimiento(PanelMovimiento vista) {
        this.vista = vista;
        this.movimientoDAO = new MovimientoDAO();
        vista.getBtnConsultar().addActionListener(
                e -> consultarMovimientos());
        vista.getBtnMostrarTodos().addActionListener(
                e -> mostrarTodos());
        mostrarTodos();
    }

    private void consultarMovimientos() {
        String numeroCuenta =
                vista.getTxtNumeroCuenta().getText().trim();
        if (numeroCuenta.equals("")) {
            vista.mostrarMensaje(
                    "Ingrese un número de cuenta para consultar.");

            return;
        }
        try {
            ArrayList<Movimiento> movimientos =
                    movimientoDAO.listar(numeroCuenta);
            vista.mostrarMovimientos(movimientos);
            if (movimientos.isEmpty()) {
                vista.mostrarMensaje(
                        "No se encontraron movimientos para esa cuenta.");
            }
        } catch (SQLException e) {
            vista.mostrarMensaje(
                    "Error al consultar los movimientos: "
                    + e.getMessage());
        }
    }
    private void mostrarTodos() {
        try {
            vista.getTxtNumeroCuenta().setText("");
            ArrayList<Movimiento> movimientos =
                    movimientoDAO.listar("");
            vista.mostrarMovimientos(movimientos);
        } catch (SQLException e) {

            vista.mostrarMensaje(
                    "Error al cargar los movimientos: "
                    + e.getMessage());
        }
    }
}