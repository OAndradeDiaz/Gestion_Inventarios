# Plantilla de Arquitectura Backend - Quick Reference

## 🎯 Estructura Rápida

**3 Capas: Controller → Service → DAO → Entity**

---

## 1️⃣ CREAR ENTIDAD JPA

**Ubicación:** `model/entity/MiEntidad.java`

```java
package com.mycompany.gestioninventario.model.entity;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "mi_entidad")
public class MiEntidad implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_mi_entidad")
    private Long idMiEntidad;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    // Relaciones
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_padre", nullable = false)
    private OtraEntidad otraEntidad;

    // Constructores
    public MiEntidad() {}
    
    public MiEntidad(String nombre, String descripcion, OtraEntidad otraEntidad) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.otraEntidad = otraEntidad;
    }

    // Getters y Setters
    public Long getIdMiEntidad() { return idMiEntidad; }
    public void setIdMiEntidad(Long idMiEntidad) { this.idMiEntidad = idMiEntidad; }
    
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    
    public OtraEntidad getOtraEntidad() { return otraEntidad; }
    public void setOtraEntidad(OtraEntidad otraEntidad) { this.otraEntidad = otraEntidad; }
}
```

---

## 2️⃣ CREAR DAO ESPECÍFICO

**Ubicación:** `DAO/MiEntidadDAO.java`

```java
package com.mycompany.gestioninventario.DAO;

import com.mycompany.gestioninventario.model.entity.MiEntidad;
import com.mycompany.gestioninventario.util.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.util.List;

public class MiEntidadDAO extends GenericDAO<MiEntidad, Long> {

    public MiEntidadDAO() {
        super(MiEntidad.class);
    }

    /**
     * Consulta personalizada: buscar por nombre
     */
    public List<MiEntidad> findByNombre(String nombre) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Query query = em.createQuery("SELECT m FROM MiEntidad m WHERE m.nombre LIKE :nombre");
            query.setParameter("nombre", "%" + nombre + "%");
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Consulta personalizada: buscar por relación
     */
    public List<MiEntidad> findByOtraEntidad(Long idOtraEntidad) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Query query = em.createQuery("SELECT m FROM MiEntidad m WHERE m.otraEntidad.id = :idOtraEntidad");
            query.setParameter("idOtraEntidad", idOtraEntidad);
            return query.getResultList();
        } finally {
            em.close();
        }
    }
}
```

---

## 3️⃣ CREAR SERVICE

**Ubicación:** `service/MiEntidadService.java`

```java
package com.mycompany.gestioninventario.service;

import com.mycompany.gestioninventario.DAO.MiEntidadDAO;
import com.mycompany.gestioninventario.DAO.OtraEntidadDAO;
import com.mycompany.gestioninventario.model.entity.MiEntidad;
import com.mycompany.gestioninventario.model.entity.OtraEntidad;
import java.util.List;

public class MiEntidadService {

    private final MiEntidadDAO dao = new MiEntidadDAO();
    private final OtraEntidadDAO otraDAO = new OtraEntidadDAO();

    /**
     * Crear nueva entidad con validaciones
     */
    public MiEntidad crear(String nombre, String descripcion, Long idOtraEntidad) {
        // Validaciones
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        
        // Validar relación
        OtraEntidad otra = otraDAO.findById(idOtraEntidad);
        if (otra == null) {
            throw new IllegalArgumentException("OtraEntidad no encontrada con ID: " + idOtraEntidad);
        }

        // Crear y persistir
        MiEntidad entidad = new MiEntidad(nombre, descripcion, otra);
        return dao.create(entidad);
    }

    /**
     * Obtener por ID
     */
    public MiEntidad obtenerPorId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID inválido");
        }
        return dao.findById(id);
    }

    /**
     * Obtener todas
     */
    public List<MiEntidad> obtenerTodas() {
        return dao.findAll();
    }

    /**
     * Búsqueda por nombre
     */
    public List<MiEntidad> buscarPorNombre(String nombre) {
        return dao.findByNombre(nombre);
    }

    /**
     * Buscar por relación
     */
    public List<MiEntidad> obtenerPorOtraEntidad(Long idOtraEntidad) {
        return dao.findByOtraEntidad(idOtraEntidad);
    }

    /**
     * Actualizar entidad
     */
    public MiEntidad actualizar(Long id, String nombre, String descripcion) {
        MiEntidad entidad = dao.findById(id);
        if (entidad == null) {
            throw new IllegalArgumentException("Entidad no encontrada");
        }
        
        entidad.setNombre(nombre);
        entidad.setDescripcion(descripcion);
        return dao.update(entidad);
    }

    /**
     * Eliminar por ID
     */
    public void eliminar(Long id) {
        dao.delete(id);
    }
}
```

---

## 4️⃣ CREAR CONTROLLER REST

**Ubicación:** `controller/MiEntidadController.java`

