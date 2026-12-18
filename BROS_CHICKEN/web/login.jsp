<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Iniciar sesión | BRO'S CHICKEN</title>

    <style>
        * {
            box-sizing: border-box;
            margin: 0;
            padding: 0;
            font-family: Arial, sans-serif;
        }

        body {
            min-height: 100vh;
            display: flex;
            background: #fff;
        }

        .imagen {
            width: 50%;
            min-height: 100vh;
            background:
                linear-gradient(rgba(0,0,0,.25), rgba(0,0,0,.25)),
                url('<%=request.getContextPath()%>/imagenes/pollo_login.png')
                center center / cover no-repeat;
        }

        .contenedor {
            width: 50%;
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 35px;
        }

        .formulario {
            width: 100%;
            max-width: 440px;
        }

        h1 {
            color: #c62828;
            text-align: center;
            font-size: 32px;
            margin-bottom: 8px;
        }

        .subtitulo {
            text-align: center;
            color: #666;
            margin-bottom: 25px;
        }

        label {
            display: block;
            color: #333;
            font-weight: bold;
            margin-bottom: 8px;
        }

        input[type="email"],
        input[type="password"] {
            width: 100%;
            padding: 13px;
            border: 1px solid #ccc;
            border-radius: 7px;
            margin-bottom: 18px;
            font-size: 15px;
        }

        .titulo-roles {
            margin: 5px 0 12px;
        }

        .roles {
            display: grid;
            grid-template-columns: repeat(2, 1fr);
            gap: 10px;
            margin-bottom: 22px;
        }

        .opcion {
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 14px 10px;
            border: 2px solid #ddd;
            border-radius: 8px;
            background: #fff;
            color: #333;
            font-weight: bold;
            cursor: pointer;
            margin: 0;
            transition: .2s;
        }

        .opcion input {
            display: none;
        }

        .opcion:has(input:checked) {
            background: #c62828;
            border-color: #c62828;
            color: #fff;
        }

        .opcion:hover {
            border-color: #c62828;
        }

        button {
            width: 100%;
            padding: 14px;
            border: none;
            border-radius: 7px;
            background: #c62828;
            color: white;
            font-size: 16px;
            font-weight: bold;
            cursor: pointer;
            transition: .2s;
        }

        button:hover {
            background: #a51e1e;
        }

        .error {
            background: #ffe6e6;
            color: #b00020;
            border: 1px solid #e8aaaa;
            padding: 11px;
            border-radius: 7px;
            margin-bottom: 18px;
            text-align: center;
            font-size: 14px;
        }

        @media (max-width: 800px) {
            .imagen {
                display: none;
            }

            .contenedor {
                width: 100%;
                padding: 25px;
            }
        }

        @media (max-width: 400px) {
            .roles {
                grid-template-columns: 1fr;
            }
        }
    </style>
</head>

<body>

    <div class="imagen"></div>

    <main class="contenedor">
        <form class="formulario"
              action="<%=request.getContextPath()%>/login"
              method="POST">

            <h1>BRO'S CHICKEN</h1>
            <p class="subtitulo">Inicia sesión en tu cuenta</p>

            <% if ("1".equals(request.getParameter("error"))) { %>
                <div class="error">
                    Correo o contraseña incorrectos. Inténtalo nuevamente.
                </div>
            <% } else if ("rol".equals(request.getParameter("error"))) { %>
                <div class="error">
                    El usuario no pertenece al rol seleccionado.
                </div>
            <% } %>

            <label class="titulo-roles">Selecciona tu rol</label>

            <div class="roles">

                <label class="opcion">
                    <input type="radio" name="rol" value="ADMIN" required>
                    Administrador
                </label>

                <label class="opcion">
                    <input type="radio" name="rol" value="GERENTE">
                    Gerente
                </label>

                <label class="opcion">
                    <input type="radio" name="rol" value="CAJERO">
                    Cajero
                </label>

                <label class="opcion">
                    <input type="radio" name="rol" value="MESERO">
                    Mesero
                </label>

                <label class="opcion">
                    <input type="radio" name="rol" value="COCINA">
                    Cocina
                </label>

                <label class="opcion">
                    <input type="radio" name="rol" value="REPARTIDOR">
                    Repartidor
                </label>

                <label class="opcion">
                    <input type="radio" name="rol" value="CLIENTE">
                    Cliente
                </label>

            </div>

            <label for="correo">Correo electrónico</label>
            <input type="email" id="correo" name="correo"
                   placeholder="Ingrese su correo" required>

            <label for="clave">Contraseña</label>
            <input type="password" id="clave" name="clave"
                   placeholder="Ingrese su contraseña" required>

            <button type="submit">INICIAR SESIÓN</button>

        </form>
    </main>

</body>
</html>
