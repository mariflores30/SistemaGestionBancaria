/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;
import dao.ClienteDAO;
import modelo.Cliente;
import vista.PanelClientes;

import java.sql.SQLException;
import java.util.ArrayList;
/**
 *
 * @author maria
 */

public class ControladorCliente {

    private final PanelClientes vista;
    private final ClienteDAO clienteDAO;
    private ArrayList<Cliente> listaClientes;

    public ControladorCliente(PanelClientes vista) {

        this.vista = vista;
        this.clienteDAO = new ClienteDAO();
        this.listaClientes = new ArrayList<>();

        vista.getBtnRegistrar().addActionListener(
                e -> registrar());

        vista.getBtnModificar().addActionListener(
                e -> modificar());

        vista.getBtnEliminar().addActionListener(
                e -> eliminar());

        vista.getBtnBuscar().addActionListener(
                e -> buscar());

        vista.getBtnLimpiar().addActionListener(
                e -> limpiar());

        cargarClientes("");
    }
    private void cargarClientes(String texto) {
        try {
            listaClientes = clienteDAO.listar(texto);
            vista.mostrarClientes(listaClientes);

        } catch (SQLException e) {

            vista.mostrarMensaje(
                    "Error al consultar clientes: " + e.getMessage());
        }
    }

    private void registrar() {

        if (!validarCampos()) {
            return;
        }

        try {

            String identificacion =
                    vista.getTxtIdentificacion().getText().trim();

            if (clienteDAO.existeIdentificacion(identificacion, 0)) {

                vista.mostrarMensaje(
                        "La identificación ya está registrada.");

                return;
            }

            Cliente cliente = obtenerCliente();

            int resultado = clienteDAO.insertar(cliente);

            if (resultado > 0) {

                vista.mostrarMensaje(
                        "Cliente registrado correctamente.");

                vista.limpiarCampos();

                cargarClientes("");
            }

        } catch (SQLException e) {

            vista.mostrarMensaje(
                    "Error al registrar cliente: " + e.getMessage());
        }
    }

    private void modificar() {

        Cliente seleccionado = obtenerClienteSeleccionado();

        if (seleccionado == null) {

            vista.mostrarMensaje(
                    "Seleccione un cliente de la tabla.");

            return;
        }

        if (!validarCampos()) {
            return;
        }

        try {

            String identificacion =
                    vista.getTxtIdentificacion().getText().trim();

            if (clienteDAO.existeIdentificacion(
                    identificacion, seleccionado.getIdCliente())) {

                vista.mostrarMensaje(
                        "La identificación ya pertenece a otro cliente.");

                return;
            }

            Cliente cliente = new Cliente(
                    seleccionado.getIdCliente(),
                    identificacion,
                    vista.getTxtNombre().getText().trim(),
                    vista.getTxtTelefono().getText().trim(),
                    vista.getTxtCorreo().getText().trim()
            );

            int resultado = clienteDAO.actualizar(cliente);

            if (resultado > 0) {

                vista.mostrarMensaje(
                        "Cliente actualizado correctamente.");

                vista.limpiarCampos();

                cargarClientes("");
            }

        } catch (SQLException e) {

            vista.mostrarMensaje(
                    "Error al modificar cliente: " + e.getMessage());
        }
    }

    private void eliminar() {

        Cliente seleccionado = obtenerClienteSeleccionado();

        if (seleccionado == null) {

            vista.mostrarMensaje(
                    "Seleccione un cliente de la tabla.");

            return;
        }

        try {

            if (clienteDAO.tieneCuentas(
                    seleccionado.getIdCliente())) {

                vista.mostrarMensaje(
                        "No se puede eliminar un cliente "
                        + "que tiene cuentas asociadas.");

                return;
            }

            if (vista.confirmarEliminacion(
                    "¿Desea eliminar este cliente?")) {

                int resultado = clienteDAO.eliminar(
                        seleccionado.getIdCliente());

                if (resultado > 0) {

                    vista.mostrarMensaje(
                            "Cliente eliminado correctamente.");

                    vista.limpiarCampos();

                    cargarClientes("");
                }
            }

        } catch (SQLException e) {

            vista.mostrarMensaje(
                    "Error al eliminar cliente: " + e.getMessage());
        }
    }

    private void buscar() {

        vista.limpiarFormulario();

        String texto =
                vista.getTxtBuscar().getText().trim();

        cargarClientes(texto);
    }

    private Cliente obtenerClienteSeleccionado() {

        int fila = vista.getTblClientes().getSelectedRow();

        if (fila >= 0 && fila < listaClientes.size()) {

            return listaClientes.get(fila);
        }

        return null;
    }

    private boolean validarCampos() {

    String identificacion =
            vista.getTxtIdentificacion().getText().trim();

    String nombre =
            vista.getTxtNombre().getText().trim();

    String telefono =
            vista.getTxtTelefono().getText().trim();

    String correo =
            vista.getTxtCorreo().getText().trim();

    if (identificacion.equals("")
            || nombre.equals("")
            || telefono.equals("")
            || correo.equals("")) {

        vista.mostrarMensaje(
                "Todos los campos son obligatorios.");

        return false;
    }

    if (!correo.contains("@")
            || !correo.contains(".")
            || correo.contains(" ")) {

        vista.mostrarMensaje(
                "Ingrese un correo electrónico válido.");

        return false;
    }

    return true;
}

    private Cliente obtenerCliente() {

        return new Cliente(
                vista.getTxtIdentificacion().getText().trim(),
                vista.getTxtNombre().getText().trim(),
                vista.getTxtTelefono().getText().trim(),
                vista.getTxtCorreo().getText().trim()
        );
    }

    private void limpiar() {

        vista.limpiarCampos();

        cargarClientes("");
    }
}
