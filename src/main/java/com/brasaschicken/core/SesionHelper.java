package com.brasaschicken.core;

import jakarta.servlet.http.HttpSession;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * Utilidades centrales (Core) para manejo de sesion y autorizacion por rol.
 */
public final class SesionHelper {

    public static final String SESION_ROL = "M2_ROL";
    public static final String SESION_NOMBRE = "M2_NOMBRE";
    public static final String SESION_SEDE = "M2_ID_SEDE";
    public static final String SESION_CLIENTE = "M2_ID_CLIENTE";
    public static final String SESION_EMPLEADO = "M2_ID_EMPLEADO";

    private SesionHelper() {
    }

    public static String getRol(HttpSession session) {
        Object rol = session.getAttribute(SESION_ROL);
        return rol != null ? rol.toString() : null;
    }

    public static boolean esAdmin(HttpSession session) {
        return "ADMINISTRADOR".equals(getRol(session));
    }

    public static boolean esAdminOGerente(HttpSession session) {
        String rol = getRol(session);
        return "ADMINISTRADOR".equals(rol) || "GERENTE".equals(rol);
    }

    public static boolean esCajaAutorizado(HttpSession session) {
        String rol = getRol(session);
        return "ADMINISTRADOR".equals(rol) || "GERENTE".equals(rol) || "CAJERO".equals(rol);
    }

    public static boolean esCajero(HttpSession session) {
        return "CAJERO".equals(getRol(session));
    }

    public static ResponseEntity<?> denegado(String msg) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", msg));
    }
}
