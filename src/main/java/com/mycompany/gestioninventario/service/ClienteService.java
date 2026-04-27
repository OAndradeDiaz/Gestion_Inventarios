package com.mycompany.gestioninventario.service;

import com.mycompany.gestioninventario.DAO.ClienteDAO;
import com.mycompany.gestioninventario.model.entity.Cliente;
import java.util.List;

/**
 * Servicio para operaciones de Cliente
 */
public class ClienteService {

    private final ClienteDAO dao = new ClienteDAO();

    /**
     * Crea un nuevo cliente
     */
    public Cliente crearCliente(String nombre, String direccion, String telefono, String email) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacío");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("El email del cliente no puede estar vacío");
        }

        Cliente cliente = new Cliente(nombre, direccion, telefono, email);
        return dao.create(cliente);
    }

    /**
     * Obtiene un cliente por ID
     */
    public Cliente obtenerCliente(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID de cliente inválido");
        }
        return dao.findById(id);
    }

    /**
     * Obtiene todos los clientes
     */
    public List<Cliente> obtenerTodos() {
        return dao.findAll();
    }

    /**
     * Actualiza un cliente
     */
    public Cliente actualizarCliente(Long id, String nombre, String direccion, String telefono, String email) {
        Cliente cliente = dao.findById(id);
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente no encontrado con ID: " + id);
        }

        if (nombre != null && !nombre.trim().isEmpty()) {
            cliente.setNombre(nombre);
        }
        if (direccion != null && !direccion.trim().isEmpty()) {
            cliente.setDireccion(direccion);
        }
        if (telefono != null && !telefono.trim().isEmpty()) {
            cliente.setTelefono(telefono);
        }
        if (email != null && !email.trim().isEmpty()) {
            cliente.setEmail(email);
        }

        return dao.update(cliente);
    }

    /**
     * Elimina un cliente
     */
    public boolean eliminarCliente(Long id) {
        return dao.delete(id);
    }

    /**
     * Obtiene el total de clientes
     */
    public long contarClientes() {
        return dao.count();
    }
}
