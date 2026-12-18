
<%@page import="entidades.persona"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    persona usuario = (persona) session.getAttribute("persona");
    boolean vistaPrevia = "1".equals(request.getParameter("vistaPrevia"));

    if (usuario == null ||
        (!"CLIENTE".equals(usuario.getRolCodigo()) &&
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
    <title>BROS Chicken | Mi Cuenta</title>

    <link rel="stylesheet" href="<%=ctx%>/css/estilos.css?v=15">

    <style>
        .cuenta-grid {
            display:grid;
            grid-template-columns:260px 1fr;
            gap:24px;
            align-items:start;
        }

        .cuenta-nav {
            background:#fff;
            border:1px solid #eaeaea;
            border-radius:12px;
            padding:14px;
            display:grid;
            gap:6px;
        }

        .cuenta-tab {
            border:none;
            background:transparent;
            text-align:left;
            padding:11px 14px;
            border-radius:8px;
            cursor:pointer;
            font:600 13px "DM Sans",sans-serif;
            color:#333;
        }

        .cuenta-tab:hover {
            background:#f7f7f7;
        }

        .cuenta-tab.active {
            background:var(--red);
            color:#fff;
        }

        .cuenta-logout {
            margin-top:8px;
            border:1px solid #fecaca;
            background:#fff;
            color:var(--red);
            padding:10px 14px;
            border-radius:8px;
            text-align:left;
            cursor:pointer;
            font:600 13px "DM Sans",sans-serif;
        }

        /* Selector rápido igual al administrador */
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

        @media(max-width:820px) {
            .cuenta-grid {
                grid-template-columns:1fr;
            }
        }

        @media(max-width:600px) {
            .barra-superior {
                padding:15px;
            }
        }
    </style>
</head>

<body>

<header style="height:64px;background:var(--black);color:#fff;display:flex;justify-content:space-between;align-items:center;padding:0 5%;">

    <a href="<%=ctx%>/index.html">
        <img src="<%=ctx%>/images/logo-bros-chicken.jpg"
             alt="BROS Chicken" style="height:44px;">
    </a>

    <strong style="font:700 18px 'Oswald',sans-serif;">
        MI CUENTA
    </strong>

</header>

<!-- BARRA SUPERIOR Y SELECTOR DE ROLES -->
<div class="barra-superior">

    <h3>Mi cuenta</h3>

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

<section class="section" style="min-height:80vh;background:#f7f7f7;">

    <% if (!vistaPrevia) { %>
        <a href="<%=ctx%>/index.html">
            ← Volver a la tienda
        </a>
    <% } else { %>
        <a href="<%=ctx%>/admin/admin.jsp"
           style="color:var(--red);font-weight:bold;text-decoration:none;">
            ← Volver al administrador
        </a>
    <% } %>

    <div class="panel" style="padding:22px 26px;margin:24px 0;display:flex;align-items:center;gap:16px;">

        <div style="width:54px;height:54px;border-radius:50%;background:var(--red);color:#fff;display:flex;align-items:center;justify-content:center;font-weight:bold;">
            <%=iniciales%>
        </div>

        <div>
            <h2 style="margin:0;font:700 24px 'Oswald',sans-serif;">
                <%=nombreCompleto%>
            </h2>

            <div style="font-size:13px;color:#666;margin-top:4px;">
                <%=usuario.getCorreo()%>
            </div>
        </div>

    </div>

    <div class="cuenta-grid">

        <aside class="cuenta-nav">

            <button class="cuenta-tab active" onclick="verTabCuenta('pedidos')">
                Mis pedidos
            </button>

            <button class="cuenta-tab" onclick="verTabCuenta('direcciones')">
                Direcciones
            </button>

            <button class="cuenta-tab" onclick="verTabCuenta('info')">
                Mi información
            </button>

            <button class="cuenta-tab" onclick="verTabCuenta('seguridad')">
                Seguridad
            </button>

            <% if (!vistaPrevia) { %>

                <button class="cuenta-logout" onclick="cerrarSesionCuenta()">
                    Cerrar sesión
                </button>

            <% } else { %>

                <a href="<%=ctx%>/admin/admin.jsp"
                   style="margin-top:8px;padding:10px 14px;color:var(--red);font-weight:bold;text-decoration:none;">
                    Volver al administrador
                </a>

            <% } %>

        </aside>

        <main>

            <div id="vistaPedidos" class="panel">

                <div class="panel-head">
                    <div>
                        <h3>Mis pedidos</h3>
                        <p>Aquí aparecerá el historial de tus compras.</p>
                    </div>
                </div>

                <div style="padding:20px;text-align:center;color:#777;">
                    Todavía no tienes pedidos registrados.
                </div>

            </div>

            <div id="vistaDirs" class="panel" style="display:none;padding:25px;">
                <h3>Direcciones de entrega</h3>
                <p>Próximamente podrás administrar tus direcciones.</p>
            </div>

            <div id="vistaInfo" class="panel" style="display:none;padding:25px;">

                <h3>Mi información</h3>

                <div class="campo">
                    <label>Nombres</label>
                    <input type="text" value="<%=usuario.getNombre()%>" readonly>
                </div>

                <div class="campo">
                    <label>Apellidos</label>
                    <input type="text" value="<%=usuario.getApellido()%>" readonly>
                </div>

                <div class="campo">
                    <label>Correo</label>
                    <input type="email" value="<%=usuario.getCorreo()%>" readonly>
                </div>

                <div class="campo">
                    <label>Rol</label>
                    <input type="text" value="<%=usuario.getRolNombre()%>" readonly>
                </div>

            </div>

            <div id="vistaSeg" class="panel" style="display:none;padding:25px;">
                <h3>Seguridad</h3>
                <p>Próximamente podrás cambiar tu contraseña.</p>
            </div>

        </main>

    </div>

</section>

<script>
function verTabCuenta(tab) {

    const vistas = {
        pedidos: 'vistaPedidos',
        direcciones: 'vistaDirs',
        info: 'vistaInfo',
        seguridad: 'vistaSeg'
    };

    Object.keys(vistas).forEach(function(key) {
        document.getElementById(vistas[key]).style.display =
            key === tab ? '' : 'none';
    });

    document.querySelectorAll('.cuenta-tab').forEach(function(btn, index) {
        btn.classList.toggle('active',
            ['pedidos', 'direcciones', 'info', 'seguridad'][index] === tab);
    });
}

function cerrarSesionCuenta() {
    window.location.href = '<%=ctx%>/logout';
}

/* SELECTOR RÁPIDO DE ROLES */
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
