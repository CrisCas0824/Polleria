package com.brasaschicken.controller;

import static com.brasaschicken.core.SesionHelper.*;
import com.brasaschicken.core.SesionHelper;
import com.brasaschicken.service.CatalogoService;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * Controlador REST del Modulo 2: Catalogo, Inventario (consulta) y Promociones.
 *
 * @author smt2d
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class CatalogoController {

    private final CatalogoService service;

    public CatalogoController(CatalogoService service) {
        this.service = service;
    }

    private boolean esAdminOGerente(HttpSession session) {
        return SesionHelper.esAdminOGerente(session);
    }

    private ResponseEntity<?> denegado(String msg) {
        return SesionHelper.denegado(msg);
    }

    @GetMapping("/sedes")
    public List<Map<String, Object>> sedes() {
        return service.listarSedes();
    }

    // ===== CATEGORIAS =====
    @GetMapping("/categorias")
    public List<Map<String, Object>> categorias(@RequestParam(defaultValue = "false") boolean soloActivas) {
        return service.listarCategorias(soloActivas);
    }

    @PostMapping("/categorias")
    public ResponseEntity<?> crearCategoria(@RequestBody Map<String, Object> body, HttpSession session) {
        if (!esAdminOGerente(session)) return denegado("Solo el Administrador o Gerente puede crear categorias.");
        try {
            service.crearCategoria((String) body.get("nombre"));
            return ResponseEntity.ok(Map.of("ok", "Categoria creada correctamente."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/categorias/{id}")
    public ResponseEntity<?> actualizarCategoria(@PathVariable int id, @RequestBody Map<String, Object> body, HttpSession session) {
        if (!esAdminOGerente(session)) return denegado("Solo el Administrador o Gerente puede editar categorias.");
        try {
            Boolean estado = body.get("estado") != null ? Boolean.valueOf(body.get("estado").toString()) : null;
            service.actualizarCategoria(id, (String) body.get("nombre"), estado);
            return ResponseEntity.ok(Map.of("ok", "Categoria actualizada correctamente."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/categorias/{id}/estado")
    public ResponseEntity<?> estadoCategoria(@PathVariable int id, @RequestBody Map<String, Object> body, HttpSession session) {
        if (!esAdminOGerente(session)) return denegado("Solo el Administrador o Gerente puede cambiar el estado de categorias.");
        boolean estado = Boolean.TRUE.equals(body.get("estado"));
        service.cambiarEstadoCategoria(id, estado);
        return ResponseEntity.ok(Map.of("ok", "Estado de categoria actualizado."));
    }

    // ===== PRODUCTOS =====
    @GetMapping("/productos")
    public List<Map<String, Object>> catalogoCliente(
            @RequestParam(defaultValue = "1") int idSede,
            @RequestParam(required = false) Integer idCategoria,
            @RequestParam(required = false) String buscar) {
        return service.listarCatalogoCliente(idSede, idCategoria, buscar);
    }

    @GetMapping("/productos/admin")
    public ResponseEntity<?> productosAdmin(HttpSession session) {
        if (!esAdminOGerente(session)) return denegado("Solo el Administrador o Gerente puede consultar la gestion de productos.");
        return ResponseEntity.ok(service.listarProductosAdmin());
    }

    @PostMapping("/productos")
    public ResponseEntity<?> crearProducto(@RequestBody Map<String, Object> body, HttpSession session) {
        if (!esAdminOGerente(session)) {
            return denegado("Solo el Administrador o Gerente puede crear productos.");
        }
        try {
            int stockMin = body.get("stockMinimo") != null ? ((Number) body.get("stockMinimo")).intValue() : 5;
            service.crearProducto(
                    ((Number) body.get("idCategoria")).intValue(),
                    (String) body.get("nombre"),
                    (String) body.get("descripcion"),
                    new BigDecimal(body.get("precio").toString()),
                    (String) body.get("imagen"),
                    stockMin
            );
            return ResponseEntity.ok(Map.of("ok", "Producto registrado correctamente."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/productos/{id}")
    public ResponseEntity<?> actualizarProducto(@PathVariable int id, @RequestBody Map<String, Object> body, HttpSession session) {
        if (!esAdminOGerente(session)) return denegado("Solo el Administrador o Gerente puede editar productos.");
        try {
            Integer stockMin = body.get("stockMinimo") != null ? ((Number) body.get("stockMinimo")).intValue() : null;
            Boolean estado = body.get("estado") != null ? Boolean.valueOf(body.get("estado").toString()) : null;
            service.actualizarProducto(
                    id,
                    ((Number) body.get("idCategoria")).intValue(),
                    (String) body.get("nombre"),
                    (String) body.get("descripcion"),
                    new BigDecimal(body.get("precio").toString()),
                    (String) body.get("imagen"),
                    stockMin,
                    estado
            );
            return ResponseEntity.ok(Map.of("ok", "Producto actualizado correctamente."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/productos/{id}/estado")
    public ResponseEntity<?> estadoProducto(@PathVariable int id, @RequestBody Map<String, Object> body, HttpSession session) {
        if (!esAdminOGerente(session)) return denegado("Solo el Administrador o Gerente puede cambiar el estado de productos.");
        boolean estado = Boolean.TRUE.equals(body.get("estado"));
        service.cambiarEstadoProducto(id, estado);
        return ResponseEntity.ok(Map.of("ok", "Estado de producto actualizado."));
    }

    // ===== PROMOCIONES =====
    @GetMapping("/promociones")
    public List<Map<String, Object>> promociones(@RequestParam(required = false) Integer idSede) {
        return service.listarPromociones(idSede);
    }

    @PostMapping("/promociones")
    public ResponseEntity<?> crearPromocion(@RequestBody Map<String, Object> body, HttpSession session) {
        if (!esAdminOGerente(session)) return denegado("Solo el Administrador o Gerente puede crear promociones.");
        try {
            service.crearPromocion(
                    ((Number) body.get("idProducto")).intValue(),
                    (String) body.get("nombre"),
                    new BigDecimal(body.get("descuentoPorcentaje").toString()),
                    (String) body.get("fechaInicio"),
                    (String) body.get("fechaFin"),
                    (String) body.get("imagen")
            );
            return ResponseEntity.ok(Map.of("ok", "Promocion registrada correctamente."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/promociones/{id}")
    public ResponseEntity<?> actualizarPromocion(@PathVariable int id, @RequestBody Map<String, Object> body, HttpSession session) {
        if (!esAdminOGerente(session)) return denegado("Solo el Administrador o Gerente puede editar promociones.");
        try {
            Boolean activa = body.get("activa") != null ? Boolean.valueOf(body.get("activa").toString()) : null;
            service.actualizarPromocion(
                    id,
                    ((Number) body.get("idProducto")).intValue(),
                    (String) body.get("nombre"),
                    new BigDecimal(body.get("descuentoPorcentaje").toString()),
                    (String) body.get("fechaInicio"),
                    (String) body.get("fechaFin"),
                    activa,
                    (String) body.get("imagen")
            );
            return ResponseEntity.ok(Map.of("ok", "Promocion actualizada correctamente."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/promociones/{id}/estado")
    public ResponseEntity<?> estadoPromocion(@PathVariable int id, @RequestBody Map<String, Object> body, HttpSession session) {
        if (!esAdminOGerente(session)) return denegado("Solo el Administrador o Gerente puede activar o desactivar promociones.");
        boolean activa = Boolean.TRUE.equals(body.get("activa"));
        service.cambiarEstadoPromocion(id, activa);
        return ResponseEntity.ok(Map.of("ok", "Estado de promocion actualizado."));
    }

    // ===== INVENTARIO POR SEDE (SOLO CONSULTA) =====
    @GetMapping("/stock/{idSede}")
    public ResponseEntity<?> stockPorSede(@PathVariable int idSede, HttpSession session) {
        Object rol = session.getAttribute(SESION_ROL);
        if (!"GERENTE".equals(rol) && !"ADMINISTRADOR".equals(rol)) {
            return denegado("Inicia sesion como Gerente o Administrador para ver el inventario.");
        }
        if ("GERENTE".equals(rol)) {
            Object sedeAsignada = session.getAttribute(SESION_SEDE);
            if (sedeAsignada != null && ((Number) sedeAsignada).intValue() != idSede) {
                return denegado("El Gerente solo puede consultar el inventario de su sede asignada.");
            }
        }
        return ResponseEntity.ok(service.listarStockPorSede(idSede));
    }

    @PutMapping("/stock/{idSede}/{idProducto}")
    public ResponseEntity<?> actualizarStockSede(@PathVariable int idSede, @PathVariable int idProducto,
            @RequestBody Map<String, Object> body, HttpSession session) {
        Object rol = session.getAttribute(SESION_ROL);
        if (!"GERENTE".equals(rol) && !"ADMINISTRADOR".equals(rol)) {
            return denegado("No autorizado.");
        }
        if ("GERENTE".equals(rol)) {
            Object sedeAsignada = session.getAttribute(SESION_SEDE);
            if (sedeAsignada != null && ((Number) sedeAsignada).intValue() != idSede) {
                return denegado("Solo puedes editar el stock de tu sede asignada.");
            }
        }
        try {
            int stock = ((Number) body.get("stockActual")).intValue();
            boolean disponible = body.get("disponible") == null || Boolean.TRUE.equals(body.get("disponible"));
            service.actualizarStockSede(idSede, idProducto, stock, disponible);
            return ResponseEntity.ok(Map.of("ok", "Stock actualizado correctamente."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/stock/{idSede}/{idProducto}/disponible")
    public ResponseEntity<?> disponibleSede(@PathVariable int idSede, @PathVariable int idProducto,
            @RequestBody Map<String, Object> body, HttpSession session) {
        Object rol = session.getAttribute(SESION_ROL);
        if (!"GERENTE".equals(rol) && !"ADMINISTRADOR".equals(rol)) {
            return denegado("No autorizado.");
        }
        if ("GERENTE".equals(rol)) {
            Object sedeAsignada = session.getAttribute(SESION_SEDE);
            if (sedeAsignada != null && ((Number) sedeAsignada).intValue() != idSede) {
                return denegado("Solo puedes modificar tu sede asignada.");
            }
        }
        boolean disponible = Boolean.TRUE.equals(body.get("disponible"));
        service.cambiarDisponibleSede(idSede, idProducto, disponible);
        return ResponseEntity.ok(Map.of("ok", "Disponibilidad actualizada."));
    }

    @DeleteMapping("/productos/{id}")
    public ResponseEntity<?> eliminarProducto(@PathVariable int id, HttpSession session) {
        Object rol = session.getAttribute(SESION_ROL);
        if (!"GERENTE".equals(rol) && !"ADMINISTRADOR".equals(rol)) {
            return denegado("No autorizado.");
        }
        try {
            service.eliminarProductoSiSinVentas(id);
            return ResponseEntity.ok(Map.of("ok", "Producto eliminado correctamente."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/upload-imagen")
    public ResponseEntity<?> subirImagen(@RequestParam("archivo") MultipartFile archivo, HttpSession session) {
        if (!esAdminOGerente(session)) return denegado("No autorizado.");
        if (archivo == null || archivo.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Selecciona una imagen valida."));
        }
        try {
            String orig = archivo.getOriginalFilename() != null ? archivo.getOriginalFilename() : "img.jpg";
            String ext = orig.contains(".") ? orig.substring(orig.lastIndexOf('.')).toLowerCase() : ".jpg";
            if (!List.of(".jpg", ".jpeg", ".png", ".webp", ".gif").contains(ext)) {
                return ResponseEntity.badRequest().body(Map.of("error", "Formato no permitido (usa JPG, PNG o WEBP)."));
            }
            String nombreArchivo = UUID.randomUUID().toString().substring(0, 10) + ext;
            byte[] bytes = archivo.getBytes();

            Path srcDir = Paths.get("src/main/resources/static/images/uploads");
            Files.createDirectories(srcDir);
            Files.write(srcDir.resolve(nombreArchivo), bytes);

            Path targetDir = Paths.get("target/classes/static/images/uploads");
            Files.createDirectories(targetDir);
            Files.write(targetDir.resolve(nombreArchivo), bytes);

            return ResponseEntity.ok(Map.of("url", "images/uploads/" + nombreArchivo));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "No se pudo guardar la imagen: " + e.getMessage()));
        }
    }
}
