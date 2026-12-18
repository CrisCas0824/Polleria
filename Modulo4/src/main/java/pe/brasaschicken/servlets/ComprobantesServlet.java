package pe.brasaschicken.servlets;

import pe.brasaschicken.controladores.CajaJpaController;
import pe.brasaschicken.entidades.ComprobantePago;
import pe.brasaschicken.entidades.Pago;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "ComprobantesServlet", urlPatterns = {"/comprobantes"})
public class ComprobantesServlet extends HttpServlet {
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

        try {
            if ("emitir".equals(accion)) {
                control.emitirComprobante(
                    parseInt(request.getParameter("idPago")),
                    request.getParameter("tipoComprobante"),
                    request.getParameter("docCliente"));
                mensaje = "Comprobante emitido correctamente";
            } else if ("anular".equals(accion)) {
                control.anularComprobante(parseInt(request.getParameter("idComprobante")));
                mensaje = "Comprobante anulado";
            }
        } catch (Exception ex) {
            error = ex.getMessage() == null ? ex.toString() : ex.getMessage();
        }

        int pendientePagina = parsePagina(request.getParameter("pendientePagina"));
        int comprobantePagina = parsePagina(request.getParameter("comprobantePagina"));
        long totalPendientes = control.contarPagosSinComprobante();
        long totalComprobantes = control.contarComprobantes();
        int totalPaginasPendientes = paginas(totalPendientes);
        int totalPaginasComprobantes = paginas(totalComprobantes);
        pendientePagina = Math.min(pendientePagina, totalPaginasPendientes);
        comprobantePagina = Math.min(comprobantePagina, totalPaginasComprobantes);

        List<Pago> pendientes = control.listarPagosSinComprobante(pendientePagina, TAMANIO);
        List<ComprobantePago> comprobantes =
            control.listarComprobantes(comprobantePagina, TAMANIO);

        request.setAttribute("pendientes", pendientes);
        request.setAttribute("comprobantes", comprobantes);
        request.setAttribute("pendientePagina", pendientePagina);
        request.setAttribute("comprobantePagina", comprobantePagina);
        request.setAttribute("totalPaginasPendientes", totalPaginasPendientes);
        request.setAttribute("totalPaginasComprobantes", totalPaginasComprobantes);
        request.setAttribute("totalPendientes", totalPendientes);
        request.setAttribute("totalComprobantes", totalComprobantes);
        request.setAttribute("mensaje", mensaje);
        request.setAttribute("error", error);
        request.setAttribute("nDespachos", 0);
        request.setAttribute("nAlertas", 0);

        request.getRequestDispatcher("/WEB-INF/jsp/comprobantes.jsp").forward(request, response);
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
}
