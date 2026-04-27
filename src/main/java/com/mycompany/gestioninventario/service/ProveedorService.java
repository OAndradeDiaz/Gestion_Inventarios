package com.mycompany.gestioninventario.service;

import com.mycompany.gestioninventario.DAO.ProveedorDAO;
import com.mycompany.gestioninventario.model.entity.Proveedor;
import java.util.List;

/**
 * Servicio para operaciones de Proveedor
 */
public class ProveedorService {

    private final ProveedorDAO dao = new ProveedorDAO();

    /**
     * Crea un nuevo proveedor
     */
    public Proveedor crearProveedor(String nombre, String contacto, String telefono, String email) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del proveedor no puede estar vacío");
        }
        Proveedor proveedor = new Proveedor(nombre, contacto, telefono, email);
        return dao.create(proveedor);
    }

    /**
     * Obtiene un proveedor por ID
     */
    public Proveedor obtenerProveedor(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID de proveedor inválido");
        }
        return dao.findById(id);
    }

    /**
     * Obtiene todos los proveedores
     */
    public List<Proveedor> obtenerTodos() {
        return dao.findAll();
    }

    /**
     * Actualiza un proveedor
     */
    public Proveedor actualizarProveedor(Long id, String nombre, String contacto, String telefono, String email) {
        Proveedor proveedor = dao.findById(id);
        if (proveedor == null) {
            throw new IllegalArgumentException("Proveedor no encontrado con ID: " + id);
        }
        if (nombre != null && !nombre.trim().isEmpty()) {
            proveedor.setNombre(nombre);
        }
        if (contacto != null && !contacto.trim().isEmpty()) {
            proveedor.setContacto(contacto);
        }
        if (telefono != null && !telefono.trim().isEmpty()) {
            proveedor.setTelefono(telefono);
        }
        if (email != null && !email.trim().isEmpty()) {
            proveedor.setEmail(email);
        }
        return dao.update(proveedor);
    }

    /**
     * Elimina un proveedor
     */
    public boolean eliminarProveedor(Long id) {
        return dao.delete(id);
    }

    /**
     * Obtiene el total de proveedores
     */
    public long contarProveedores() {
        return dao.count();
    }
}
