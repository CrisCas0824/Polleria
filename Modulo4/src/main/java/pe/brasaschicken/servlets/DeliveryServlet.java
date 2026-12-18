package pe.brasaschicken.servlets;

import pe.brasaschicken.controladores.DeliveryJpaController;
import pe.brasaschicken.dto.DeliveryRowDTO;
import pe.brasaschicken.dto.RepartidorDTO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * MÓDULO 4 - Pantalla del Repartidor / Gestion de envios.
 * GET  /delivery  -> lista de despachos pendientes.
 * POST /delivery?accion=asignar   -> asigna repartidor.
 * POST /delivery?accion=estado    -> avanza el estado del despacho.
 */
@WebServlet(name = "DeliveryServlet", urlPatterns = {"/delivery"})
public class DeliveryServlet extends HttpServlet {

    private final DeliveryJpaController control = new DeliveryJpaController();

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

        if (accion != null) {
            try {
                if ("asignar".equals(accion)) {
                    int idOperacion = Integer.parseInt(request.getParameter("idOperacion"));
                    int idEmpleado  = Integer.parseInt(request.getParameter("idEmpleado"));
                    control.asignarRepartidor(idOperacion, idEmpleado);
                    mensaje = "Repartidor asignado a la operacion #" + idOperacion;

                } else if ("estado".equals(accion)) {
                    int idOperacion = Integer.parseInt(request.getParameter("idOperacion"));
                    String nuevo = request.getParameter("nuevoEstado");
                    control.cambiarEstado(idOperacion, nuevo);
                    mensaje = "Despacho #" + idOperacion + " paso a " + nuevo;
                }
            } catch (Exception ex) {
                error = ex.getMessage() == null ? ex.toString() : ex.getMessage();
            }
        }

        int pagina = parsePagina(request.getParameter("pagina"));
        int tamanio = 10;
        long total = control.contarDespachos();
        int totalPaginas = Math.max(1, (int) Math.ceil((double) total / tamanio));
        if (pagina > totalPaginas) pagina = totalPaginas;

        List<DeliveryRowDTO> despachos = control.listarDespachos(pagina, tamanio);
        List<RepartidorDTO> repartidores = control.listarRepartidores();

        // contadores para el sidebar y KPIs
        request.setAttribute("nDespachos", control.contarDespachosActivos());
        request.setAttribute("nAlertas", 0);

        request.setAttribute("despachos", despachos);
        request.setAttribute("repartidores", repartidores);
        request.setAttribute("paginaActual", pagina);
        request.setAttribute("totalPaginas", totalPaginas);
        request.setAttribute("totalRegistros", total);
        request.setAttribute("mensaje", mensaje);
        request.setAttribute("error", error);
        request.getRequestDispatcher("/WEB-INF/jsp/delivery.jsp")
               .forward(request, response);
    }

    private int parsePagina(String valor) {
        try {
            int pagina = Integer.parseInt(valor);
            return pagina > 0 ? pagina : 1;
        } catch (NumberFormatException ex) {
            return 1;
        }
    }
}
