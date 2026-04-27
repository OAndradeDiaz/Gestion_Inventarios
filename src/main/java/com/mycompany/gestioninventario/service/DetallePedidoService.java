package com.mycompany.gestioninventario.service;

import com.mycompany.gestioninventario.DAO.DetallePedidoDAO;
import com.mycompany.gestioninventario.DAO.PedidoDAO;
import com.mycompany.gestioninventario.DAO.ProductoDAO;
import com.mycompany.gestioninventario.model.entity.DetallePedido;
import com.mycompany.gestioninventario.model.entity.Pedido;
import com.mycompany.gestioninventario.model.entity.Producto;
import java.math.BigDecimal;
import java.util.List;

/**
 * Servicio para operaciones de DetallePedido con lógica de actualización de stock
 */
public class DetallePedidoService {

    private final DetallePedidoDAO dao = new DetallePedidoDAO();
    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final ProductoService productoService = new ProductoService();

    /**
     * Crea un nuevo detalle de pedido y disminuye automáticamente el stock
     */
    public DetallePedido crearDetalle(Long idPedido, Long idProducto, Integer cantidad) {
        if (cantidad == null || cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        }

        Pedido pedido = pedidoDAO.findById(idPedido);
        if (pedido == null) {
            throw new IllegalArgumentException("Pedido no encontrado con ID: " + idPedido);
        }

        Producto producto = productoDAO.findById(idProducto);
        if (producto == null) {
            throw new IllegalArgumentException("Producto no encontrado con ID: " + idProducto);
        }

        // Validar stock disponible
        if (producto.getStock() < cantidad) {
            throw new IllegalArgumentException("Stock insuficiente para el producto: " + producto.getNombre() +
                    ". Stock disponible: " + producto.getStock() + ", Solicitado: " + cantidad);
        }

        // Crear el detalle con el precio unitario actual del producto
        DetallePedido detalle = new DetallePedido(pedido, producto, cantidad, producto.getPrecio());
        DetallePedido created = dao.create(detalle);

        // Disminuir el stock automáticamente
        productoService.disminuirStock(idProducto, cantidad);

        return created;
    }

    /**
     * Obtiene un detalle por ID
     */
    public DetallePedido obtenerDetalle(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID de detalle inválido");
        }
        return dao.findById(id);
    }

    /**
     * Obtiene todos los detalles
     */
    public List<DetallePedido> obtenerTodos() {
        return dao.findAll();
    }

    /**
     * Obtiene detalles de un pedido específico
     */
    public List<DetallePedido> obtenerDetallesPorPedido(Long idPedido) {
        return dao.findByPedido(idPedido);
    }

    /**
     * Obtiene detalles por producto
     */
    public List<DetallePedido> obtenerDetallesPorProducto(Long idProducto) {
        return dao.findByProducto(idProducto);
    }

    /**
     * Actualiza un detalle de pedido
     */
    public DetallePedido actualizarDetalle(Long id, Integer cantidad) {
        DetallePedido detalle = dao.findById(id);
        if (detalle == null) {
            throw new IllegalArgumentException("Detalle no encontrado con ID: " + id);
        }

        if (cantidad != null && cantidad > 0) {
            detalle.setCantidad(cantidad);
            return dao.update(detalle);
        }

        return detalle;
    }

    /**
     * Elimina un detalle de pedido y restaura el stock
     */
    public boolean eliminarDetalle(Long id) {
        DetallePedido detalle = dao.findById(id);
        if (detalle != null) {
            // Restaurar el stock al eliminar
            Producto producto = detalle.getProducto();
            Integer nuevoStock = producto.getStock() + detalle.getCantidad();
            productoService.actualizarStock(producto.getIdProducto(), nuevoStock);

            return dao.delete(id);
        }
        return false;
    }

    /**
     * Calcula el total de un pedido
     */
    public BigDecimal calcularTotalPedido(Long idPedido) {
        List<DetallePedido> detalles = obtenerDetallesPorPedido(idPedido);
        BigDecimal total = BigDecimal.ZERO;
        for (DetallePedido detalle : detalles) {
            total = total.add(detalle.getSubtotal());
        }
        return total;
    }

    /**
     * Obtiene el total de detalles
     */
    public long contarDetalles() {
        return dao.count();
    }
}
