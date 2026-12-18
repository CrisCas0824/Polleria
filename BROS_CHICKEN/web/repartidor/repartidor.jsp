
<%@page import="entidades.persona"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    persona usuario = (persona) session.getAttribute("persona");
    boolean vistaPrevia = "1".equals(request.getParameter("vistaPrevia"));

    if (usuario == null ||
        (!"REPARTIDOR".equals(usuario.getRolCodigo()) &&
         !(vistaPrevia && "ADMIN".equals(usuario.getRolCodigo())))) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    String nombreCompleto = usuario.getNombre() + " " + usuario.getApellido();

    String iniciales = usuario.getNombre().substring(0, 1).toUpperCase()
            + usuario.getApellido().substring(0, 1).toUpperCase();

    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>BROS Chicken | Perfil del Repartidor</title>

    <link rel="stylesheet" href="<%=ctx%>/css/estilos.css">

    <style>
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
            color:#273142;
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
            color:#273142;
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

        .perfil-container {
            max-width:1000px;
            margin:35px auto;
            padding:20px;
        }

        .perfil-card {
            background:white;
            border-radius:12px;
            padding:30px;
            box-shadow:0 2px 10px rgba(0,0,0,0.06);
            display:flex;
            align-items:center;
            gap:20px;
            margin-bottom:25px;
        }

        .perfil-avatar {
            width:75px;
            height:75px;
            border-radius:50%;
            background:var(--red);
            color:white;
            display:flex;
            justify-content:center;
            align-items:center;
            font-size:24px;
            font-weight:bold;
        }

        .perfil-datos {
            background:white;
            padding:25px;
            border-radius:12px;
            box-shadow:0 2px 10px rgba(0,0,0,0.06);
        }

        .perfil-datos h3 {
            margin-top:0;
            margin-bottom:20px;
        }

        .dato {
            margin-bottom:18px;
        }

        .dato label {
            display:block;
            font-weight:bold;
            font-size:13px;
            color:#777;
            margin-bottom:6px;
        }

        .dato input {
            width:100%;
            padding:12px;
            border:1px solid #ddd;
            border-radius:7px;
            background:#f7f7f7;
            box-sizing:border-box;
        }

        .btn-cerrar {
            background:var(--red);
            color:white;
            border:none;
            border-radius:7px;
            padding:12px 20px;
            cursor:pointer;
            font-weight:bold;
            margin-top:15px;
        }

        .btn-cerrar:hover {
            opacity:0.9;
        }

        @media(max-width:600px) {
            .perfil-card {
                flex-direction:column;
                align-items:flex-start;
            }

            .barra-superior {
                padding:15px;
            }
        }
    </style>
</head>

<body>

<header style="min-height:64px;background:var(--black);color:white;display:flex;justify-content:space-between;align-items:center;padding:0 5%;">

    <a href="<%=ctx%>/index.html">
        <img src="<%=ctx%>/images/logo-bros-chicken.jpg"
             alt="BROS Chicken" style="height:44px;">
    </a>

    <strong style="font:700 18px 'Oswald',sans-serif;">
        PERFIL REPARTIDOR
    </strong>

</header>

<!-- BARRA SUPERIOR CON SELECTOR -->
<div class="barra-superior">

    <h3>Perfil del repartidor</h3>

    <div class="datos-superiores">

        <div class="usuario-superior">

            <div class="avatar-superior">
                <%=iniciales%>
            </div>

            <div>
                <strong><%=nombreCompleto%></strong>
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

<section class="perfil-container">

    <% if (!vistaPrevia) { %>

        <a href="<%=ctx%>/index.html"
           style="color:#444;text-decoration:none;font-weight:bold;">
            ← Volver al inicio
        </a>

    <% } else { %>

        <a href="<%=ctx%>/admin/admin.jsp"
           style="color:#444;text-decoration:none;font-weight:bold;">
            ← Volver al administrador
        </a>

    <% } %>

    <div class="perfil-card" style="margin-top:20px;">

        <div class="perfil-avatar">
            <%=iniciales%>
        </div>

        <div>
            <h2 style="margin:0;font:700 25px 'Oswald',sans-serif;">
                <%=nombreCompleto%>
            </h2>

            <p style="color:#777;margin-bottom:0;">
                <%=usuario.getCorreo()%>
            </p>

            <span style="color:var(--red);font-weight:bold;font-size:13px;">
                <%=usuario.getRolNombre()%>
            </span>
        </div>

    </div>

    <div class="perfil-datos">

        <h3>Mi información personal</h3>

        <div class="dato">
            <label>Nombres</label>
            <input type="text" value="<%=usuario.getNombre()%>" readonly>
        </div>

        <div class="dato">
            <label>Apellidos</label>
            <input type="text" value="<%=usuario.getApellido()%>" readonly>
        </div>

        <div class="dato">
            <label>Correo electrónico</label>
            <input type="email" value="<%=usuario.getCorreo()%>" readonly>
        </div>

        <div class="dato">
            <label>Tipo de usuario</label>
            <input type="text" value="<%=usuario.getRolNombre()%>" readonly>
        </div>

        <% if (!vistaPrevia) { %>

            <button class="btn-cerrar" onclick="cerrarSesion()">
                Cerrar sesión
            </button>

        <% } else { %>

            <a class="btn-cerrar"
               href="<%=ctx%>/admin/admin.jsp"
               style="display:inline-block;text-decoration:none;">
                Volver al administrador
            </a>

        <% } %>

    </div>

</section>

<script>
    function cerrarSesion() {
        window.location.href = "<%=ctx%>/logout";
    }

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
