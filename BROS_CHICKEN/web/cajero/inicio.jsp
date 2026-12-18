
<%@page import="entidades.persona"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    persona usuario = (persona) session.getAttribute("persona");

    if (usuario == null || !"CAJERO".equals(usuario.getRolCodigo())) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Panel del Cajero</title>
</head>
<body>
    <h1>BRO'S CHICKEN</h1>
    <h2>Panel del Cajero</h2>
    <h3>¡Bienvenido, <%= usuario.getNombre() %>!</h3>
    <p>Desde aquí podrás gestionar los cobros y pagos.</p>
    <a href="<%=request.getContextPath()%>/logout">Cerrar sesión</a>
</body>
</html>
