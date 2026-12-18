package controlador;

import CRUD.PersonaDAO;
import entidades.persona;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String correo = request.getParameter("correo");
        String clave = request.getParameter("clave");
        String rolSeleccionado = request.getParameter("rol");

        if (correo == null || clave == null ||
            rolSeleccionado == null ||
            correo.trim().isEmpty() ||
            clave.trim().isEmpty()) {

            response.sendRedirect(
                request.getContextPath() + "/login.jsp?error=1"
            );
            return;
        }

        PersonaDAO dao = new PersonaDAO();

        persona usuario = dao.iniciarSesion(correo.trim(), clave);

        if (usuario == null) {
            response.sendRedirect(
                request.getContextPath() + "/login.jsp?error=1"
            );
            return;
        }

        if (!usuario.getRolCodigo().equals(rolSeleccionado)) {
            response.sendRedirect(
                request.getContextPath() + "/login.jsp?error=rol"
            );
            return;
        }

        HttpSession session = request.getSession();
        session.setAttribute("persona", usuario);

        String ruta;

        switch (usuario.getRolCodigo()) {

           case "ADMIN":
              ruta = "/admin/admin.jsp";
              break;

            case "GERENTE":
              ruta = "/gerente/gerente.jsp";
              break;

            case "CAJERO":
              ruta = "/cajero/cajero.jsp";
              break;

            case "MESERO":
              ruta = "/mesero/mesero.jsp";
              break;

            case "COCINA":
               ruta = "/cocina/cocina.jsp";
               break;
           case "REPARTIDOR":
                ruta = "/repartidor/repartidor.jsp";
                break;

            case "CLIENTE":
                  ruta = "/cliente/cliente.jsp";
                   break;

            default:
                session.invalidate();
                response.sendRedirect(
                    request.getContextPath() + "/login.jsp?error=rol"
                );
                return;
        }

        response.sendRedirect(request.getContextPath() + ruta);
    }
}