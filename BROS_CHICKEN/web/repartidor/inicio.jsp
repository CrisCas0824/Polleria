
<%@page import="entidades.persona"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    persona usuario = (persona) session.getAttribute("persona");

    if (usuario == null || !"REPARTIDOR".equals(usuario.getRolCodigo())) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Panel del Repartidor</title>
</head>
<body>
    <h1>BRO'S CHICKEN</h1>
    <h2>Panel del Repartidor</h2>
    <h3>¡Bienvenido, <%= usuario.getNombre() %>!</h3>
    <p>Desde aquí podrás gestionar tus repartos.</p>
    <a href="<%=request.getContextPath()%>/logout">Cerrar sesión</a>
</body>
</html>
