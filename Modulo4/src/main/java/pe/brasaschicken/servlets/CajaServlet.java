package pe.brasaschicken.servlets;

import pe.brasaschicken.controladores.CajaJpaController;
import pe.brasaschicken.entidades.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.IOException;
import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import java.util.List;

@WebServlet(name = "CajaServlet", urlPatterns = {"/caja"})
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class CajaServlet extends HttpServlet {
    private static final int TAMANIO = 10;
    private final CajaJpaController control = new CajaJpaController();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        procesar(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        procesar(request, response);
    }

    private void procesar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");
        String mensaje = null, error = null;
        String capturaGuardada = null;
        Integer filtroSede = parseInt(request.getParameter("idSede"));
        if (filtroSede == null) filtroSede = 1;

        try {
            if ("abrir".equals(accion)) {
                control.abrirCaja(
                    parseInt(request.getParameter("idSede")),
                    parseInt(request.getParameter("idCajero")),
                    parseDecimal(request.getParameter("fondoInicial")));
                mensaje = "Caja abierta correctamente";
            } else if ("cerrar".equals(accion)) {
                control.cerrarCaja(
                    parseInt(request.getParameter("idSesionCaja")),
                    parseDecimal(request.getParameter("efectivoContado")));
                mensaje = "Caja cerrada correctamente";
            } else if ("pagar".equals(accion)) {
                String metodoPago = request.getParameter("metodoPago");
                if (!"EFECTIVO".equals(metodoPago)) {
                    capturaGuardada = guardarCaptura(request);
                }
                control.registrarPago(
                    parseInt(request.getParameter("idOperacion")),
                    parseInt(request.getParameter("idSesionCaja")),
                    metodoPago,
                    parseDecimal(request.getParameter("montoRecibido")),
                    request.getParameter("codigoTransaccion"),
                    capturaGuardada);
                mensaje = "Cobro registrado correctamente";
            }
        } catch (Exception ex) {
            eliminarCaptura(capturaGuardada, request);
            error = ex.getMessage() == null ? ex.toString() : ex.getMessage();
        }

        int opPagina = parsePagina(request.getParameter("opPagina"));
        int pagoPagina = parsePagina(request.getParameter("pagoPagina"));
        long totalOperaciones = control.contarOperacionesPendientes(filtroSede);
        long totalPagos = control.contarPagos(filtroSede);
        int totalPaginasOperaciones = paginas(totalOperaciones);
        int totalPaginasPagos = paginas(totalPagos);
        opPagina = Math.min(opPagina, totalPaginasOperaciones);
        pagoPagina = Math.min(pagoPagina, totalPaginasPagos);

        List<Sede> sedes = control.listarSedes();
        List<Empleado> cajeros = control.listarCajeros();
        List<Operacion> operaciones =
            control.listarOperacionesPendientes(filtroSede, opPagina, TAMANIO);
        List<Pago> pagos = control.listarPagos(filtroSede, pagoPagina, TAMANIO);
        SesionCaja cajaActiva = control.cajaActiva(filtroSede);

        request.setAttribute("sedes", sedes);
        request.setAttribute("cajeros", cajeros);
        request.setAttribute("operaciones", operaciones);
        request.setAttribute("pagos", pagos);
        request.setAttribute("cajaActiva", cajaActiva);
        request.setAttribute("filtroSede", filtroSede);
        request.setAttribute("opPagina", opPagina);
        request.setAttribute("pagoPagina", pagoPagina);
        request.setAttribute("totalPaginasOperaciones", totalPaginasOperaciones);
        request.setAttribute("totalPaginasPagos", totalPaginasPagos);
        request.setAttribute("totalOperaciones", totalOperaciones);
        request.setAttribute("totalPagos", totalPagos);
        request.setAttribute("mensaje", mensaje);
        request.setAttribute("error", error);
        request.setAttribute("nDespachos", 0);
        request.setAttribute("nAlertas", 0);

        request.getRequestDispatcher("/WEB-INF/jsp/caja.jsp").forward(request, response);
    }

    private int paginas(long total) {
        return Math.max(1, (int) Math.ceil((double) total / TAMANIO));
    }

    private int parsePagina(String valor) {
        try {
            int pagina = Integer.parseInt(valor);
            return pagina > 0 ? pagina : 1;
        } catch (NumberFormatException ex) {
            return 1;
        }
    }

    private Integer parseInt(String valor) {
        try {
            return valor == null || valor.trim().isEmpty() ? null :
                Integer.valueOf(valor.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private BigDecimal parseDecimal(String valor) {
        try {
            return valor == null || valor.trim().isEmpty() ? null :
                new BigDecimal(valor.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private String guardarCaptura(HttpServletRequest request) throws Exception {
        Part archivo = request.getPart("capturaPago");
        if (archivo == null || archivo.getSize() == 0)
            throw new IllegalArgumentException("Adjunte la captura del pago");

        String tipo = archivo.getContentType();
        if (tipo == null || !(tipo.equals("image/jpeg") ||
            tipo.equals("image/png") || tipo.equals("image/webp")))
            throw new IllegalArgumentException("La captura debe ser JPG, PNG o WEBP");

        String nombreOriginal = archivo.getSubmittedFileName();
        String extension = "";
        if (nombreOriginal != null) {
            int punto = nombreOriginal.lastIndexOf('.');
            if (punto >= 0) extension = nombreOriginal.substring(punto).toLowerCase();
        }
        if (!extension.matches("\\.(jpg|jpeg|png|webp)"))
            throw new IllegalArgumentException("Formato de captura no válido");

        String carpeta = request.getServletContext().getRealPath("/uploads");
        if (carpeta == null)
            throw new IllegalStateException("No se pudo preparar la carpeta de capturas");
        Path directorio = Paths.get(carpeta);
        Files.createDirectories(directorio);
        String nombre = "pago-" + UUID.randomUUID().toString() + extension;
        Files.copy(archivo.getInputStream(), directorio.resolve(nombre),
            StandardCopyOption.REPLACE_EXISTING);
        return nombre;
    }

    private void eliminarCaptura(String nombre, HttpServletRequest request) {
        if (nombre == null) return;
        String carpeta = request.getServletContext().getRealPath("/uploads");
        if (carpeta == null) return;
        File archivo = new File(carpeta, nombre);
        if (archivo.exists()) archivo.delete();
    }
}
