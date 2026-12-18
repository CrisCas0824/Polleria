
<%@page import="entidades.persona"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    persona usuario = (persona) session.getAttribute("persona");

    if (usuario == null || !"ADMIN".equals(usuario.getRolCodigo())) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    String nombre = "Andrea";
    String apellido = "Mendoza";
    String iniciales = "AM";
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>BROS Chicken | Dashboard Técnico</title>
<style>
*{margin:0;padding:0;box-sizing:border-box;font-family:"Segoe UI",Arial,sans-serif}
body{background:#f4f6f9;color:#273142}
.layout{display:flex;min-height:100vh}
.sidebar{width:255px;min-height:100vh;background:#202631;color:white;padding:24px 17px;display:flex;flex-direction:column;flex-shrink:0}
.logo{text-align:center;padding:12px 0 28px;border-bottom:1px solid #39414e}
.logo h2{color:#e04449;font-size:23px;letter-spacing:2px}
.logo p{color:#aeb6c2;font-size:10px;letter-spacing:2px;margin-top:6px}
.perfil{display:flex;align-items:center;gap:12px;padding:23px 5px;border-bottom:1px solid #39414e}
.avatar{width:43px;height:43px;border-radius:50%;background:#c9363d;display:flex;justify-content:center;align-items:center;font-weight:bold;color:white}
.perfil h4{font-size:13px}
.perfil p{font-size:11px;color:#aeb6c2;margin-top:4px}
.menu-titulo{font-size:10px;color:#8792a2;letter-spacing:1px;font-weight:bold;margin:27px 10px 12px}
.menu a{display:flex;align-items:center;padding:13px 12px;margin-bottom:5px;color:#c7cdd6;text-decoration:none;border-radius:7px;font-size:13px}
.menu a:hover{background:#343e4c;color:white}
.menu a.activo{background:#c9363d;color:white}
.cerrar{margin-top:auto;padding-top:22px;border-top:1px solid #39414e}
.cerrar a{display:block;padding:12px;color:#ff8589;text-decoration:none;font-size:13px;border-radius:7px}
.contenido{flex:1;min-width:0}
.barra-superior{background:white;padding:16px 30px;display:flex;justify-content:space-between;align-items:center;gap:20px;border-bottom:1px solid #e5e8ed;flex-wrap:wrap}
.barra-superior h3{font-size:16px}
.datos-superiores{display:flex;align-items:center;gap:18px;flex-wrap:wrap}
.usuario-superior{display:flex;align-items:center;gap:9px}
.avatar-superior{width:36px;height:36px;border-radius:50%;background:#c9363d;color:white;display:flex;align-items:center;justify-content:center;font-weight:bold;font-size:12px}
.usuario-superior strong{display:block;font-size:12px}
.usuario-superior small{display:block;color:#7b8492;font-size:11px;margin-top:3px}
.selector-rol{display:flex;flex-direction:column;gap:5px}
.selector-rol label{font-size:10px;font-weight:bold;color:#7b8492}
.selector-rol select{padding:9px 12px;border:1px solid #dce1e8;border-radius:6px;background:white;color:#273142;min-width:190px;cursor:pointer}
.principal{padding:32px}
.pantalla{display:none}
.pantalla.activa{display:block}
.bienvenida{margin-bottom:27px}
.bienvenida h1{font-size:25px;margin-bottom:8px}
.bienvenida p{font-size:13px;color:#7d8795}
.tarjetas{display:grid;grid-template-columns:repeat(4,1fr);gap:17px;margin-bottom:25px}
.tarjeta{background:white;padding:21px;border:1px solid #e6e9ee;border-radius:10px}
.tarjeta .titulo{font-size:12px;color:#7d8795}
.tarjeta h2{font-size:29px;margin:13px 0 6px}
.tarjeta small{font-size:11px;color:#929aa6}
.linea{width:35px;height:4px;background:#c9363d;border-radius:5px;margin-bottom:15px}
.columnas{display:grid;grid-template-columns:1.2fr 1fr;gap:20px}
.panel{background:white;padding:24px;border:1px solid #e6e9ee;border-radius:10px;margin-bottom:22px}
.panel h3{font-size:15px;margin-bottom:7px}
.descripcion{color:#89929e;font-size:11px;margin-bottom:20px}
.servicio{display:flex;justify-content:space-between;align-items:center;padding:14px 0;border-bottom:1px solid #edf0f3;font-size:12px;gap:10px}
.servicio:last-child{border-bottom:none}
.estado{background:#e5f5ec;color:#258653;padding:6px 10px;border-radius:20px;font-size:10px}
.tabla-contenedor{overflow-x:auto}
table{width:100%;border-collapse:collapse;font-size:12px;min-width:550px}
thead{background:#f5f6f8}
th{text-align:left;color:#697483;font-weight:600;padding:14px}
td{padding:15px 14px;border-bottom:1px solid #edf0f3;color:#465160}
.etiqueta-rol{background:#fcebec;color:#bd363b;padding:5px 9px;border-radius:5px;font-size:10px}
.sede-card{background:white;border:1px solid #e6e9ee;border-radius:10px;padding:23px}
.sede-card h3{font-size:15px;margin-bottom:9px}
.sede-card p{color:#7d8795;font-size:12px}
.sede-card h2{font-size:30px;margin:18px 0 5px}
.sedes-grid{display:grid;grid-template-columns:repeat(3,1fr);gap:17px}
.pie{text-align:center;color:#9aa2ad;font-size:11px;margin-top:25px}
@media(max-width:1050px){.tarjetas{grid-template-columns:repeat(2,1fr)}.sedes-grid{grid-template-columns:1fr}}
@media(max-width:750px){.layout{flex-direction:column}.sidebar{width:100%;min-height:auto}.cerrar{margin-top:15px}.columnas{grid-template-columns:1fr}.principal{padding:18px}}
@media(max-width:480px){.tarjetas{grid-template-columns:1fr}.barra-superior{padding:15px}}
</style>
</head>
<body>

<div class="layout">

<aside class="sidebar">
    <div class="logo">
        <h2>BROS CHICKEN</h2>
        <p>SISTEMA CENTRAL</p>
    </div>

    <div class="perfil">
        <div class="avatar"><%=iniciales%></div>
        <div>
            <h4><%=nombre%> <%=apellido%></h4>
            <p>Administrador</p>
        </div>
    </div>

    <div class="menu-titulo">MENÚ PRINCIPAL</div>

    <nav class="menu">
        <a href="#" class="activo" data-pantalla="dashboard">Dashboard técnico</a>
        <a href="#" data-pantalla="usuarios">Usuarios y roles</a>
        <a href="#" data-pantalla="sedes">Sedes</a>
        <a href="#" data-pantalla="configuracion">Configuración y auditoría</a>
    </nav>

    <div class="cerrar">
        <a href="<%=ctx%>/logout"
           onclick="return confirm('¿Deseas cerrar tu sesión?');">
            Cerrar sesión
        </a>
    </div>
</aside>

<main class="contenido">

    <div class="barra-superior">
        <h3 id="tituloPagina">Dashboard Técnico</h3>

        <div class="datos-superiores">
            <div class="usuario-superior">
                <div class="avatar-superior">AM</div>
                <div>
                    <strong>Andrea Mendoza</strong>
                    <small>Administrador</small>
                </div>
            </div>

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
        </div>
    </div>

    <div class="principal">

        <!-- DASHBOARD -->
        <section id="dashboard" class="pantalla activa">
            <div class="bienvenida">
                <h1>Buenos días, Andrea</h1>
                <p>Administrador · Todas las sedes.</p>
            </div>

            <div class="tarjetas">
                <div class="tarjeta">
                    <div class="linea"></div>
                    <span class="titulo">Usuarios registrados</span>
                    <h2>14</h2>
                    <small>Usuarios y roles del sistema</small>
                </div>
                <div class="tarjeta">
                    <div class="linea"></div>
                    <span class="titulo">Usuarios activos</span>
                    <h2>14</h2>
                    <small>Accesos habilitados</small>
                </div>
                <div class="tarjeta">
                    <div class="linea"></div>
                    <span class="titulo">Sedes operativas</span>
                    <h2>3</h2>
                    <small>Locales registrados</small>
                </div>
                <div class="tarjeta">
                    <div class="linea"></div>
                    <span class="titulo">Servicios</span>
                    <h2>4 / 4</h2>
                    <small>Entorno de demostración</small>
                </div>
            </div>

            <div class="columnas">
                <div class="panel">
                    <h3>Configuración técnica del sistema</h3>
                    <p class="descripcion">Estado general de los servicios de la aplicación.</p>
                    <div class="servicio"><strong>Aplicación web</strong><span class="estado">Operativo</span></div>
                    <div class="servicio"><strong>Control de accesos</strong><span class="estado">Operativo</span></div>
                    <div class="servicio"><strong>Monitor KDS</strong><span class="estado">Simulación local</span></div>
                    <div class="servicio"><strong>Comprobantes demo</strong><span class="estado">Simulación local</span></div>
                </div>

                <div class="panel">
                    <h3>Configuración y auditoría</h3>
                    <p class="descripcion">Opciones técnicas del sistema.</p>
                    <div class="servicio"><strong>Usuarios y roles</strong><span>Administración</span></div>
                    <div class="servicio"><strong>Sedes</strong><span>Locales registrados</span></div>
                    <div class="servicio"><strong>Seguridad y servicios</strong><span>Configuración</span></div>
                </div>
            </div>
        </section>

        <!-- USUARIOS Y ROLES -->
        <section id="usuarios" class="pantalla">
            <div class="bienvenida">
                <h1>Usuarios y roles</h1>
                <p>Consulta de los perfiles y roles disponibles en el sistema.</p>
            </div>

            <div class="tarjetas">
                <div class="tarjeta"><div class="linea"></div><span class="titulo">Usuarios registrados</span><h2>14</h2><small>Datos de demostración</small></div>
                <div class="tarjeta"><div class="linea"></div><span class="titulo">Usuarios activos</span><h2>14</h2><small>Datos de demostración</small></div>
                <div class="tarjeta"><div class="linea"></div><span class="titulo">Roles del sistema</span><h2>7</h2><small>Perfiles disponibles</small></div>
                <div class="tarjeta"><div class="linea"></div><span class="titulo">Accesos</span><h2>Habilitados</h2><small>Control por rol</small></div>
            </div>

            <div class="panel">
                <h3>Roles registrados en el sistema</h3>
                <p class="descripcion">Perfiles disponibles para ingresar a BROS Chicken.</p>
                <div class="tabla-contenedor">
                    <table>
                        <thead><tr><th>N.º</th><th>Rol</th><th>Código</th><th>Acceso</th></tr></thead>
                        <tbody>
                            <tr><td>01</td><td>Administrador</td><td>ADMIN</td><td><span class="etiqueta-rol">Habilitado</span></td></tr>
                            <tr><td>02</td><td>Gerente</td><td>GERENTE</td><td><span class="etiqueta-rol">Habilitado</span></td></tr>
                            <tr><td>03</td><td>Cajero</td><td>CAJERO</td><td><span class="etiqueta-rol">Habilitado</span></td></tr>
                            <tr><td>04</td><td>Mesero</td><td>MESERO</td><td><span class="etiqueta-rol">Habilitado</span></td></tr>
                            <tr><td>05</td><td>Cocina</td><td>COCINA</td><td><span class="etiqueta-rol">Habilitado</span></td></tr>
                            <tr><td>06</td><td>Repartidor</td><td>REPARTIDOR</td><td><span class="etiqueta-rol">Habilitado</span></td></tr>
                            <tr><td>07</td><td>Cliente</td><td>CLIENTE</td><td><span class="etiqueta-rol">Habilitado</span></td></tr>
                        </tbody>
                    </table>
                </div>
            </div>
        </section>

        <!-- SEDES -->
        <section id="sedes" class="pantalla">
            <div class="bienvenida">
                <h1>Sedes</h1>
                <p>Configuración de locales y distribución de mesas.</p>
            </div>

            <div class="sedes-grid">
                <div class="sede-card"><h3>La Victoria</h3><p>Sede Principal</p><h2>12</h2><p>Mesas registradas</p><br><span class="estado">Sede principal</span></div>
                <div class="sede-card"><h3>Ferreñafe</h3><p>Sede secundaria</p><h2>10</h2><p>Mesas registradas</p><br><span class="estado">Registrada</span></div>
                <div class="sede-card"><h3>Lambayeque</h3><p>Sede secundaria</p><h2>8</h2><p>Mesas registradas</p><br><span class="estado">Registrada</span></div>
            </div>

            <div class="panel" style="margin-top:22px">
                <h3>Configuración de mesas</h3>
                <p class="descripcion">Distribución de mesas por sede.</p>
                <div class="tabla-contenedor">
                    <table>
                        <thead><tr><th>Sede</th><th>Tipo</th><th>Cantidad de mesas</th></tr></thead>
                        <tbody>
                            <tr><td>La Victoria</td><td>Principal</td><td>12</td></tr>
                            <tr><td>Ferreñafe</td><td>Secundaria</td><td>10</td></tr>
                            <tr><td>Lambayeque</td><td>Secundaria</td><td>8</td></tr>
                        </tbody>
                    </table>
                </div>
            </div>
        </section>

        <!-- CONFIGURACIÓN Y AUDITORÍA -->
        <section id="configuracion" class="pantalla">
            <div class="bienvenida">
                <h1>Configuración y auditoría</h1>
                <p>Configuración técnica y registro de accesos al sistema.</p>
            </div>

            <div class="panel">
                <h3>Configuración de mesas y registro de accesos</h3>
                <p class="descripcion">Auditoría técnica · Sesión demo</p>
                <div class="sedes-grid">
                    <div class="sede-card"><h3>La Victoria</h3><h2>12</h2><p>Mesas · Sede Principal</p></div>
                    <div class="sede-card"><h3>Ferreñafe</h3><h2>10</h2><p>Mesas</p></div>
                    <div class="sede-card"><h3>Lambayeque</h3><h2>8</h2><p>Mesas</p></div>
                </div>
            </div>

            <div class="panel">
                <h3>Registro de accesos</h3>
                <p class="descripcion">Historial de eventos técnicos de demostración.</p>
                <div class="tabla-contenedor">
                    <table>
                        <thead><tr><th>Fecha y hora</th><th>Usuario</th><th>Sede</th><th>Evento técnico</th></tr></thead>
                        <tbody>
                            <tr><td>18/12/2026, 10:31:25 a. m.</td><td>Administrador</td><td>La Victoria</td><td>Acceso Demo · Administrador</td></tr>
                            <tr><td>18/12/2026, 10:31:21 a. m.</td><td>Sistema demo</td><td>La Victoria</td><td>Servicios operativos · Sesión iniciada</td></tr>
                        </tbody>
                    </table>
                </div>
            </div>

            <div class="panel">
                <h3>Estado de los servicios</h3>
                <div class="servicio"><strong>Aplicación web</strong><span class="estado">Operativo</span></div>
                <div class="servicio"><strong>Control de accesos</strong><span class="estado">Operativo</span></div>
                <div class="servicio"><strong>Monitor KDS</strong><span class="estado">Simulación local</span></div>
                <div class="servicio"><strong>Comprobantes demo</strong><span class="estado">Simulación local</span></div>
            </div>
        </section>

        <div class="pie">BROS Chicken © 2026 - Panel de administración</div>
    </div>
</main>
</div>

<script>
const enlaces = document.querySelectorAll(".menu a");
const pantallas = document.querySelectorAll(".pantalla");
const titulo = document.getElementById("tituloPagina");

const nombres = {
    dashboard: "Dashboard Técnico",
    usuarios: "Usuarios y roles",
    sedes: "Sedes",
    configuracion: "Configuración y auditoría"
};

enlaces.forEach(enlace => {
    enlace.addEventListener("click", function(event) {
        event.preventDefault();

        const destino = this.dataset.pantalla;

        pantallas.forEach(p => p.classList.remove("activa"));
        enlaces.forEach(a => a.classList.remove("activo"));

        document.getElementById(destino).classList.add("activa");
        this.classList.add("activo");
        titulo.textContent = nombres[destino];
    });
});

/* SELECTOR RÁPIDO DE ROLES */
document.getElementById("selectorRoles").addEventListener("change", function() {
    const rol = this.value;

    if (rol === "") return;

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
</script>

</body>
</html>