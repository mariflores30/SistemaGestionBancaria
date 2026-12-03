/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;
import dao.CuentaDAO;
import dao.ClienteDAO;
import modelo.Cuenta;
import modelo.Cliente;
import vista.PnlCuentas;
import java.sql.SQLException;
import java.util.ArrayList;
/**
 *
 * @author maria
 */
public class ControladorCuenta {

    private final PnlCuentas vista;
    private final CuentaDAO cuentaDAO;
    private final ClienteDAO clienteDAO;

    private ArrayList<Cliente> listaClientes;
    private ArrayList<Cuenta> listaCuentas;

    public ControladorCuenta(PnlCuentas vista) {

        this.vista = vista;
        this.cuentaDAO = new CuentaDAO();
        this.clienteDAO = new ClienteDAO();

        this.listaClientes = new ArrayList<>();
        this.listaCuentas = new ArrayList<>();

        vista.getBtnCrearCuenta().addActionListener(
                e -> crearCuenta());

        vista.getBtnCerrarCuenta().addActionListener(
                e -> cerrarCuenta());

        cargarClientes();
        cargarCuentas(0);

        vista.getCmbCliente().addActionListener(
                e -> filtrarCuentas());
    }

    private void cargarClientes() {

        try {

            listaClientes = clienteDAO.listar("");

            vista.cargarClientes(listaClientes);

        } catch (SQLException e) {

            vista.mostrarMensaje(
                    "Error al consultar clientes: " + e.getMessage());
        }
    }
    public void actualizarDatos() {
    cargarClientes();
    cargarCuentas(0);
}

    private void cargarCuentas(int idCliente) {

        try {

            listaCuentas = cuentaDAO.listar(idCliente);

            vista.mostrarCuentas(listaCuentas);

        } catch (SQLException e) {

            vista.mostrarMensaje(
                    "Error al consultar cuentas: " + e.getMessage());
        }
    }

    private void filtrarCuentas() {

        int indice = vista.getCmbCliente().getSelectedIndex();

        int idCliente = 0;

        if (indice > 0 && indice - 1 < listaClientes.size()) {

            Cliente cliente = listaClientes.get(indice - 1);

            idCliente = cliente.getIdCliente();
        }

        cargarCuentas(idCliente);
    }

    private void crearCuenta() {

        int indice = vista.getCmbCliente().getSelectedIndex();

        if (indice <= 0) {

            vista.mostrarMensaje(
                    "Seleccione un cliente para crear la cuenta.");

            return;
        }

        try {

            Cliente cliente = listaClientes.get(indice - 1);

            int idCuenta = cuentaDAO.crearCuenta(
                    cliente.getIdCliente());

            if (idCuenta > 0) {

                vista.mostrarMensaje(
                        "Cuenta creada correctamente. "
                        + "Código interno: " + idCuenta);

                cargarCuentas(cliente.getIdCliente());
            }

        } catch (SQLException e) {

            vista.mostrarMensaje(
                    "Error al crear cuenta: " + e.getMessage());
        }
    }

    private void cerrarCuenta() {

        int fila = vista.getTblCuentas().getSelectedRow();

        if (fila < 0 || fila >= listaCuentas.size()) {

            vista.mostrarMensaje(
                    "Seleccione una cuenta de la tabla.");

            return;
        }

        Cuenta cuenta = listaCuentas.get(fila);

        if (vista.confirmarCierre(
                "¿Desea cerrar la cuenta seleccionada?")) {

            try {

                int resultado = cuentaDAO.cerrarCuenta(
                        cuenta.getIdCuenta());

                if (resultado > 0) {

                    vista.mostrarMensaje(
                            "Cuenta cerrada correctamente.");

                } else {

                    vista.mostrarMensaje(
                            "No se puede cerrar la cuenta. "
                            + "Debe estar activa y tener saldo cero.");
                }

                cargarCuentas(obtenerIdClienteSeleccionado());

            } catch (SQLException e) {

                vista.mostrarMensaje(
                        "Error al cerrar cuenta: " + e.getMessage());
            }
        }
    }

    private int obtenerIdClienteSeleccionado() {

        int indice = vista.getCmbCliente().getSelectedIndex();

        if (indice > 0 && indice - 1 < listaClientes.size()) {

            return listaClientes.get(indice - 1).getIdCliente();
        }

        return 0;
    }
}
