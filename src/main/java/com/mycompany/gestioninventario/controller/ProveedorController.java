package com.mycompany.gestioninventario.controller;

import com.mycompany.gestioninventario.model.entity.Proveedor;
import com.mycompany.gestioninventario.service.ProveedorService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

/**
 * Controlador REST para operaciones con Proveedores
 */
@Path("/proveedores")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProveedorController {

    private final ProveedorService service = new ProveedorService();

    @GET
    public Response obtenerTodos() {
        try {
            List<Proveedor> proveedores = service.obtenerTodos();
            return Response.ok(proveedores).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al obtener proveedores: " + ex.getMessage()).build();
        }
    }

    @GET
    @Path("{id}")
    public Response obtenerPorId(@PathParam("id") Long id) {
        try {
            Proveedor proveedor = service.obtenerProveedor(id);
            if (proveedor == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("Proveedor no encontrado").build();
            }
            return Response.ok(proveedor).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    @POST
    public Response crear(Proveedor proveedor) {
        try {
            Proveedor created = service.crearProveedor(
                    proveedor.getNombre(),
                    proveedor.getContacto(),
                    proveedor.getTelefono(),
                    proveedor.getEmail()
            );
            return Response.status(Response.Status.CREATED).entity(created).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Error al crear proveedor: " + ex.getMessage()).build();
        }
    }

    @PUT
    @Path("{id}")
    public Response actualizar(@PathParam("id") Long id, Proveedor proveedor) {
        try {
            Proveedor updated = service.actualizarProveedor(
                    id,
                    proveedor.getNombre(),
                    proveedor.getContacto(),
                    proveedor.getTelefono(),
                    proveedor.getEmail()
            );
            return Response.ok(updated).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Error al actualizar: " + ex.getMessage()).build();
        }
    }

    @DELETE
    @Path("{id}")
    public Response eliminar(@PathParam("id") Long id) {
        try {
            boolean deleted = service.eliminarProveedor(id);
            if (deleted) {
                return Response.noContent().build();
            } else {
                return Response.status(Response.Status.NOT_FOUND).build();
            }
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al eliminar: " + ex.getMessage()).build();
        }
    }
}
