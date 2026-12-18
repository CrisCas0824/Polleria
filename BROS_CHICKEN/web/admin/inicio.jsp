
<%@ page import="entidades.persona" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    persona usuario = (persona) session.getAttribute("persona");

    if (usuario == null || !"ADMIN".equals(usuario.getRolCodigo())) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Administrador - BRO'S CHICKEN</title>
</head>
<body>
    <h1>BRO'S CHICKEN</h1>
    <h2>Panel del Administrador</h2>

    <h3>¡Bienvenido, <%= usuario.getNombre() %>!</h3>

    <p>Desde aquí podrás administrar el sistema.</p>

    <a href="<%= request.getContextPath() %>/cerrarSesion">
        Cerrar sesión
    </a>
</body>
</html>
