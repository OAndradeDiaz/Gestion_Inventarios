package com.mycompany.gestioninventario.DAO;

import com.mycompany.gestioninventario.model.entity.Proveedor;

/**
 * DAO para la entidad Proveedor
 */
public class ProveedorDAO extends GenericDAO<Proveedor, Long> {

    public ProveedorDAO() {
        super(Proveedor.class);
    }
}
