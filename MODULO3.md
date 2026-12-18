# Módulo 3 · Mesas, salón y cocina

## Abrir en NetBeans

1. En Archivo → Abrir proyecto, selecciona la carpeta Polleria que contiene el pom.xml principal. Usa el JDK 21 o 17 para Maven. La versión objetivo del código es Java 17.
2. Comprueba que MySQL tenga el esquema brasas_chicken del equipo. Si no tienes la base, importa pruebas/brasas-chicken-inicial.sql una sola vez en una instancia vacía. Si partes del archivo practica.sql, trabaja con una copia y cambia el nombre del esquema en CREATE DATABASE y USE. Solo importa en una instancia vacía. Si ya existe, verifica sus tablas y evita volver a ejecutar la carga inicial.
3. El proyecto usa localhost y el puerto 3306 de MySQL. Ajusta las propiedades spring.datasource.username y spring.datasource.password en src/main/resources/application-local.properties si corresponde. Git ignora este archivo. No compartas contraseñas.
4. Solo en tu entorno local de pruebas, agrega estas propiedades a application-local.properties. Sustituye los dos valores de ejemplo por claves distintas de al menos 10 caracteres. Mantén el archivo fuera de Git.

```properties
spring.profiles.active=salon-demo
salon.demo.mesero=TU_CLAVE_PARA_MESERO
salon.demo.cocina=TU_CLAVE_PARA_COCINA
salon.demo.mostrar-accesos=true
```

5. En NetBeans ejecuta ProyectoPolleriaApplication o usa `mvn spring-boot:run` desde la carpeta principal con JAVA_HOME apuntando al JDK. Abre http://127.0.0.1:8080/salon/index.html en dos pestañas nuevas. Elige Mesero o Cocinero y pulsa Iniciar sesión. La opción mostrar-accesos expone las dos claves de demostración a cualquiera que abra la aplicación local. Utiliza claves exclusivas de práctica. Ponla en false para ocultarlas y deshabilitar su consulta. Si duplicas una pestaña con sesión abierta, el navegador puede copiar esa sesión.

El perfil salon-demo limita el servidor al equipo local y ejecuta salon-demo.sql al arrancar. Usa una copia de desarrollo de brasas_chicken con al menos una sede activa y las tablas de practica.sql. El script agrega los roles y empleados de prueba que falten, sin reemplazar personas existentes. Las claves de prueba solo se validan en la configuración local. La columna contrasena contiene una marca de cuenta provisional. No importes estas cuentas en producción.

La sesión dura dos horas y se invalida al cerrar sesión o reiniciar Java. Para desactivar el acceso de prueba, quita el perfil y las claves y reinicia la aplicación. Sin el perfil de práctica se usa el inicio de sesión general de login.html con empleados activos de la sede. Para preparar una base del equipo que ya tiene las tablas principales, ejecuta solo src/main/resources/salon-v2.sql en ese esquema antes del primer uso. No importa los usuarios de demostración.

## Probar el flujo

Los dos empleados de prueba se asignan a la primera sede activa. Java comprueba el rol y la sede antes de cada acción.

1. Selecciona una mesa libre, pulsa Agregar productos y añade un pollo entero. Escribe una nota y pulsa Enviar a cocina.
2. En cocina, pulsa Iniciar preparación y Marcar listo. El filtro muestra toda la comanda si contiene algún producto de la categoría. La vista activa consulta los cambios cada cuatro segundos.
3. Vuelve a Mesas. La mesa azul tiene un pedido listo. Pulsa Marcar entregado. Agrega una chicha y repite el proceso. Con los precios iniciales el total será S/ 76.
4. Solicitar cuenta a caja activa cuentaSolicitada y bloquea nuevas comandas. La mesa se libera cuando caja cierra la operación. El cobro queda fuera de este módulo.

## Funciones y decisiones de la versión de práctica

- Una mesa está ocupada cuando tiene una operación de salón abierta. Se registra el empleado autenticado al confirmar el primer pedido. Las mesas antiguas sin empleado se mantienen sin asignación. La hora mostrada en mesas unidas se refiere a la cuenta común.
- Unir cuentas combina dos cuentas abiertas en la misma sede. Separar mesa devuelve los pedidos a una cuenta propia según su mesa de origen. No se divide un plato entre comensales. Una cuenta enviada a caja ya no se modifica.
- El precio se consulta en MySQL al enviar el pedido. El servidor descuenta existencias dentro de la misma transacción y recalcula el total a partir de los subtotales vigentes. Si falla una línea, revierte todo. Retirar una línea pendiente o anular un pedido no entregado exige un motivo de 8 a 200 caracteres y registra empleado y fecha. Solo se repone stock descontado por esta versión.
- Para un recojo, pulsa Recojos y Nuevo recojo, escribe el nombre y agrega productos. Las cremas se asignan a los alimentos de ese envío. Si dos platos llevan distintas cremas, envíalos por separado. Los borradores son locales y se pierden al recargar la página.
- Reservas muestra por defecto las del día en Lima. Todas las fechas incluye reservas antiguas sin ficha. Gestionar reserva permite editar, registrar llegada o cancelar. Se bloquea la mesa desde la reserva hasta recibir o cancelar. El historial muestra los últimos 200 movimientos registrados desde la actualización.
- Cocina consulta cada cuatro segundos. Activa el sonido con el botón del panel. El navegador puede limitar los avisos en segundo plano. Los tiempos cambian a amarillo a los 10 minutos y rojo a los 20. Los turnos de prueba son mañana de 00 a 12, tarde de 12 a 18 y noche de 18 a 24, según la hora del servidor MySQL. La cuenta de entregas parte del registro de esta versión.
- Para imprimir usa Ver precuenta. Solo incluye pedidos confirmados y no anulados. No emite comprobante fiscal.

