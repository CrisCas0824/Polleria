<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%
  request.setAttribute("titulo", "Comprobantes");
  request.setAttribute("etiqueta", "Módulo 4 · Persona 4");
  request.setAttribute("activo", "comprobantes");
%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Comprobantes · Brasas Chicken</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilo.css">
</head>
<body>
<%@ include file="nav.jspf" %>

  <c:if test="${not empty mensaje}"><div class="msg ok">✓ ${mensaje}</div></c:if>
  <c:if test="${not empty error}"><div class="msg err">✕ ${error}</div></c:if>

  <section class="metric-grid">
    <article class="metric-card">
      <span class="metric-icon">🧾</span>
      <span>Pagos sin comprobante</span>
      <strong>${totalPendientes}</strong>
      <small>pendientes de emisión</small>
    </article>
    <article class="metric-card">
      <span class="metric-icon">📄</span>
      <span>Comprobantes emitidos</span>
      <strong>${totalComprobantes}</strong>
      <small>boletas y facturas</small>
    </article>
    <article class="metric-card">
      <span class="metric-icon">💱</span>
      <span>IGV aplicado</span>
      <strong>18%</strong>
      <small>cálculo interno</small>
    </article>
    <article class="metric-card">
      <span class="metric-icon">🔢</span>
      <span>Correlativo</span>
      <strong>Seguro</strong>
      <small>bloqueo transaccional</small>
    </article>
  </section>

  <section class="panel">
    <div class="panel-head">
      <div>
        <h2>Pagos pendientes de comprobante</h2>
        <small>máximo 10 pagos por página</small>
      </div>
      <span class="kicker">Emitir</span>
    </div>
    <div class="table-wrap">
      <table>
        <thead><tr>
          <th>#Pago</th><th>Operación</th><th>Cliente</th><th>Total</th>
          <th>Tipo / documento</th><th>Acción</th>
        </tr></thead>
        <tbody>
        <c:forEach var="p" items="${pendientes}">
          <tr>
            <td><b>${p.idPago}</b></td>
            <td>#${p.operacion.idOperacion}</td>
            <td>${p.operacion.nombreCliente}</td>
            <td class="precio">S/ <fmt:formatNumber value="${p.total}" minFractionDigits="2"/></td>
            <td colspan="2">
              <form method="post" action="${pageContext.request.contextPath}/comprobantes?accion=emitir"
                    class="comprobante-form">
                <input type="hidden" name="idPago" value="${p.idPago}">
                <select name="tipoComprobante" required>
                  <option value="BOLETA">BOLETA</option>
                  <option value="FACTURA">FACTURA</option>
                </select>
                <input type="text" name="docCliente" maxlength="11"
                       pattern="[0-9]{8}|[0-9]{11}" placeholder="DNI 8 / RUC 11">
                <button class="btn btn-primary btn-mini">Emitir</button>
              </form>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty pendientes}">
          <tr><td colspan="6"><div class="empty">Todos los pagos tienen comprobante.</div></td></tr>
        </c:if>
        </tbody>
      </table>
    </div>
    <c:if test="${totalPaginasPendientes > 1}">
      <div class="pagination">
        <c:forEach var="p" begin="1" end="${totalPaginasPendientes}">
          <a href="${pageContext.request.contextPath}/comprobantes?pendientePagina=${p}&comprobantePagina=${comprobantePagina}"
             class="${p == pendientePagina ? 'active' : ''}">${p}</a>
        </c:forEach>
      </div>
    </c:if>
  </section>

  <section class="panel">
    <div class="panel-head">
      <div>
        <h2>Comprobantes emitidos</h2>
        <small>máximo 10 comprobantes por página</small>
      </div>
      <span class="kicker">Historial</span>
    </div>
    <div class="table-wrap">
      <table>
        <thead><tr>
          <th>Serie / número</th><th>Tipo</th><th>Fecha</th><th>Subtotal</th>
          <th>IGV</th><th>Total</th><th>Estado</th><th>Acción</th>
        </tr></thead>
        <tbody>
        <c:forEach var="c" items="${comprobantes}">
          <tr>
            <td><b>${c.serie}-${c.numero}</b></td>
            <td>${c.tipoComprobante}</td>
            <td><fmt:formatDate value="${c.fechaEmision}" pattern="dd/MM/yy HH:mm"/></td>
            <td>S/ <fmt:formatNumber value="${c.subtotal}" minFractionDigits="2"/></td>
            <td>S/ <fmt:formatNumber value="${c.igv}" minFractionDigits="2"/></td>
            <td class="precio">S/ <fmt:formatNumber value="${c.total}" minFractionDigits="2"/></td>
            <td>
              <span class="status ${c.estado == 'EMITIDO' ? 'success' : 'danger'}">${c.estado}</span>
            </td>
            <td>
              <c:if test="${c.estado == 'EMITIDO'}">
                <form method="post" action="${pageContext.request.contextPath}/comprobantes?accion=anular">
                  <input type="hidden" name="idComprobante" value="${c.idComprobante}">
                  <button class="btn btn-outline btn-mini">Anular</button>
                </form>
              </c:if>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty comprobantes}">
          <tr><td colspan="8"><div class="empty">No hay comprobantes emitidos.</div></td></tr>
        </c:if>
        </tbody>
      </table>
    </div>
    <c:if test="${totalPaginasComprobantes > 1}">
      <div class="pagination">
        <c:forEach var="p" begin="1" end="${totalPaginasComprobantes}">
          <a href="${pageContext.request.contextPath}/comprobantes?pendientePagina=${pendientePagina}&comprobantePagina=${p}"
             class="${p == comprobantePagina ? 'active' : ''}">${p}</a>
        </c:forEach>
      </div>
    </c:if>
  </section>

<%@ include file="fin.jspf" %>
</body>
</html>
