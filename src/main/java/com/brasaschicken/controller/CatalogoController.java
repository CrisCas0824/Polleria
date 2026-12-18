package com.brasaschicken.controller;

import com.brasaschicken.core.SesionHelper;
import com.brasaschicken.model.Persona;
import com.brasaschicken.service.AuthService;
import com.brasaschicken.salon.AccesoSalon;
import com.brasaschicken.service.CatalogoService;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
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

    private static final String SESION_ROL = SesionHelper.SESION_ROL;
    private static final String SESION_NOMBRE = SesionHelper.SESION_NOMBRE;
    private static final String SESION_SEDE = SesionHelper.SESION_SEDE;
    private static final String SESION_CLIENTE = SesionHelper.SESION_CLIENTE;
    private static final String SESION_EMPLEADO = SesionHelper.SESION_EMPLEADO;

    private static final String SESION_CORREO = "M2_CORREO";

    private final CatalogoService service;
    private final AuthService authService;

    private final AccesoSalon salon;

    public CatalogoController(CatalogoService service, AuthService authService, AccesoSalon salon) {
        this.salon = salon;
        this.service = service;
        this.authService = authService;
    }

    // ===== SESION (Integracion con Modulo 1 - BD persona + 7 roles) =====
    @PostMapping("/sesion/login")
    public ResponseEntity<?> login(@RequestBody Map<String, Object> body, HttpSession session) {
        String usuario = body.get("usuario") != null ? body.get("usuario").toString().trim().toLowerCase() : "";
        String clave = body.get("clave") != null ? body.get("clave").toString() : "";
        String rolSel = body.get("rol") != null ? body.get("rol").toString().trim().toUpperCase() : "";

        if (salon.esDemo(usuario)) {
            String rol = usuario.equals("mesero@prueba.com") ? "MESERO" : "COCINA";
            if (!rolSel.isEmpty() && !rol.equals(authService.normalizarRol(rolSel)))
                return ResponseEntity.status(403).body(Map.of("error", "Selecciona el rol correspondiente a la cuenta."));
            try {
                var acceso = salon.entrar(new AccesoSalon.Credenciales(usuario, clave)).getBody();
                var empleado = (AccesoSalon.Usuario) acceso.get("usuario");
                return ResponseEntity.ok().cacheControl(org.springframework.http.CacheControl.noStore())
                        .body(Map.of("rol", empleado.rol(), "idSede", empleado.sede(), "correo", usuario,
                                "nombre", rol, "salonToken", acceso.get("token"), "destino", "salon/index.html"));
            } catch (org.springframework.web.server.ResponseStatusException ex) {
                return ResponseEntity.status(ex.getStatusCode()).body(Map.of("error",
                        ex.getStatusCode().value() == 401 ? "Correo o contraseña incorrectos." : "Acceso de prueba no disponible."));
            }
        }

        // 1. Autenticacion real contra MySQL (tabla persona + rol, Modulo 1)
        Persona per;
        try {
            per = authService.autenticarDesdeBD(usuario, clave);
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", ex.getMessage()));
        }
        if (per != null) {
            String rolNorm = authService.normalizarRol(per.getRolCodigo());
            if (!rolSel.isEmpty()) {
                String rolSelNorm = authService.normalizarRol(rolSel);
                if (!rolNorm.equals(rolSelNorm)) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body(Map.of("error", "El usuario no pertenece al rol seleccionado."));
                }
            }
            String destino = authService.resolverDestinoPorRol(per.getRolCodigo());
            if ("CAJERO".equals(rolNorm)) destino = "inventario.html#caja";
            int idSede = per.getIdSede() != null ? per.getIdSede()
                    : (body.get("idSede") != null ? ((Number) body.get("idSede")).intValue() : 1);
            session.setAttribute(SESION_ROL, rolNorm);
            session.setAttribute(SESION_NOMBRE, per.getNombreCompleto());
            session.setAttribute(SESION_CORREO, per.getCorreo());
            session.setAttribute(SESION_SEDE, idSede);
            if (per.getIdEmpleado() != null) session.setAttribute(SESION_EMPLEADO, per.getIdEmpleado());
            if (per.getIdCliente() != null) session.setAttribute(SESION_CLIENTE, per.getIdCliente());
            return ResponseEntity.ok(Map.of(
                    "rol", rolNorm,
                    "nombre", per.getNombreCompleto(),
                    "correo", per.getCorreo(),
                    "idSede", idSede,
                    "destino", destino
            ));
        }

        // 2. Accesos rapidos de prueba para los 7 roles
        int idSede = body.get("idSede") != null ? ((Number) body.get("idSede")).intValue() : 1;
        if ("admin@brasas.pe".equals(usuario) && "admin123".equals(clave)) {
            if (!rolSel.isEmpty() && !"ADMIN".equals(rolSel) && !"ADMINISTRADOR".equals(rolSel)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "El usuario no pertenece al rol seleccionado."));
            }
            session.setAttribute(SESION_ROL, "ADMINISTRADOR");
            session.setAttribute(SESION_NOMBRE, "Administrador");
            session.setAttribute(SESION_CORREO, usuario);
            session.removeAttribute(SESION_SEDE);
            return ResponseEntity.ok(Map.of("rol", "ADMINISTRADOR", "nombre", "Administrador", "destino", "admin.html"));
        }
        if ("gerente@brasas.pe".equals(usuario) && "gerente123".equals(clave)) {
            if (!rolSel.isEmpty() && !"GERENTE".equals(rolSel)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "El usuario no pertenece al rol seleccionado."));
            }
            session.setAttribute(SESION_ROL, "GERENTE");
            session.setAttribute(SESION_NOMBRE, "Gerente de Sede");
            session.setAttribute(SESION_CORREO, usuario);
            session.setAttribute(SESION_SEDE, idSede);
            session.removeAttribute(SESION_EMPLEADO);
            return ResponseEntity.ok(Map.of("rol", "GERENTE", "nombre", "Gerente de Sede", "idSede", idSede, "destino", "inventario.html"));
        }
        if ("cajero@brasas.pe".equals(usuario) && "cajero123".equals(clave)) {
            if (!rolSel.isEmpty() && !"CAJERO".equals(rolSel)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "El usuario no pertenece al rol seleccionado."));
            }
            session.setAttribute(SESION_ROL, "CAJERO");
            session.setAttribute(SESION_NOMBRE, "Cajero de Sede");
            session.setAttribute(SESION_CORREO, usuario);
            session.setAttribute(SESION_SEDE, idSede);
            return ResponseEntity.ok(Map.of("rol", "CAJERO", "nombre", "Cajero de Sede", "idSede", idSede, "destino", "inventario.html#caja"));
        }
        if (("mesero@brasas.pe".equals(usuario) && "mesero123".equals(clave))
                || ("cocina@brasas.pe".equals(usuario) && "cocina123".equals(clave))) {
            String rolDemo = usuario.startsWith("mesero") ? "MESERO" : "COCINA";
            if (!rolSel.isEmpty() && !rolDemo.equals(rolSel)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "El usuario no pertenece al rol seleccionado."));
            }
            Integer empleado=authService.empleadoDePractica(rolDemo,idSede);
            if(empleado==null) return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error","Ingresa con la cuenta de empleado de tu sede."));
            session.setAttribute(SESION_EMPLEADO,empleado);
            session.setAttribute(SESION_ROL, rolDemo);
            session.setAttribute(SESION_NOMBRE, rolDemo);
            session.setAttribute(SESION_CORREO, usuario);
            session.setAttribute(SESION_SEDE, idSede);
            return ResponseEntity.ok(Map.of("rol", rolDemo, "nombre", rolDemo, "idSede", idSede, "destino", "salon/index.html"));
        }
        if ("repartidor@brasas.pe".equals(usuario) && "repartidor123".equals(clave)) {
            if (!rolSel.isEmpty() && !"REPARTIDOR".equals(rolSel)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "El usuario no pertenece al rol seleccionado."));
            }
            Map<String, Object> rep = service.obtenerPrimerRepartidorSede(idSede);
            int idEmpleado = ((Number) rep.get("idEmpleado")).intValue();
            String nombreRep = rep.get("nombreCompleto").toString();
            session.setAttribute(SESION_ROL, "REPARTIDOR");
            session.setAttribute(SESION_NOMBRE, nombreRep);
            session.setAttribute(SESION_CORREO, usuario);
            session.setAttribute(SESION_SEDE, idSede);
            session.setAttribute(SESION_EMPLEADO, idEmpleado);
            return ResponseEntity.ok(Map.of("rol", "REPARTIDOR", "nombre", nombreRep, "idSede", idSede, "idEmpleado", idEmpleado, "destino", "repartidor.html"));
        }
        if ("cliente@brasas.pe".equals(usuario) && "cliente123".equals(clave)) {
            if (!rolSel.isEmpty() && !"CLIENTE".equals(rolSel)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "El usuario no pertenece al rol seleccionado."));
            }
            session.setAttribute(SESION_ROL, "CLIENTE");
            session.setAttribute(SESION_NOMBRE, "Cliente");
            session.setAttribute(SESION_CORREO, usuario);
            session.setAttribute(SESION_CLIENTE, 1);
            session.removeAttribute(SESION_SEDE);
            return ResponseEntity.ok(Map.of("rol", "CLIENTE", "nombre", "Cliente", "destino", "index.html"));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Correo o contrasena incorrectos. Intentalo nuevamente."));
    }

    @PostMapping("/sesion/registro")
    public ResponseEntity<?> registrarCliente(@RequestBody Map<String, Object> body, HttpSession session) {
        try {
            String clave = body.get("clave") != null ? body.get("clave").toString() : "";
            String confirmar = body.get("confirmarClave") != null ? body.get("confirmarClave").toString() : "";
            if (!clave.equals(confirmar)) {
                return ResponseEntity.badRequest().body(Map.of("error", "Las contrasenas no coinciden."));
            }
            Persona per = authService.registrarCliente(
                    (String) body.get("dni"),
                    (String) body.get("telefono"),
                    (String) body.get("nombres"),
                    (String) body.get("apellidos"),
                    (String) body.get("correo"),
                    clave
            );
            session.setAttribute(SESION_ROL, "CLIENTE");
            session.setAttribute(SESION_NOMBRE, per.getNombreCompleto());
            session.setAttribute(SESION_CORREO, per.getCorreo());
            session.setAttribute(SESION_CLIENTE, per.getIdCliente());
            session.removeAttribute(SESION_SEDE);
            return ResponseEntity.ok(Map.of(
                    "ok", "Cuenta creada correctamente.",
                    "rol", "CLIENTE",
                    "nombre", per.getNombreCompleto(),
                    "correo", per.getCorreo(),
                    "destino", "index.html"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/sesion/actual")
    public Map<String, Object> sesionActual(HttpSession session) {
        Object rol = session.getAttribute(SESION_ROL);
        if (rol == null) {
            return Map.of("autenticado", false, "rol", "CLIENTE");
        }
        Object sede = session.getAttribute(SESION_SEDE);
        Object emp = session.getAttribute(SESION_EMPLEADO);
        Object correo = session.getAttribute(SESION_CORREO);
        return Map.of(
                "autenticado", true,
                "rol", rol.toString(),
                "nombre", session.getAttribute(SESION_NOMBRE) != null ? session.getAttribute(SESION_NOMBRE).toString() : rol.toString(),
                "correo", correo != null ? correo.toString() : "",
                "idSede", sede != null ? sede : 0,
                "idEmpleado", emp != null ? emp : 0
        );
    }

    @PostMapping("/sesion/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("ok", "Sesion cerrada."));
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

    // ===== DIRECCIONES DEL CLIENTE =====
    @GetMapping("/direcciones")
    public ResponseEntity<?> listarDirecciones(HttpSession session) {
        if (session.getAttribute(SESION_ROL) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Inicia sesion para ver tus direcciones."));
        }
        int idCliente = session.getAttribute(SESION_CLIENTE) != null
                ? ((Number) session.getAttribute(SESION_CLIENTE)).intValue() : 1;
        return ResponseEntity.ok(service.listarDireccionesCliente(idCliente));
    }

    @PostMapping("/direcciones")
    public ResponseEntity<?> crearDireccion(@RequestBody Map<String, Object> body, HttpSession session) {
        if (session.getAttribute(SESION_ROL) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Inicia sesion para registrar una direccion."));
        }
        try {
            int idCliente = session.getAttribute(SESION_CLIENTE) != null
                    ? ((Number) session.getAttribute(SESION_CLIENTE)).intValue() : 1;
            service.crearDireccionCliente(
                    idCliente,
                    (String) body.get("alias"),
                    (String) body.get("direccion"),
                    (String) body.get("referencia")
            );
            return ResponseEntity.ok(Map.of("ok", "Direccion registrada."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ===== KARDEX (PARTE 4) =====
    @GetMapping("/kardex")
    public ResponseEntity<?> listarKardex(
            @RequestParam(defaultValue = "1") int idSede,
            @RequestParam(required = false) Integer idProducto,
            HttpSession session) {
        if (!esAdminOGerente(session)) return denegado("No autorizado.");
        return ResponseEntity.ok(service.listarKardex(idSede, idProducto));
    }

    @PostMapping("/kardex")
    public ResponseEntity<?> registrarKardex(@RequestBody Map<String, Object> body, HttpSession session) {
        if (!esAdminOGerente(session)) return denegado("No autorizado.");
        try {
            service.registrarMovimientoKardex(
                    ((Number) body.get("idSede")).intValue(),
                    ((Number) body.get("idProducto")).intValue(),
                    (String) body.get("tipoMovimiento"),
                    ((Number) body.get("cantidad")).intValue(),
                    (String) body.get("observacion")
            );
            return ResponseEntity.ok(Map.of("ok", "Movimiento de kardex registrado."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ===== DESPACHOS DELIVERY (PARTE 4) =====
    @GetMapping("/despachos")
    public ResponseEntity<?> listarDespachos(@RequestParam(defaultValue = "1") int idSede, HttpSession session) {
        if (!esAdminOGerente(session)) return denegado("No autorizado.");
        return ResponseEntity.ok(service.listarDespachos(idSede));
    }

    @GetMapping("/repartidores")
    public ResponseEntity<?> listarRepartidores(@RequestParam(defaultValue = "1") int idSede, HttpSession session) {
        if (!esAdminOGerente(session)) return denegado("No autorizado.");
        return ResponseEntity.ok(service.listarRepartidores(idSede));
    }

    @PostMapping("/despachos/{idDelivery}/asignar")
    public ResponseEntity<?> asignarRepartidor(@PathVariable int idDelivery, @RequestBody Map<String, Object> body, HttpSession session) {
        if (!esAdminOGerente(session)) return denegado("No autorizado.");
        try {
            service.asignarRepartidor(idDelivery, ((Number) body.get("idEmpleado")).intValue());
            return ResponseEntity.ok(Map.of("ok", "Repartidor asignado correctamente."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/despachos/{idDelivery}/estado")
    public ResponseEntity<?> cambiarEstadoDelivery(@PathVariable int idDelivery, @RequestBody Map<String, Object> body, HttpSession session) {
        Object rol = session.getAttribute(SESION_ROL);
        if (!"ADMINISTRADOR".equals(rol) && !"GERENTE".equals(rol) && !"REPARTIDOR".equals(rol)) {
            return denegado("No autorizado.");
        }
        try {
            BigDecimal montoRecibido = body.get("montoRecibido") != null && !body.get("montoRecibido").toString().isEmpty()
                    ? new BigDecimal(body.get("montoRecibido").toString()) : null;
            service.cambiarEstadoDelivery(idDelivery, (String) body.get("estado"), montoRecibido);
            return ResponseEntity.ok(Map.of("ok", "Estado de despacho actualizado."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/repartidor/entregas")
    public ResponseEntity<?> entregasRepartidor(HttpSession session) {
        Object rol = session.getAttribute(SESION_ROL);
        if (!"REPARTIDOR".equals(rol) && !"ADMINISTRADOR".equals(rol) && !"GERENTE".equals(rol)) {
            return denegado("Inicia sesion como Repartidor.");
        }
        int idEmpleado = session.getAttribute(SESION_EMPLEADO) != null
                ? ((Number) session.getAttribute(SESION_EMPLEADO)).intValue() : 6;
        return ResponseEntity.ok(service.listarEntregasRepartidor(idEmpleado));
    }

    // ===== AUDITORIA (PARTE 4) =====
    @GetMapping("/auditoria")
    public ResponseEntity<?> listarAuditoria(@RequestParam(defaultValue = "1") int idSede, HttpSession session) {
        if (!esAdminOGerente(session)) return denegado("No autorizado.");
        return ResponseEntity.ok(service.listarAuditoria(idSede));
    }

    // ===== PEDIDOS REALES (CHECKOUT + MIS PEDIDOS) =====
    @SuppressWarnings("unchecked")
    @PostMapping("/pedidos")
    public ResponseEntity<?> registrarPedido(@RequestBody Map<String, Object> body, HttpSession session) {
        if (session.getAttribute(SESION_ROL) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Inicia sesion para confirmar tu pedido."));
        }
        try {
            int idCliente = session.getAttribute(SESION_CLIENTE) != null
                    ? ((Number) session.getAttribute(SESION_CLIENTE)).intValue() : 1;
            int idSede = ((Number) body.get("idSede")).intValue();
            String modalidad = (String) body.get("modalidad");
            String metodo = (String) body.get("metodoPago");
            String dir = (String) body.get("direccion");
            String ref = (String) body.get("referencia");
            String tel = (String) body.get("telefono");
            String codOp = body.get("codigoOperacion") != null ? body.get("codigoOperacion").toString() : null;
            List<Map<String, Object>> items = (List<Map<String, Object>>) body.get("items");
            return ResponseEntity.ok(service.registrarPedidoWeb(idCliente, idSede, modalidad, metodo, dir, ref, tel, codOp, items));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/pedidos/mios")
    public ResponseEntity<?> misPedidos(HttpSession session) {
        if (session.getAttribute(SESION_ROL) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Inicia sesion."));
        }
        int idCliente = session.getAttribute(SESION_CLIENTE) != null
                ? ((Number) session.getAttribute(SESION_CLIENTE)).intValue() : 1;
        return ResponseEntity.ok(service.listarPedidosCliente(idCliente));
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
