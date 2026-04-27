package com.mycompany.gestioninventario.DAO;

import com.mycompany.gestioninventario.model.entity.Cliente;

/**
 * DAO para la entidad Cliente
 */
public class ClienteDAO extends GenericDAO<Cliente, Long> {

    public ClienteDAO() {
        super(Cliente.class);
    }
}
