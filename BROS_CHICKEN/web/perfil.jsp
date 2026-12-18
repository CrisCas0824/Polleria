
<%@page import="entidades.persona"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    persona usuario = (persona) session.getAttribute("persona");

    if (usuario == null) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    String nombre = usuario.getNombre() == null ? "" : usuario.getNombre();
    String apellido = usuario.getApellido() == null ? "" : usuario.getApellido();
    String correo = usuario.getCorreo() == null ? "" : usuario.getCorreo();
    String rol = usuario.getRolNombre() == null ? usuario.getRolCodigo() : usuario.getRolNombre();

    String nombreCompleto = (nombre + " " + apellido).trim();

    String iniciales = "";
    if (!nombre.isEmpty()) iniciales += nombre.substring(0, 1).toUpperCase();
    if (!apellido.isEmpty()) iniciales += apellido.substring(0, 1).toUpperCase();
    if (iniciales.isEmpty()) iniciales = "U";
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>BROS Chicken | Mi Perfil</title>
    <link rel="stylesheet" href="<%=request.getContextPath()%>/css/estilos.css">
    <style>
        .perfil-container {
            max-width: 950px;
            margin: 35px auto;
            padding: 20px;
        }
        .perfil-card, .perfil-datos {
            background: white;
            border-radius: 12px;
            padding: 28px;
            box-shadow: 0 2px 10px rgba(0,0,0,.06);
            margin-bottom: 22px;
        }
        .perfil-card {
            display: flex;
            align-items: center;
            gap: 20px;
        }
        .perfil-avatar {
            width: 75px;
            height: 75px;
            border-radius: 50%;
            background: var(--red);
            color: white;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 24px;
            font-weight: bold;
        }
        .dato { margin-bottom: 18px; }
        .dato label {
            display: block;
            font-weight: bold;
            font-size: 13px;
            color: #777;
            margin-bottom: 6px;
        }
        .dato input {
            width: 100%;
            padding: 12px;
            border: 1px solid #ddd;
            border-radius: 7px;
            background: #f7f7f7;
            box-sizing: border-box;
        }
        .btn-cerrar {
            background: var(--red);
            color: white;
            border: none;
            border-radius: 7px;
            padding: 12px 20px;
            cursor: pointer;
            font-weight: bold;
        }
        @media(max-width:600px) {
            .perfil-card { flex-direction: column; align-items: flex-start; }
        }
    </style>
</head>
<body>

<header style="height:64px;background:var(--black);color:white;display:flex;justify-content:space-between;align-items:center;padding:0 5%;">
    <a href="<%=request.getContextPath()%>/index.html">
        <img src="<%=request.getContextPath()%>/images/logo-bros-chicken.jpg"
             alt="BROS Chicken" style="height:44px;">
    </a>
    <strong style="font:700 18px 'Oswald',sans-serif;">MI PERFIL</strong>
    <span></span>
</header>

<section class="perfil-container">

    <div class="perfil-card">
        <div class="perfil-avatar"><%=iniciales%></div>
        <div>
            <h2 style="margin:0;font:700 25px 'Oswald',sans-serif;">
                <%=nombreCompleto%>
            </h2>
            <p style="color:#777;"><%=correo%></p>
            <span style="color:var(--red);font-weight:bold;"><%=rol%></span>
        </div>
    </div>

    <div class="perfil-datos">
        <h3>Mi información personal</h3>

        <div class="dato">
            <label>Nombres</label>
            <input type="text" value="<%=nombre%>" readonly>
        </div>

        <div class="dato">
            <label>Apellidos</label>
            <input type="text" value="<%=apellido%>" readonly>
        </div>

        <div class="dato">
            <label>Correo electrónico</label>
            <input type="email" value="<%=correo%>" readonly>
        </div>

        <div class="dato">
            <label>Tipo de usuario</label>
            <input type="text" value="<%=rol%>" readonly>
        </div>

        <button class="btn-cerrar"
                onclick="window.location.href='<%=request.getContextPath()%>/logout'">
            Cerrar sesión
        </button>
    </div>

</section>
</body>
</html>