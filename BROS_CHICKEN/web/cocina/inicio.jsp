<%@page import="entidades.persona"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    persona usuario = (persona) session.getAttribute("persona");

    if (usuario == null || !"COCINA".equals(usuario.getRolCodigo())) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Panel Cocina | BRO'S CHICKEN</title>
</head>
<body>
    <h1>BRO'S CHICKEN</h1>
    <h2>Panel de Cocina</h2>
    <h3>¡Bienvenido, <%=usuario.getNombre()%>!</h3>
    <p>Desde aquí podrás visualizar y gestionar los pedidos de cocina.</p>
    <a href="<%=request.getContextPath()%>/logout">Cerrar sesión</a>
</body>
</html>