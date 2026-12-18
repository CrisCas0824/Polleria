<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%
  request.setAttribute("titulo", "Logística de Despacho");
  request.setAttribute("etiqueta", "Módulo 4 · Rol Repartidor");
  request.setAttribute("activo", "delivery");
%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Despachos · Brasas Chicken</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilo.css">
</head>
<body>
<%@ include file="nav.jspf" %>

  <c:set var="nSin" value="0"/><c:set var="nRuta" value="0"/><c:set var="nEnt" value="0"/><c:set var="nAsig" value="0"/>
  <c:forEach var="d" items="${despachos}">
    <c:if test="${d.estadoDelivery == 'SIN_ASIGNAR'}"><c:set var="nSin" value="${nSin + 1}"/></c:if>
    <c:if test="${d.estadoDelivery == 'ASIGNADO'}"><c:set var="nAsig" value="${nAsig + 1}"/></c:if>
    <c:if test="${d.estadoDelivery == 'EN_RUTA'}"><c:set var="nRuta" value="${nRuta + 1}"/></c:if>
    <c:if test="${d.estadoDelivery == 'ENTREGADO'}"><c:set var="nEnt" value="${nEnt + 1}"/></c:if>
  </c:forEach>

  <c:if test="${not empty mensaje}"><div class="msg ok">${mensaje}</div></c:if>
  <c:if test="${not empty error}"><div class="msg err">✕ ${error}</div></c:if>

  <section class="metric-grid">
    <article class="metric-card">
      <span class="metric-icon">🛵</span>
      <span>Despachos por asignar</span>
      <strong>${nSin}</strong>
      <small>pedidos web esperando repartidor</small>
    </article>
    <article class="metric-card">
      <span class="metric-icon">⏱</span>
      <span>En proceso</span>
      <strong>${nAsig + nRuta}</strong>
      <small>asignados + en ruta</small>
    </article>
    <article class="metric-card">
      <span class="metric-icon">✅</span>
      <span>Entregados hoy</span>
      <strong>${nEnt}</strong>
      <small>confirmados por el repartidor</small>
    </article>
    <article class="metric-card">
      <span class="metric-icon">👥</span>
      <span>Repartidores activos</span>
      <strong>${fn:length(repartidores)}</strong>
      <small>en las 3 sedes</small>
    </article>
  </section>

  <section class="panel">
    <div class="panel-head">
      <div>
        <h2>Órdenes de despacho</h2>
        <small>Flujo: SIN_ASIGNAR → ASIGNADO → EN_RUTA → ENTREGADO · validación de rol y sede por triggers de la BD</small>
      </div>
      <span class="kicker">Repartidor</span>
    </div>
    <div class="table-wrap">
      <table>
        <thead><tr>
          <th>#Op</th><th>Sede</th><th>Cliente</th><th>Dirección de entrega</th>
          <th>Teléfono</th><th>Total</th><th>Estado</th><th>Repartidor</th><th>Acciones</th>
        </tr></thead>
        <tbody>
        <c:forEach var="d" items="${despachos}">
          <tr>
            <td><b>${d.idOperacion}</b></td>
            <td>${d.sede}</td>
            <td>${d.cliente}</td>
            <td class="direc">${d.direccion}<br><small>${d.referencia}</small></td>
            <td>${d.telefono}</td>
            <td class="precio">S/ <fmt:formatNumber value="${d.total}" minFractionDigits="2"/></td>
            <td>
              <c:choose>
                <c:when test="${d.estadoDelivery == 'SIN_ASIGNAR'}"><span class="status neutral">${d.estadoDelivery}</span></c:when>
                <c:when test="${d.estadoDelivery == 'ASIGNADO'}"><span class="status warning">${d.estadoDelivery}</span></c:when>
                <c:when test="${d.estadoDelivery == 'EN_RUTA'}"><span class="status info">${d.estadoDelivery}</span></c:when>
                <c:otherwise><span class="status success">${d.estadoDelivery}</span></c:otherwise>
              </c:choose>
            </td>
            <td>${empty d.repartidor ? '—' : d.repartidor}</td>
            <td>
              <div class="actions-cell">
                <c:if test="${d.estadoDelivery == 'SIN_ASIGNAR'}">
                  <form class="inline" method="post"
                        action="${pageContext.request.contextPath}/delivery?accion=asignar">
                    <input type="hidden" name="idOperacion" value="${d.idOperacion}">
                    <select name="idEmpleado" required>
                      <option value="">Repartidor…</option>
                      <c:forEach var="r" items="${repartidores}">
                        <c:if test="${r.idSede == d.idSede}">
                          <option value="${r.idEmpleado}">${r.nombreCompleto} · ${r.sede}</option>
                        </c:if>
                      </c:forEach>
                    </select>
                    <button class="btn btn-dark btn-mini">Asignar</button>
                  </form>
                </c:if>
                <c:if test="${d.estadoDelivery == 'ASIGNADO'}">
                  <form class="inline" method="post"
                        action="${pageContext.request.contextPath}/delivery?accion=estado">
                    <input type="hidden" name="idOperacion" value="${d.idOperacion}">
                    <input type="hidden" name="nuevoEstado" value="EN_RUTA">
                    <button class="btn btn-primary btn-mini">▶ Salió a repartir</button>
                  </form>
                </c:if>
                <c:if test="${d.estadoDelivery == 'EN_RUTA'}">
                  <form class="inline" method="post"
                        action="${pageContext.request.contextPath}/delivery?accion=estado">
                    <input type="hidden" name="idOperacion" value="${d.idOperacion}">
                    <input type="hidden" name="nuevoEstado" value="ENTREGADO">
                    <button class="btn btn-primary btn-mini">✓ Marcar entregado</button>
                  </form>
                </c:if>
                <c:if test="${d.estadoDelivery == 'ENTREGADO'}"><span class="muted">Completado</span></c:if>
              </div>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty despachos}">
          <tr><td colspan="9"><div class="empty">No hay operaciones DELIVERY. Ejecute <b>sql/modulo4_seed.sql</b> para crear despachos de prueba.</div></td></tr>
        </c:if>
        </tbody>
      </table>
    </div>
    <c:if test="${totalPaginas > 1}">
      <div class="pagination" aria-label="Paginación de despachos">
        <c:if test="${paginaActual > 1}">
          <a href="${pageContext.request.contextPath}/delivery?pagina=${paginaActual - 1}">Anterior</a>
        </c:if>
        <c:forEach var="p" begin="1" end="${totalPaginas}">
          <a href="${pageContext.request.contextPath}/delivery?pagina=${p}"
             class="${p == paginaActual ? 'active' : ''}">${p}</a>
        </c:forEach>
        <c:if test="${paginaActual < totalPaginas}">
          <a href="${pageContext.request.contextPath}/delivery?pagina=${paginaActual + 1}">Siguiente</a>
        </c:if>
      </div>
    </c:if>
  </section>

<%@ include file="fin.jspf" %>
</body>
</html>
