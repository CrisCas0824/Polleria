
<%@page import="entidades.persona"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    persona usuario = (persona) session.getAttribute("persona");

    boolean vistaPrevia = "1".equals(request.getParameter("vistaPrevia"));

    if (usuario == null ||
        (!"MESERO".equals(usuario.getRolCodigo()) &&
         !(vistaPrevia && "ADMIN".equals(usuario.getRolCodigo())))) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    String iniciales = usuario.getNombre().substring(0,1).toUpperCase()
            + usuario.getApellido().substring(0,1).toUpperCase();
%>
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<title>BROS Chicken | Mesero</title>

<style>
body {
    margin:0;
    background:#f5f5f5;
    font-family:Arial;
}

header {
    background:#202631;
    color:white;
    padding:12px 5%;
    display:flex;
    justify-content:space-between;
    align-items:center;
}

.contenedor {
    max-width:900px;
    margin:40px auto;
    background:white;
    padding:30px;
    border-radius:12px;
}

.avatar {
    background:#c9363d;
    color:white;
    width:75px;
    height:75px;
    border-radius:50%;
    display:flex;
    align-items:center;
    justify-content:center;
    font-size:25px;
    font-weight:bold;
}

.dato {
    padding:15px;
    border-bottom:1px solid #ddd;
}

.boton {
    display:inline-block;
    background:#c9363d;
    color:white;
    padding:12px 20px;
    text-decoration:none;
    border-radius:7px;
    margin-top:25px;
}

.menu-roles a {
    display:block;
    padding:10px;
    color:#222;
    text-decoration:none;
    border-radius:5px;
}

.menu-roles a:hover {
    background:#f1f1f1;
}
</style>
</head>

<body>

<header>

    <h2>BROS CHICKEN | ATENCIÓN AL CLIENTE</h2>

    <% if ("ADMIN".equals(usuario.getRolCodigo())) { %>

    <details style="position:relative;">

        <summary style="cursor:pointer;list-style:none;background:#c9363d;color:white;padding:10px 15px;border-radius:8px;font-weight:bold;">
            👤 Cambiar de rol
        </summary>

        <div class="menu-roles" style="position:absolute;right:0;top:45px;background:white;width:190px;padding:10px;border-radius:8px;box-shadow:0 3px 12px rgba(0,0,0,.2);z-index:1000;">

            <a href="<%=request.getContextPath()%>/admin/admin.jsp">Administrador</a>

            <a href="<%=request.getContextPath()%>/gerente/gerente.jsp?vistaPrevia=1">Gerente</a>

            <a href="<%=request.getContextPath()%>/cajero/cajero.jsp?vistaPrevia=1">Cajero</a>

            <a href="<%=request.getContextPath()%>/mesero/mesero.jsp?vistaPrevia=1">Mesero</a>

            <a href="<%=request.getContextPath()%>/cocina/cocina.jsp?vistaPrevia=1">Cocina</a>

            <a href="<%=request.getContextPath()%>/repartidor/repartidor.jsp?vistaPrevia=1">Repartidor</a>

            <a href="<%=request.getContextPath()%>/cliente/cliente.jsp?vistaPrevia=1">Cliente</a>

        </div>
    </details>

    <% } %>

</header>

<div class="contenedor">

    <div style="display:flex;align-items:center;gap:20px">

        <div class="avatar">
            <%=iniciales%>
        </div>

        <div>
            <h2>Bienvenido, <%=usuario.getNombre()%></h2>
            <p>Panel de mesero</p>
        </div>

    </div>

    <h3>Mi información</h3>

    <div class="dato">
        <b>Nombres:</b> <%=usuario.getNombre()%>
    </div>

    <div class="dato">
        <b>Apellidos:</b> <%=usuario.getApellido()%>
    </div>

    <div class="dato">
        <b>Correo:</b> <%=usuario.getCorreo()%>
    </div>

    <div class="dato">
        <b>Rol:</b> <%=usuario.getRolNombre()%>
    </div>

    <% if (!vistaPrevia) { %>

        <a class="boton" href="<%=request.getContextPath()%>/logout">
            Cerrar sesión
        </a>

    <% } else { %>

        <a class="boton" href="<%=request.getContextPath()%>/admin/admin.jsp">
            Volver al administrador
        </a>

    <% } %>

</div>

</body>
</html>
