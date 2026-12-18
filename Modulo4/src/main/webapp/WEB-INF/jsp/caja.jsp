<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%
  request.setAttribute("titulo", "Caja y Cobros");
  request.setAttribute("etiqueta", "Módulo 4 · Persona 4");
  request.setAttribute("activo", "caja");
%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Caja y pagos · Brasas Chicken</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilo.css">
</head>
<body>
<%@ include file="nav.jspf" %>

  <c:if test="${not empty mensaje}"><div class="msg ok">✓ ${mensaje}</div></c:if>
  <c:if test="${not empty error}"><div class="msg err">✕ ${error}</div></c:if>

  <section class="metric-grid">
    <article class="metric-card">
      <span class="metric-icon">💵</span>
      <span>Caja activa</span>
      <strong>${empty cajaActiva ? 'Cerrada' : 'Abierta'}</strong>
      <small>${empty cajaActiva ? 'abra caja para cobrar' : cajaActiva.cajero.persona.nombreCompleto}</small>
    </article>
    <article class="metric-card">
      <span class="metric-icon">🧾</span>
      <span>Operaciones por cobrar</span>
      <strong>${totalOperaciones}</strong>
      <small>pendientes de pago</small>
    </article>
    <article class="metric-card">
      <span class="metric-icon">💳</span>
      <span>Pagos registrados</span>
      <strong>${totalPagos}</strong>
      <small>efectivo, Yape, Plin y tarjeta</small>
    </article>
    <article class="metric-card">
      <span class="metric-icon">🏬</span>
      <span>Sede seleccionada</span>
      <strong>${filtroSede}</strong>
      <small>control de caja por sede</small>
    </article>
  </section>

  <section class="panel">
    <div class="panel-head">
      <div>
        <h2>Control de caja</h2>
        <small>solo puede haber una caja abierta por sede</small>
      </div>
      <span class="kicker">Caja</span>
    </div>
    <div class="panel-body">
      <form method="get" action="${pageContext.request.contextPath}/caja" class="actions-cell">
        <label>Sede</label>
        <select name="idSede" onchange="this.form.submit()">
          <c:forEach var="s" items="${sedes}">
            <option value="${s.idSede}" ${filtroSede == s.idSede ? 'selected' : ''}>${s.nombre}</option>
          </c:forEach>
        </select>
      </form>

      <c:choose>
        <c:when test="${empty cajaActiva}">
          <form method="post" action="${pageContext.request.contextPath}/caja?accion=abrir"
                class="form-grid caja-form">
            <input type="hidden" name="idSede" value="${filtroSede}">
            <div>
              <label>Cajero</label>
              <select name="idCajero" required>
                <option value="">Seleccione cajero</option>
                <c:forEach var="c" items="${cajeros}">
                  <c:if test="${c.idSede == filtroSede}">
                    <option value="${c.idEmpleado}">${c.persona.nombreCompleto}</option>
                  </c:if>
                </c:forEach>
              </select>
            </div>
            <div>
              <label>Fondo inicial</label>
              <input type="number" name="fondoInicial" min="0" step="0.01" required>
            </div>
            <div><button class="btn btn-primary full">Abrir caja</button></div>
          </form>
        </c:when>
        <c:otherwise>
          <div class="caja-activa">
            <div>
              <b>Caja abierta</b>
              <small>${cajaActiva.cajero.persona.nombreCompleto} ·
                fondo S/ <fmt:formatNumber value="${cajaActiva.fondoInicial}" minFractionDigits="2"/>
              </small>
            </div>
            <form method="post" action="${pageContext.request.contextPath}/caja?accion=cerrar"
                  class="inline">
              <input type="hidden" name="idSesionCaja" value="${cajaActiva.idSesionCaja}">
              <input type="hidden" name="idSede" value="${filtroSede}">
              <input type="number" name="efectivoContado" min="0" step="0.01"
                     placeholder="Efectivo contado" required>
              <button class="btn btn-dark btn-mini">Cerrar caja</button>
            </form>
          </div>
        </c:otherwise>
      </c:choose>
    </div>
  </section>

  <section class="panel">
    <div class="panel-head">
      <div>
        <h2>Operaciones por cobrar</h2>
        <small>máximo 10 operaciones por página</small>
      </div>
      <span class="kicker">Cobro</span>
    </div>
    <div class="table-wrap">
      <table>
        <thead><tr>
          <th>#</th><th>Cliente</th><th>Tipo</th><th>Total</th><th>Método</th>
          <th>Recibido / código</th><th>Acción</th>
        </tr></thead>
        <tbody>
        <c:forEach var="o" items="${operaciones}">
          <tr>
            <td><b>${o.idOperacion}</b></td>
            <td>${o.nombreCliente}</td>
            <td>${o.tipoOperacion}</td>
            <td class="precio">S/ <fmt:formatNumber value="${o.total}" minFractionDigits="2"/></td>
            <td colspan="3">
              <c:choose>
                <c:when test="${empty cajaActiva}">
                  <span class="muted">Abra caja para cobrar</span>
                </c:when>
                <c:otherwise>
                  <form method="post" action="${pageContext.request.contextPath}/caja?accion=pagar"
                        class="cobro-form" enctype="multipart/form-data">
                    <input type="hidden" name="idOperacion" value="${o.idOperacion}">
                    <input type="hidden" name="idSesionCaja" value="${cajaActiva.idSesionCaja}">
                    <input type="hidden" name="idSede" value="${filtroSede}">
                    <select name="metodoPago" required>
                      <option value="EFECTIVO">EFECTIVO</option>
                      <option value="YAPE">YAPE</option>
                      <option value="PLIN">PLIN</option>
                      <option value="TARJETA">TARJETA</option>
                    </select>
                    <input type="number" name="montoRecibido" min="0" step="0.01"
                           placeholder="Monto efectivo">
                    <input type="text" name="codigoTransaccion" maxlength="6"
                           pattern="[0-9]{6}" placeholder="Código 6 dígitos">
                    <label class="captura-pago">
                      Captura de pago
                      <input type="file" name="capturaPago" accept="image/jpeg,image/png,image/webp"
                             capture="environment">
                    </label>
                    <button class="btn btn-primary btn-mini">Cobrar</button>
                  </form>
                </c:otherwise>
              </c:choose>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty operaciones}">
          <tr><td colspan="7"><div class="empty">No hay operaciones pendientes de cobro.</div></td></tr>
        </c:if>
        </tbody>
      </table>
    </div>
    <c:if test="${totalPaginasOperaciones > 1}">
      <div class="pagination">
        <c:forEach var="p" begin="1" end="${totalPaginasOperaciones}">
          <a href="${pageContext.request.contextPath}/caja?idSede=${filtroSede}&opPagina=${p}&pagoPagina=${pagoPagina}"
             class="${p == opPagina ? 'active' : ''}">${p}</a>
        </c:forEach>
      </div>
    </c:if>
  </section>

  <section class="panel">
    <div class="panel-head">
      <div>
        <h2>Historial de pagos</h2>
        <small>máximo 10 pagos por página</small>
      </div>
      <span class="kicker">Pagos</span>
    </div>
    <div class="table-wrap">
      <table>
        <thead><tr>
          <th>#Pago</th><th>Operación</th><th>Fecha</th><th>Método</th>
          <th>Total</th><th>Recibido</th><th>Código</th><th>Captura</th>
        </tr></thead>
        <tbody>
        <c:forEach var="p" items="${pagos}">
          <tr>
            <td><b>${p.idPago}</b></td>
            <td>#${p.operacion.idOperacion} · ${p.operacion.nombreCliente}</td>
            <td><fmt:formatDate value="${p.fecha}" pattern="dd/MM/yy HH:mm"/></td>
            <td><span class="status info">${p.metodoPago}</span></td>
            <td class="precio">S/ <fmt:formatNumber value="${p.total}" minFractionDigits="2"/></td>
            <td>${empty p.montoRecibido ? '—' : p.montoRecibido}</td>
            <td>${empty p.codigoTransaccion ? '—' : p.codigoTransaccion}</td>
            <td>
              <c:choose>
                <c:when test="${empty p.capturaPago}">—</c:when>
                <c:otherwise>
                  <a href="${pageContext.request.contextPath}/uploads/${p.capturaPago}"
                     target="_blank" rel="noopener">Ver captura</a>
                </c:otherwise>
              </c:choose>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty pagos}">
          <tr><td colspan="8"><div class="empty">No hay pagos registrados.</div></td></tr>
        </c:if>
        </tbody>
      </table>
    </div>
    <c:if test="${totalPaginasPagos > 1}">
      <div class="pagination">
        <c:forEach var="p" begin="1" end="${totalPaginasPagos}">
          <a href="${pageContext.request.contextPath}/caja?idSede=${filtroSede}&opPagina=${opPagina}&pagoPagina=${p}"
             class="${p == pagoPagina ? 'active' : ''}">${p}</a>
        </c:forEach>
      </div>
    </c:if>
  </section>

<%@ include file="fin.jspf" %>
<script>
  document.querySelectorAll('.cobro-form').forEach(function (form) {
    var metodo = form.querySelector('[name="metodoPago"]');
    var monto = form.querySelector('[name="montoRecibido"]');
    var codigo = form.querySelector('[name="codigoTransaccion"]');
    var captura = form.querySelector('[name="capturaPago"]');
    var capturaLabel = form.querySelector('.captura-pago');

    function actualizarMetodo() {
      var efectivo = metodo.value === 'EFECTIVO';
      monto.hidden = !efectivo;
      monto.required = efectivo;
      codigo.hidden = efectivo;
      codigo.required = !efectivo;
      capturaLabel.classList.toggle('visible', !efectivo);
      captura.required = !efectivo;
    }

    metodo.addEventListener('change', actualizarMetodo);
    actualizarMetodo();
  });
</script>
</body>
</html>
