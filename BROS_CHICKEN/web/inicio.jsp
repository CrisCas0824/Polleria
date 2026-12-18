<%@page import="entidades.persona"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%
    persona persona = (persona) session.getAttribute("persona");

    if (persona == null) {
        response.sendRedirect("login.jsp");
        return;
    }
%>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Inicio - BRO'S CHICKEN</title>
    <link rel="stylesheet" href="css/estilos.css">
</head>
<body>

    <div class="contenedor">
        <div class="login">

            <h1>BRO'S CHICKEN</h1>
            <h2>¡Bienvenido!</h2>

            <p>
                Hola,
                <strong><%= persona.getNombre() %>
                <%= persona.getApellido() %></strong>
            </p>

            <p>Correo: <%= persona.getCorreo() %></p>

            <p>Rol: <%= persona.getRolNombre() %></p>

            <a class="cerrar" href="cerrarSesion">
                CERRAR SESIÓN
            </a>

        </div>
    </div>

</body>
</html>