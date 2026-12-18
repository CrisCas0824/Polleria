
<%@page import="entidades.persona"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    persona usuario = (persona) session.getAttribute("persona");

    boolean vistaPrevia = "1".equals(request.getParameter("vistaPrevia"));

    if (usuario == null ||
        (!"COCINA".equals(usuario.getRolCodigo()) &&
         !(vistaPrevia && "ADMIN".equals(usuario.getRolCodigo())))) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    String iniciales = usuario.getNombre().substring(0,1).toUpperCase()
            + usuario.getApellido().substring(0,1).toUpperCase();

    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>BROS Chicken | Cocina</title>

<style>
* {
    box-sizing: border-box;
    font-family: "Segoe UI", Arial, sans-serif;
}

body {
    margin:0;
    background:#f5f5f5;
    color:#273142;
}

header {
    background:#202631;
    color:white;
    padding:12px 5%;
    display:flex;
    justify-content:space-between;
    align-items:center;
}

.barra-superior {
    background:white;
    padding:16px 30px;
    display:flex;
    justify-content:space-between;
    align-items:center;
    gap:20px;
    border-bottom:1px solid #e5e8ed;
    flex-wrap:wrap;
}

.barra-superior h3 {
    font-size:16px;
}

.datos-superiores {
    display:flex;
    align-items:center;
    gap:18px;
    flex-wrap:wrap;
}

.usuario-superior {
    display:flex;
    align-items:center;
    gap:9px;
}

.avatar-superior {
    width:36px;
    height:36px;
    border-radius:50%;
    background:#c9363d;
    color:white;
    display:flex;
    align-items:center;
    justify-content:center;
    font-weight:bold;
    font-size:12px;
}

.usuario-superior strong {
    display:block;
    font-size:12px;
}

.usuario-superior small {
    display:block;
    color:#7b8492;
    font-size:11px;
    margin-top:3px;
}

.selector-rol {
    display:flex;
    flex-direction:column;
    gap:5px;
}

.selector-rol label {
    font-size:10px;
    font-weight:bold;
    color:#7b8492;
}

.selector-rol select {
    padding:9px 12px;
    border:1px solid #dce1e8;
    border-radius:6px;
    background:white;
    color:#273142;
    min-width:190px;
    cursor:pointer;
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

@media(max-width:600px) {
    .barra-superior {
        padding:15px;
    }

    .contenedor {
        margin:20px;
    }
}
</style>
</head>

<body>

<header>
    <h2>BROS CHICKEN | COCINA</h2>
</header>

<!-- BARRA SUPERIOR -->
<div class="barra-superior">

    <h3>Panel de cocina</h3>

    <div class="datos-superiores">

        <div class="usuario-superior">

            <div class="avatar-superior">
                <%=iniciales%>
            </div>

            <div>
                <strong><%=usuario.getNombre()%> <%=usuario.getApellido()%></strong>
                <small><%=usuario.getRolNombre()%></small>
            </div>

        </div>

        <% if ("ADMIN".equals(usuario.getRolCodigo())) { %>

        <div class="selector-rol">

            <label for="selectorRoles">SELECTOR RÁPIDO DE ROLES</label>

            <select id="selectorRoles">
                <option value="">Seleccionar panel...</option>
                <option value="gerente">Gerente</option>
                <option value="cajero">Cajero</option>
                <option value="mesero">Mesero</option>
                <option value="cocina">Cocina</option>
                <option value="repartidor">Repartidor</option>
                <option value="cliente">Cliente</option>
            </select>

        </div>

        <% } %>

    </div>
</div>

<div class="contenedor">

    <div style="display:flex;align-items:center;gap:20px">

        <div class="avatar">
            <%=iniciales%>
        </div>

        <div>
            <h2>Bienvenido, <%=usuario.getNombre()%></h2>
            <p>Panel de cocina</p>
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

        <a class="boton" href="<%=ctx%>/logout">
            Cerrar sesión
        </a>

    <% } else { %>

        <a class="boton" href="<%=ctx%>/admin/admin.jsp">
            Volver al administrador
        </a>

    <% } %>

</div>

<script>
const selector = document.getElementById("selectorRoles");

if (selector) {
    selector.addEventListener("change", function() {

        const rol = this.value;

        const rutas = {
            gerente: "<%=ctx%>/gerente/gerente.jsp?vistaPrevia=1",
            cajero: "<%=ctx%>/cajero/cajero.jsp?vistaPrevia=1",
            mesero: "<%=ctx%>/mesero/mesero.jsp?vistaPrevia=1",
            cocina: "<%=ctx%>/cocina/cocina.jsp?vistaPrevia=1",
            repartidor: "<%=ctx%>/repartidor/repartidor.jsp?vistaPrevia=1",
            cliente: "<%=ctx%>/cliente/cliente.jsp?vistaPrevia=1"
        };

        if (rutas[rol]) {
            window.location.href = rutas[rol];
        }
    });
}
</script>

</body>
</html>
