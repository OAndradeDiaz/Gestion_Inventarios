package com.mycompany.gestioninventario.service;

import com.mycompany.gestioninventario.DAO.ProductoDAO;
import com.mycompany.gestioninventario.DAO.ProveedorDAO;
import com.mycompany.gestioninventario.model.entity.Producto;
import com.mycompany.gestioninventario.model.entity.Proveedor;
import java.math.BigDecimal;
import java.util.List;

/**
 * Servicio para operaciones de Producto
 */
public class ProductoService {

    private final ProductoDAO dao = new ProductoDAO();
    private final ProveedorDAO proveedorDAO = new ProveedorDAO();

    /**
     * Crea un nuevo producto
     */
    public Producto crearProducto(String nombre, String descripcion, BigDecimal precio, Integer stock, Long idProveedor) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto no puede estar vacío");
        }
        if (precio == null || precio.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a 0");
        }
        if (stock == null || stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }

        Proveedor proveedor = proveedorDAO.findById(idProveedor);
        if (proveedor == null) {
            throw new IllegalArgumentException("Proveedor no encontrado con ID: " + idProveedor);
        }

        Producto producto = new Producto(nombre, descripcion, precio, stock, proveedor);
        return dao.create(producto);
    }

    /**
     * Obtiene un producto por ID
     */
    public Producto obtenerProducto(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID de producto inválido");
        }
        return dao.findById(id);
    }

    /**
     * Obtiene todos los productos
     */
    public List<Producto> obtenerTodos() {
        return dao.findAll();
    }

    /**
     * Obtiene productos por proveedor
     */
    public List<Producto> obtenerProductosPorProveedor(Long idProveedor) {
        return dao.findByProveedor(idProveedor);
    }

    /**
     * Obtiene productos con bajo stock
     */
    public List<Producto> obtenerProductosBajoStock(Integer minStock) {
        return dao.findLowStock(minStock);
    }

    /**
     * Actualiza un producto
     */
    public Producto actualizarProducto(Long id, String nombre, String descripcion, BigDecimal precio, Integer stock, Long idProveedor) {
        Producto producto = dao.findById(id);
        if (producto == null) {
            throw new IllegalArgumentException("Producto no encontrado con ID: " + id);
        }

        if (nombre != null && !nombre.trim().isEmpty()) {
            producto.setNombre(nombre);
        }
        if (descripcion != null && !descripcion.trim().isEmpty()) {
            producto.setDescripcion(descripcion);
        }
        if (precio != null && precio.compareTo(BigDecimal.ZERO) > 0) {
            producto.setPrecio(precio);
        }
        if (stock != null && stock >= 0) {
            producto.setStock(stock);
        }
        if (idProveedor != null) {
            Proveedor proveedor = proveedorDAO.findById(idProveedor);
            if (proveedor != null) {
                producto.setProveedor(proveedor);
            }
        }

        return dao.update(producto);
    }

    /**
     * Elimina un producto
     */
    public boolean eliminarProducto(Long id) {
        return dao.delete(id);
    }

    /**
     * Disminuye el stock de un producto
     */
    public void disminuirStock(Long idProducto, Integer cantidad) {
        if (cantidad == null || cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        }
        dao.decreaseStock(idProducto, cantidad);
    }

    /**
     * Actualiza el stock de un producto
     */
    public void actualizarStock(Long idProducto, Integer nuevoStock) {
        if (nuevoStock == null || nuevoStock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
        dao.updateStock(idProducto, nuevoStock);
    }

    /**
     * Obtiene el total de productos
     */
    public long contarProductos() {
        return dao.count();
    }
}
