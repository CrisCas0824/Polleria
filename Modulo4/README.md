# Brasas Chicken - Módulo 4

## Persona 4: Delivery, Caja, Pagos y Comprobantes

Proyecto web Java (Servlets + JSP + JPA/Hibernate + MySQL) en formato Maven.

## Requisitos

1. NetBeans y Java 21.
2. MySQL 8 / MariaDB corriendo localmente.
3. Base `brasas_chicken` cargada con las tablas del proyecto.
4. Ejecutar los scripts:

   ```bash
   mysql -u root -p < sql/modulo4_persona4_schema.sql
   mysql -u root -p < sql/modulo4_seed.sql
   ```

5. Configuración de conexión en `src/main/resources/META-INF/persistence.xml`.

## Ejecutar

```bash
cd C:\xampp\htdocs\Polleria\Modulo4
C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd jetty:run
```

Abrir:

- `http://localhost:8080/brasas/delivery`
- `http://localhost:8080/brasas/caja`
- `http://localhost:8080/brasas/comprobantes`

## Flujo del Módulo 4

- Despacho: SIN_ASIGNAR → ASIGNADO → EN_RUTA → ENTREGADO.
- Caja: apertura → cobro → cierre/arqueo; una caja abierta por sede.
- Pago: EFECTIVO, YAPE, PLIN o TARJETA.
- Comprobante: BOLETA o FACTURA con IGV 18 %, correlativo bloqueado y anulación.
- Tablas principales paginadas con 10 registros por página.
