package com.mycompany.gestioninventario;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import java.util.Set;

/**
 * Configuración de la aplicación REST usando Jakarta EE
 */
@ApplicationPath("/")
public class JakartaRestConfiguration extends Application {

    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> resources = new java.util.HashSet<>();
        addRestResourceClasses(resources);
        return resources;
    }

    private void addRestResourceClasses(Set<Class<?>> resources) {
        resources.add(com.mycompany.gestioninventario.controller.ClienteController.class);
        resources.add(com.mycompany.gestioninventario.controller.DetallePedidoController.class);
        resources.add(com.mycompany.gestioninventario.controller.HistorialEntregaController.class);
        resources.add(com.mycompany.gestioninventario.controller.PedidoController.class);
        resources.add(com.mycompany.gestioninventario.controller.ProductoController.class);
        resources.add(com.mycompany.gestioninventario.controller.ProveedorController.class);
    }
}
