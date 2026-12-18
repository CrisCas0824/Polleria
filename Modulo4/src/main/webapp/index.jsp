<%@ page contentType="text/html;charset=UTF-8" %>
<%
  request.setAttribute("titulo", "Panel del Módulo");
  request.setAttribute("etiqueta", "Módulo 4 · Delivery · Caja · Pagos · Comprobantes");
  request.setAttribute("activo", "inicio");
  request.setAttribute("nDespachos", 0);
  request.setAttribute("nAlertas", 0);
%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Módulo 4 · Brasas Chicken</title>
  <link rel="stylesheet" href="css/estilo.css">
</head>
<body>
<%@ include file="WEB-INF/jsp/nav.jspf" %>

  <section class="metric-grid">
    <article class="metric-card">
      <span class="metric-icon">🛵</span>
      <span>Persona 4</span>
      <strong>Despachos</strong>
      <small>asignación y flujo del repartidor</small>
    </article>
    <article class="metric-card">
      <span class="metric-icon">📦</span>
      <span>Persona 4</span>
      <strong>Caja y pagos</strong>
      <small>apertura, cobro y cierre</small>
    </article>
    <article class="metric-card">
      <span class="metric-icon">🔎</span>
      <span>Persona 4</span>
      <strong>Comprobantes</strong>
      <small>boletas, facturas y anulación</small>
    </article>
    <article class="metric-card">
      <span class="metric-icon">⚙️</span>
      <span>Stack</span>
      <strong>JPA</strong>
      <small>Servlets + JSP + Hibernate + MySQL</small>
    </article>
  </section>

  <section class="panel">
    <div class="panel-head">
      <div>
        <h2>Bienvenido al Módulo 4</h2>
        <small>Delivery, caja, cobros y comprobantes de la Persona 4</small>
      </div>
      <span class="kicker">Brasas Chicken</span>
    </div>
    <div class="panel-body">
      <div class="stock-alerts module-links">
        <a href="delivery">
          <div class="alert-item">
            <div><b>🛵 Logística de despacho</b><small>asignar repartidor · EN_RUTA · ENTREGADO</small></div>
            <span class="n">→</span>
          </div>
        </a>
        <a href="caja">
          <div class="alert-item ok">
            <div><b>💵 Caja y pagos</b><small>apertura · cobro · cierre/arqueo</small></div>
            <span class="n">→</span>
          </div>
        </a>
        <a href="comprobantes">
          <div class="alert-item">
            <div><b>🧾 Comprobantes</b><small>boleta · factura · anulación</small></div>
            <span class="n">→</span>
          </div>
        </a>
      </div>
    </div>
  </section>

<%@ include file="WEB-INF/jsp/fin.jspf" %>
</body>
</html>
