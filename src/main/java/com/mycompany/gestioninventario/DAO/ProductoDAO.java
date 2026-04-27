package com.mycompany.gestioninventario.DAO;

import com.mycompany.gestioninventario.model.entity.Producto;
import com.mycompany.gestioninventario.util.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.util.List;

/**
 * DAO para la entidad Producto
 */
public class ProductoDAO extends GenericDAO<Producto, Long> {

    public ProductoDAO() {
        super(Producto.class);
    }

    /**
     * Obtiene productos por proveedor
     */
    public List<Producto> findByProveedor(Long idProveedor) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Query query = em.createQuery("SELECT p FROM Producto p WHERE p.proveedor.idProveedor = :idProveedor");
            query.setParameter("idProveedor", idProveedor);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Obtiene productos con bajo stock
     */
    public List<Producto> findLowStock(Integer minStock) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Query query = em.createQuery("SELECT p FROM Producto p WHERE p.stock <= :minStock");
            query.setParameter("minStock", minStock);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Actualiza el stock de un producto
     */
    public void updateStock(Long idProducto, Integer nuevoStock) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Producto producto = em.find(Producto.class, idProducto);
            if (producto != null) {
                producto.setStock(nuevoStock);
                em.merge(producto);
            }
            em.getTransaction().commit();
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error al actualizar stock: " + ex.getMessage(), ex);
        } finally {
            em.close();
        }
    }

    /**
     * Disminuye el stock de un producto
     */
    public void decreaseStock(Long idProducto, Integer cantidad) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Producto producto = em.find(Producto.class, idProducto);
            if (producto != null) {
                int nuevoStock = producto.getStock() - cantidad;
                if (nuevoStock < 0) {
                    throw new RuntimeException("Stock insuficiente para el producto: " + producto.getNombre());
                }
                producto.setStock(nuevoStock);
                em.merge(producto);
            }
            em.getTransaction().commit();
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error al disminuir stock: " + ex.getMessage(), ex);
        } finally {
            em.close();
        }
    }
}
