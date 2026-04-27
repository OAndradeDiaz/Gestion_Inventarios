package com.mycompany.gestioninventario.controller;

import com.mycompany.gestioninventario.model.entity.Producto;
import com.mycompany.gestioninventario.service.ProductoService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.math.BigDecimal;
import java.util.List;

/**
 * Controlador REST para operaciones con Productos
 */
@Path("/productos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductoController {

    private final ProductoService service = new ProductoService();

    @GET
    public Response obtenerTodos() {
        try {
            List<Producto> productos = service.obtenerTodos();
            return Response.ok(productos).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al obtener productos: " + ex.getMessage()).build();
        }
    }

    @GET
    @Path("{id}")
    public Response obtenerPorId(@PathParam("id") Long id) {
        try {
            Producto producto = service.obtenerProducto(id);
            if (producto == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("Producto no encontrado").build();
            }
            return Response.ok(producto).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    @GET
    @Path("proveedor/{idProveedor}")
    public Response obtenerPorProveedor(@PathParam("idProveedor") Long idProveedor) {
        try {
            List<Producto> productos = service.obtenerProductosPorProveedor(idProveedor);
            return Response.ok(productos).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    @GET
    @Path("bajo-stock/{minStock}")
    public Response obtenerBajoStock(@PathParam("minStock") Integer minStock) {
        try {
            List<Producto> productos = service.obtenerProductosBajoStock(minStock);
            return Response.ok(productos).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    @POST
    public Response crear(Producto producto) {
        try {
            Producto created = service.crearProducto(
                    producto.getNombre(),
                    producto.getDescripcion(),
                    producto.getPrecio(),
                    producto.getStock(),
                    producto.getProveedor().getIdProveedor()
            );
            return Response.status(Response.Status.CREATED).entity(created).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Error al crear producto: " + ex.getMessage()).build();
        }
    }

    @PUT
    @Path("{id}")
    public Response actualizar(@PathParam("id") Long id, Producto producto) {
        try {
            Producto updated = service.actualizarProducto(
                    id,
                    producto.getNombre(),
                    producto.getDescripcion(),
                    producto.getPrecio(),
                    producto.getStock(),
                    producto.getProveedor() != null ? producto.getProveedor().getIdProveedor() : null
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
            boolean deleted = service.eliminarProducto(id);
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