## Integración con el equipo

El perfil salon-demo ejecuta salon-demo.sql y salon-v2.sql. Las tablas auxiliares son salon_reserva, salon_agenda, salon_atencion y salon_pedido. Para la entrega grupal se deben incorporar a las migraciones compartidas. No hay que cargar los usuarios demo en producción. La interfaz sigue la estructura HTML, CSS y JavaScript de la raíz del repositorio.

El proyecto raíz expone la interfaz OperacionService para consultar una venta y registrar el movimiento de inventario dentro de la transacción del módulo 2. Caja y comprobantes están integrados en la misma aplicación Spring Boot mediante CajaComprobanteService. Se utiliza el mismo servidor y la misma conexión MySQL para todos los módulos. El servidor de práctica de esta computadora usa MySQL 33863 y HTTP 18083. En otra instalación, por defecto son 3306 y 8080. Reiniciar el equipo detiene los procesos de práctica.

Caja admite las operaciones de salón y recojo creadas por un empleado al recibir cuentaSolicitada. El esquema requiere EFECTIVO provisional al crear la venta. El método real se confirma al cobrar. Los pedidos del portal web y delivery conservan su flujo. La sesión general utiliza la cookie de la aplicación. El formulario local de práctica permite probar simultáneamente dos roles con un token por pestaña.

## Contrato para desarrollo

Las solicitudes protegidas admiten la sesión general de POST /api/sesion/login o, en práctica local, Authorization Bearer con el token de POST /api/salon/sesion. Usa la sede del usuario. Los precios enviados desde el navegador no determinan el importe.

| Método y ruta | Uso |
|---|---|
| POST /api/operaciones/salon | Primer pedido. Enviar sede, mesa, personas, productos, nota y cremas. |
| POST /api/operaciones/recojo | Enviar mesa 0 y cliente además de los productos. |
| POST /api/operaciones/{id}/items | Agregar otro pedido a la cuenta. El campo operacion debe coincidir con el id. |
| GET /api/operaciones/{id} | Obtener OperacionDTO para la precuenta. |
| GET /api/cocina/pendientes | Detalles activos para cocina de la propia sede. |
| PATCH /api/pedidos/{id}/estado | Enviar estado PREPARANDO, LISTO o ENTREGADO en orden. |
| POST /api/pedidos/{id}/anular | Enviar motivo y, para retirar una línea, detalle con su identificador. |
| POST /api/salon/cuentas/{id}/mesas | Enviar mesa, destino y separar. |
| PUT /api/salon/cuentas/{id} | Solicitar el cobro tras entregar todo. |

Ejemplo de envío desde salón

```json
{"sede":1,"mesa":2,"personas":2,"productos":{"1":2},"nota":"Sin ensalada","cremas":["Ají"]}
```

Ejemplo del DTO de salón

```json
{"idOperacion":1,"idSede":1,"tipo":"SALON","estado":"ABIERTA","idCliente":null,"nombreCliente":null,"total":38,"items":[{"idProducto":1,"producto":"Cuarto de pollo con papas","cantidad":2,"precioUnitario":19,"nota":"Sin ensalada","cremas":"Ají"}]}
```

Ejemplo para la interfaz interna de delivery. El módulo 4 gestiona el envío, en este ejemplo 5 soles incluidos en el total.

```json
{"idOperacion":2,"idSede":1,"tipo":"DELIVERY","estado":"ABIERTA","idCliente":8,"nombreCliente":"Cliente de ejemplo","total":24,"items":[{"idProducto":1,"producto":"Cuarto de pollo con papas","cantidad":1,"precioUnitario":19,"nota":null,"cremas":null}]}
```

## Prueba repetible

Solo en una base desechable nueva con los datos iniciales. Configura las claves demo en application-local.properties y arranca la aplicación en el puerto 18084 con el perfil salon-demo y la base desechable. Desde la raíz, con Node 20 o superior, ejecuta `node pruebas/flujo.cjs --base-desechable`. La prueba registra ventas y reservas, valida anulaciones, inventario, unión, separación, recojo y entrega. Deja dos cuentas para cobro y una aún sin solicitar. Comprueba en caja que aparecen solo las dos solicitadas, cobra ambas y verifica que se libere la mesa.
