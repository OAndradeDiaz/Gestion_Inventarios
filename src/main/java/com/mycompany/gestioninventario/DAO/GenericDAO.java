package com.mycompany.gestioninventario.DAO;

import com.mycompany.gestioninventario.util.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.util.List;

/**
 * DAO genérico para operaciones CRUD comunes
 */
public abstract class GenericDAO<T, ID> {

    private final Class<T> entityClass;

    public GenericDAO(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    /**
     * Crea una nueva entidad en la base de datos
     */
    public T create(T entity) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(entity);
            em.getTransaction().commit();
            return entity;
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error al crear: " + ex.getMessage(), ex);
        } finally {
            em.close();
        }
    }

    /**
     * Obtiene una entidad por su ID
     */
    public T findById(ID id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.find(entityClass, id);
        } finally {
            em.close();
        }
    }

    /**
     * Obtiene todas las entidades
     */
    public List<T> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Query query = em.createQuery("SELECT e FROM " + entityClass.getSimpleName() + " e");
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Actualiza una entidad existente
     */
    public T update(T entity) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            T merged = em.merge(entity);
            em.getTransaction().commit();
            return merged;
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error al actualizar: " + ex.getMessage(), ex);
        } finally {
            em.close();
        }
    }

    /**
     * Elimina una entidad por su ID
     */
    public boolean delete(ID id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            T entity = em.find(entityClass, id);
            if (entity != null) {
                em.getTransaction().begin();
                em.remove(entity);
                em.getTransaction().commit();
                return true;
            }
            return false;
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Error al eliminar: " + ex.getMessage(), ex);
        } finally {
            em.close();
        }
    }

    /**
     * Cuenta el número total de entidades
     */
    public long count() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Query query = em.createQuery("SELECT COUNT(e) FROM " + entityClass.getSimpleName() + " e");
            return (Long) query.getSingleResult();
        } finally {
            em.close();
        }
    }
}