```java
package com.mycompany.gestioninventario.controller;

import com.mycompany.gestioninventario.model.entity.MiEntidad;
import com.mycompany.gestioninventario.service.MiEntidadService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/mi-entidad")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MiEntidadController {

    private final MiEntidadService service = new MiEntidadService();

    /**
     * GET /mi-entidad
     * Obtener todas las entidades
     */
    @GET
    public Response obtenerTodas() {
        try {
            List<MiEntidad> entidades = service.obtenerTodas();
            return Response.ok(entidades).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    /**
     * GET /mi-entidad/{id}
     * Obtener por ID
     */
    @GET
    @Path("{id}")
    public Response obtenerPorId(@PathParam("id") Long id) {
        try {
            MiEntidad entidad = service.obtenerPorId(id);
            if (entidad == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("Entidad no encontrada").build();
            }
            return Response.ok(entidad).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    /**
     * GET /mi-entidad/buscar/nombre
     * Buscar por nombre
     */
    @GET
    @Path("buscar/nombre")
    public Response buscarPorNombre(@QueryParam("q") String nombre) {
        try {
            List<MiEntidad> entidades = service.buscarPorNombre(nombre);
            return Response.ok(entidades).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    /**
     * GET /mi-entidad/otra-entidad/{idOtraEntidad}
     * Obtener por relación
     */
    @GET
    @Path("otra-entidad/{idOtraEntidad}")
    public Response obtenerPorOtraEntidad(@PathParam("idOtraEntidad") Long idOtraEntidad) {
        try {
            List<MiEntidad> entidades = service.obtenerPorOtraEntidad(idOtraEntidad);
            return Response.ok(entidades).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    /**
     * POST /mi-entidad
     * Crear nueva entidad
     */
    @POST
    public Response crear(MiEntidad entidad) {
        try {
            MiEntidad creada = service.crear(
                    entidad.getNombre(),
                    entidad.getDescripcion(),
                    entidad.getOtraEntidad().getIdOtraEntidad()
            );
            return Response.status(Response.Status.CREATED)
                    .entity(creada).build();
        } catch (IllegalArgumentException ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Validación: " + ex.getMessage()).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    /**
     * PUT /mi-entidad/{id}
     * Actualizar entidad
     */
    @PUT
    @Path("{id}")
    public Response actualizar(@PathParam("id") Long id, MiEntidad entidad) {
        try {
            MiEntidad actualizada = service.actualizar(
                    id,
                    entidad.getNombre(),
                    entidad.getDescripcion()
            );
            return Response.ok(actualizada).build();
        } catch (IllegalArgumentException ex) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Error: " + ex.getMessage()).build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }

    /**
     * DELETE /mi-entidad/{id}
     * Eliminar entidad
     */
    @DELETE
    @Path("{id}")
    public Response eliminar(@PathParam("id") Long id) {
        try {
            service.eliminar(id);
            return Response.noContent().build();
        } catch (Exception ex) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error: " + ex.getMessage()).build();
        }
    }
}
```

---

## 5️⃣ REGISTRAR CONTROLLER EN JakartaRestConfiguration

**Ubicación:** `JakartaRestConfiguration.java`

```java
private void addRestResourceClasses(Set<Class<?>> resources) {
    resources.add(com.mycompany.gestioninventario.controller.MiEntidadController.class);
    // ... otros controllers ...
}
```

---

## 6️⃣ REGISTRAR ENTIDAD EN persistence.xml

**Ubicación:** `src/main/resources/META-INF/persistence.xml`

```xml
<persistence-unit name="gestioninventarioPU" transaction-type="RESOURCE_LOCAL">
    <!-- ... -->
    <class>com.mycompany.gestioninventario.model.entity.MiEntidad</class>
    <!-- ... -->
</persistence-unit>
```

---

## 📍 Endpoints Generados

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/mi-entidad` | Obtener todas |
| GET | `/mi-entidad/{id}` | Obtener por ID |
| GET | `/mi-entidad/buscar/nombre?q=termino` | Buscar por nombre |
| GET | `/mi-entidad/otra-entidad/{idOtraEntidad}` | Filtrar por relación |
| POST | `/mi-entidad` | Crear nueva |
| PUT | `/mi-entidad/{id}` | Actualizar |
| DELETE | `/mi-entidad/{id}` | Eliminar |

---

## ✅ Checklist de Implementación

- [ ] Crear entidad JPA con `@Entity`, `@Table`, `@Id`, `@Column`
- [ ] Extender `GenericDAO<MiEntidad, Long>`
- [ ] Crear consultas personalizadas en DAO
- [ ] Crear Service con validaciones
- [ ] Crear Controller REST con endpoints CRUD
- [ ] Registrar Controller en `JakartaRestConfiguration`
- [ ] Registrar Entidad en `persistence.xml`
- [ ] Actualizar `pom.xml` si hay nuevas dependencias
- [ ] Probar endpoints con cliente REST (Postman, Insomnia)

---

## 🔄 Flujo de Transacción

```
1. Controller recibe petición → ParseaJSON a entidad
2. Service valida datos → Llama DAO
3. DAO abre EntityManager → Inicia transacción
4. DAO persiste/actualiza/elimina
5. DAO confirma transacción (commit)
6. DAO cierra EntityManager
7. Service retorna resultado
8. Controller serializa a JSON → HTTP response
```

---

## 🚫 Errores Comunes

| Error | Causa | Solución |
|-------|-------|----------|
| `EntityNotFoundException` | Entidad no encontrada por ID | Verificar ID existe antes de operación |
| `Detached entity passed to persist` | EntityManager cerrado | No reutilizar objetos entre contextos |
| `Duplicate entry` | Insertar ID existente | Usar `@GeneratedValue` en ID |
| `Foreign key constraint fails` | Relación no existe | Validar existencia de entidad relacionada |
| `No EntityManager provided` | `JpaUtil.getEntityManager()` retorna null | Verificar `persistence.xml` válido |
| `LazyInitializationException` | Accesar relación lazy sin EM activo | Usar `FetchType.EAGER` o cargar dentro transacción |

---

## 💾 Guardar en Proyecto

**Copiar esta plantilla a:** `templates/ARQUITECTURA_PLANTILLA.md`

Para nuevo proyecto:
1. Renombrar `MiEntidad` → tu entidad
2. Renombrar `OtraEntidad` → entidades relacionadas
3. Ajustar propiedades y relaciones
4. Copiar y adaptar Controllers, Services, DAOs
5. ¡Listo para usar!

---

**Actualizado:** Abril 2026
