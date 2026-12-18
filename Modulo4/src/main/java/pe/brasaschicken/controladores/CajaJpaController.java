package pe.brasaschicken.controladores;

import pe.brasaschicken.conexion.ConnectionDriver;
import pe.brasaschicken.entidades.*;

import javax.persistence.EntityManager;
import javax.persistence.LockModeType;
import javax.persistence.TypedQuery;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;

public class CajaJpaController {

    public List<Sede> listarSedes() {
        EntityManager em = ConnectionDriver.getEmf().createEntityManager();
        try {
            return em.createQuery("SELECT s FROM Sede s WHERE s.estado = true ORDER BY s.nombre", Sede.class)
                     .getResultList();
        } finally { em.close(); }
    }

    public List<Empleado> listarCajeros() {
        EntityManager em = ConnectionDriver.getEmf().createEntityManager();
        try {
            return em.createQuery(
                "SELECT e FROM Empleado e JOIN FETCH e.persona p " +
                "WHERE p.rol.codigo = :rol AND e.idSede IS NOT NULL ORDER BY e.idSede, p.nombre",
                Empleado.class)
                .setParameter("rol", "CAJERO")
                .getResultList();
        } finally { em.close(); }
    }

    public SesionCaja cajaActiva(Integer idSede) {
        EntityManager em = ConnectionDriver.getEmf().createEntityManager();
        try {
            List<SesionCaja> lista = em.createQuery(
                "SELECT s FROM SesionCaja s WHERE s.sede.idSede = :sede AND s.abierta = true",
                SesionCaja.class)
                .setParameter("sede", idSede)
                .setMaxResults(1)
                .getResultList();
            return lista.isEmpty() ? null : lista.get(0);
        } finally { em.close(); }
    }

    public List<Operacion> listarOperacionesPendientes(Integer idSede, int pagina, int tamanio) {
        EntityManager em = ConnectionDriver.getEmf().createEntityManager();
        try {
            TypedQuery<Operacion> q = em.createQuery(
                "SELECT o FROM Operacion o WHERE o.sede.idSede = :sede " +
                "AND o.estadoOperacion = :abierta " +
                "AND o.tipoOperacion IN (:salon, :delivery, :recojo) " +
                "AND (o.tipoOperacion = :delivery OR o.idEmpleado IS NULL OR o.cuentaSolicitada = TRUE) " +
                "AND NOT EXISTS (SELECT p FROM Pago p WHERE p.operacion = o) " +
                "ORDER BY o.fechaCreacion DESC, o.idOperacion DESC",
                Operacion.class)
                .setParameter("sede", idSede)
                .setParameter("abierta", Operacion.EstadoOperacion.ABIERTA)
                .setParameter("salon", Operacion.TipoOperacion.SALON)
                .setParameter("delivery", Operacion.TipoOperacion.DELIVERY)
                .setParameter("recojo", Operacion.TipoOperacion.RECOJO)
                .setFirstResult(Math.max(0, pagina - 1) * tamanio)
                .setMaxResults(tamanio);
            return q.getResultList();
        } finally { em.close(); }
    }

    public long contarOperacionesPendientes(Integer idSede) {
        EntityManager em = ConnectionDriver.getEmf().createEntityManager();
        try {
            return em.createQuery(
                "SELECT COUNT(o) FROM Operacion o WHERE o.sede.idSede = :sede " +
                "AND o.estadoOperacion = :abierta " +
                "AND o.tipoOperacion IN (:salon, :delivery, :recojo) " +
                "AND (o.tipoOperacion = :delivery OR o.idEmpleado IS NULL OR o.cuentaSolicitada = TRUE) " +
                "AND NOT EXISTS (SELECT p FROM Pago p WHERE p.operacion = o)",
                Long.class)
                .setParameter("sede", idSede)
                .setParameter("abierta", Operacion.EstadoOperacion.ABIERTA)
                .setParameter("salon", Operacion.TipoOperacion.SALON)
                .setParameter("delivery", Operacion.TipoOperacion.DELIVERY)
                .setParameter("recojo", Operacion.TipoOperacion.RECOJO)
                .getSingleResult();
        } finally { em.close(); }
    }

    public List<Pago> listarPagos(Integer idSede, int pagina, int tamanio) {
        EntityManager em = ConnectionDriver.getEmf().createEntityManager();
        try {
            return em.createQuery(
                "SELECT p FROM Pago p WHERE p.operacion.sede.idSede = :sede " +
                "ORDER BY p.fecha DESC, p.idPago DESC",
                Pago.class)
                .setParameter("sede", idSede)
                .setFirstResult(Math.max(0, pagina - 1) * tamanio)
                .setMaxResults(tamanio)
                .getResultList();
        } finally { em.close(); }
    }

    public long contarPagos(Integer idSede) {
        EntityManager em = ConnectionDriver.getEmf().createEntityManager();
        try {
            return em.createQuery(
                "SELECT COUNT(p) FROM Pago p WHERE p.operacion.sede.idSede = :sede",
                Long.class)
                .setParameter("sede", idSede)
                .getSingleResult();
        } finally { em.close(); }
    }

    public List<Pago> listarPagosSinComprobante(int pagina, int tamanio) {
        EntityManager em = ConnectionDriver.getEmf().createEntityManager();
        try {
            return em.createQuery(
                "SELECT p FROM Pago p WHERE p.estado = :cobrado " +
                "AND NOT EXISTS (SELECT c FROM ComprobantePago c WHERE c.pago = p) " +
                "ORDER BY p.fecha DESC, p.idPago DESC",
                Pago.class)
                .setParameter("cobrado", Pago.EstadoPago.COBRADO)
                .setFirstResult(Math.max(0, pagina - 1) * tamanio)
                .setMaxResults(tamanio)
                .getResultList();
        } finally { em.close(); }
    }

    public long contarPagosSinComprobante() {
        EntityManager em = ConnectionDriver.getEmf().createEntityManager();
        try {
            return em.createQuery(
                "SELECT COUNT(p) FROM Pago p WHERE p.estado = :cobrado " +
                "AND NOT EXISTS (SELECT c FROM ComprobantePago c WHERE c.pago = p)",
                Long.class)
                .setParameter("cobrado", Pago.EstadoPago.COBRADO)
                .getSingleResult();
        } finally { em.close(); }
    }

    public List<ComprobantePago> listarComprobantes(int pagina, int tamanio) {
        EntityManager em = ConnectionDriver.getEmf().createEntityManager();
        try {
            return em.createQuery(
                "SELECT c FROM ComprobantePago c ORDER BY c.fechaEmision DESC, c.idComprobante DESC",
                ComprobantePago.class)
                .setFirstResult(Math.max(0, pagina - 1) * tamanio)
                .setMaxResults(tamanio)
                .getResultList();
        } finally { em.close(); }
    }

    public long contarComprobantes() {
        EntityManager em = ConnectionDriver.getEmf().createEntityManager();
        try {
            return em.createQuery("SELECT COUNT(c) FROM ComprobantePago c", Long.class).getSingleResult();
        } finally { em.close(); }
    }

    public void abrirCaja(Integer idSede, Integer idCajero, BigDecimal fondoInicial) {
        if (idSede == null || idCajero == null)
            throw new IllegalArgumentException("Seleccione sede y cajero");
        if (fondoInicial == null || fondoInicial.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("El fondo inicial no puede ser negativo");

        EntityManager em = ConnectionDriver.getEmf().createEntityManager();
        try {
            em.getTransaction().begin();
            Sede sede = em.find(Sede.class, idSede);
            Empleado cajero = em.find(Empleado.class, idCajero);
            if (sede == null || cajero == null)
                throw new IllegalArgumentException("Sede o cajero no encontrado");
            if (cajero.getPersona() == null || cajero.getPersona().getRol() == null ||
                !"CAJERO".equals(cajero.getPersona().getRol().getCodigo()))
                throw new IllegalArgumentException("El empleado seleccionado no tiene rol CAJERO");
            if (!idSede.equals(cajero.getIdSede()))
                throw new IllegalArgumentException("El cajero no pertenece a la sede seleccionada");

            Long abiertas = em.createQuery(
                "SELECT COUNT(s) FROM SesionCaja s WHERE s.sede.idSede = :sede AND s.abierta = true",
                Long.class)
                .setParameter("sede", idSede)
                .getSingleResult();
            if (abiertas > 0)
                throw new IllegalArgumentException("Ya existe una caja abierta en esta sede");

            SesionCaja sesion = new SesionCaja();
            sesion.setSede(sede);
            sesion.setCajero(cajero);
            sesion.setAbierta(true);
            sesion.setFondoInicial(fondoInicial.setScale(2, RoundingMode.HALF_UP));
            sesion.setFechaApertura(new Date());
            em.persist(sesion);
            em.getTransaction().commit();
        } catch (RuntimeException ex) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw ex;
        } finally { em.close(); }
    }

    public void cerrarCaja(Integer idSesionCaja, BigDecimal efectivoContado) {
        if (idSesionCaja == null || efectivoContado == null ||
            efectivoContado.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Ingrese el efectivo contado");

        EntityManager em = ConnectionDriver.getEmf().createEntityManager();
        try {
            em.getTransaction().begin();
            SesionCaja sesion = em.find(SesionCaja.class, idSesionCaja);
            if (sesion == null || !Boolean.TRUE.equals(sesion.getAbierta()))
                throw new IllegalArgumentException("La caja no está abierta");

            BigDecimal cobrosEfectivo = em.createQuery(
                "SELECT COALESCE(SUM(p.total), 0) FROM Pago p " +
                "WHERE p.sesionCaja.idSesionCaja = :sesion " +
                "AND p.metodoPago = :efectivo AND p.estado = :cobrado",
                BigDecimal.class)
                .setParameter("sesion", idSesionCaja)
                .setParameter("efectivo", MetodoPago.EFECTIVO)
                .setParameter("cobrado", Pago.EstadoPago.COBRADO)
                .getSingleResult();
            BigDecimal esperado = sesion.getFondoInicial().add(cobrosEfectivo)
                .setScale(2, RoundingMode.HALF_UP);

            sesion.setAbierta(false);
            sesion.setFechaCierre(new Date());
            sesion.setEfectivoEsperado(esperado);
            sesion.setEfectivoContado(efectivoContado.setScale(2, RoundingMode.HALF_UP));
            em.merge(sesion);
            em.getTransaction().commit();
        } catch (RuntimeException ex) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw ex;
        } finally { em.close(); }
    }

    public void registrarPago(Integer idOperacion, Integer idSesionCaja, String metodo,
                              BigDecimal montoRecibido, String codigoTransaccion,
                              String capturaPago) {
        if (idOperacion == null || idSesionCaja == null || metodo == null)
            throw new IllegalArgumentException("Datos de cobro incompletos");

        MetodoPago metodoPago;
        try {
            metodoPago = MetodoPago.valueOf(metodo);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Método de pago no válido");
        }

        EntityManager em = ConnectionDriver.getEmf().createEntityManager();
        try {
            em.getTransaction().begin();
            Operacion operacion = em.find(Operacion.class, idOperacion, LockModeType.PESSIMISTIC_WRITE);
            SesionCaja sesion = em.find(SesionCaja.class, idSesionCaja);
            if (operacion == null || sesion == null)
                throw new IllegalArgumentException("Operación o caja no encontrada");
            if (operacion.requiereSolicitud())
                throw new IllegalArgumentException("El mesero todavía no ha solicitado la cuenta");
            if (!Boolean.TRUE.equals(sesion.getAbierta()))
                throw new IllegalArgumentException("La caja seleccionada está cerrada");
            if (!operacion.getSede().getIdSede().equals(sesion.getSede().getIdSede()))
                throw new IllegalArgumentException("La operación no pertenece a la sede de la caja");
            if (operacion.getEstadoOperacion() != Operacion.EstadoOperacion.ABIERTA)
                throw new IllegalArgumentException("La operación ya no está abierta");
            if (operacion.getTotal() == null || operacion.getTotal().compareTo(BigDecimal.ZERO) <= 0)
                throw new IllegalArgumentException("La operación no tiene total válido");

            Long pagos = em.createQuery(
                "SELECT COUNT(p) FROM Pago p WHERE p.operacion.idOperacion = :operacion",
                Long.class)
                .setParameter("operacion", idOperacion)
                .getSingleResult();
            if (pagos > 0)
                throw new IllegalArgumentException("La operación ya fue cobrada");

            Pago pago = new Pago();
            pago.setOperacion(operacion);
            pago.setSesionCaja(sesion);
            pago.setFecha(new Date());
            pago.setMetodoPago(metodoPago);
            pago.setTotal(operacion.getTotal());
            pago.setEstado(Pago.EstadoPago.COBRADO);

            if (metodoPago == MetodoPago.EFECTIVO) {
                if (montoRecibido == null ||
                    montoRecibido.compareTo(operacion.getTotal()) < 0)
                    throw new IllegalArgumentException("El monto recibido debe cubrir el total");
                pago.setMontoRecibido(montoRecibido.setScale(2, RoundingMode.HALF_UP));
            } else {
                if (codigoTransaccion == null ||
                    !codigoTransaccion.matches("\\d{6}"))
                    throw new IllegalArgumentException("El código de transacción debe tener 6 dígitos");
                if (capturaPago == null || capturaPago.trim().isEmpty())
                    throw new IllegalArgumentException("Adjunte la captura del pago");
                pago.setCodigoTransaccion(codigoTransaccion);
                pago.setCapturaPago(capturaPago);
            }

            operacion.setEstadoOperacion(Operacion.EstadoOperacion.PAGADA);
            operacion.setMetodoPago(metodoPago);
            em.merge(operacion);
            em.persist(pago);

            if (operacion.getTipoOperacion() == Operacion.TipoOperacion.DELIVERY) {
                OperacionDelivery delivery = em.find(OperacionDelivery.class, idOperacion);
                if (delivery != null) {
                    delivery.setLiquidadoEnCaja(true);
                    em.merge(delivery);
                }
            }
            em.getTransaction().commit();
        } catch (RuntimeException ex) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw ex;
        } finally { em.close(); }
    }

    public void emitirComprobante(Integer idPago, String tipo, String docCliente) {
        if (idPago == null || tipo == null)
            throw new IllegalArgumentException("Datos de comprobante incompletos");

        TipoComprobante tipoComprobante;
        try {
            tipoComprobante = TipoComprobante.valueOf(tipo);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Tipo de comprobante no válido");
        }

        if (tipoComprobante == TipoComprobante.FACTURA &&
            (docCliente == null || !docCliente.matches("\\d{11}")))
            throw new IllegalArgumentException("La factura requiere RUC de 11 dígitos");
        if (tipoComprobante == TipoComprobante.BOLETA &&
            docCliente != null && !docCliente.isEmpty() && !docCliente.matches("\\d{8}"))
            throw new IllegalArgumentException("La boleta requiere DNI de 8 dígitos o vacío");

        EntityManager em = ConnectionDriver.getEmf().createEntityManager();
        try {
            em.getTransaction().begin();
            Pago pago = em.find(Pago.class, idPago);
            if (pago == null || pago.getEstado() != Pago.EstadoPago.COBRADO)
                throw new IllegalArgumentException("El pago no está disponible");

            Long existentes = em.createQuery(
                "SELECT COUNT(c) FROM ComprobantePago c WHERE c.pago.idPago = :pago",
                Long.class)
                .setParameter("pago", idPago)
                .getSingleResult();
            if (existentes > 0)
                throw new IllegalArgumentException("El pago ya tiene comprobante");

            TypedQuery<SerieComprobante> serieQuery = em.createQuery(
                "SELECT s FROM SerieComprobante s WHERE s.tipoComprobante = :tipo",
                SerieComprobante.class)
                .setParameter("tipo", tipoComprobante)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE);
            SerieComprobante serie = serieQuery.getSingleResult();
            int numero = serie.getUltimoNumero() + 1;
            serie.setUltimoNumero(numero);

            BigDecimal total = pago.getTotal().setScale(2, RoundingMode.HALF_UP);
            BigDecimal subtotal = total.divide(new BigDecimal("1.18"), 2, RoundingMode.HALF_UP);
            BigDecimal igv = total.subtract(subtotal).setScale(2, RoundingMode.HALF_UP);

            ComprobantePago comprobante = new ComprobantePago();
            comprobante.setPago(pago);
            comprobante.setTipoComprobante(tipoComprobante);
            comprobante.setSerie(serie.getSerie());
            comprobante.setNumero(numero);
            comprobante.setDocCliente(docCliente == null || docCliente.isEmpty() ? null : docCliente);
            comprobante.setFechaEmision(new Date());
            comprobante.setSubtotal(subtotal);
            comprobante.setIgv(igv);
            comprobante.setTotal(total);
            comprobante.setEstado(ComprobantePago.EstadoComprobante.EMITIDO);

            em.merge(serie);
            em.persist(comprobante);
            em.getTransaction().commit();
        } catch (RuntimeException ex) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw ex;
        } finally { em.close(); }
    }

    public void anularComprobante(Integer idComprobante) {
        EntityManager em = ConnectionDriver.getEmf().createEntityManager();
        try {
            em.getTransaction().begin();
            ComprobantePago comprobante = em.find(ComprobantePago.class, idComprobante);
            if (comprobante == null)
                throw new IllegalArgumentException("Comprobante no encontrado");
            if (comprobante.getEstado() == ComprobantePago.EstadoComprobante.ANULADO)
                throw new IllegalArgumentException("El comprobante ya está anulado");
            comprobante.setEstado(ComprobantePago.EstadoComprobante.ANULADO);
            em.merge(comprobante);
            em.getTransaction().commit();
        } catch (RuntimeException ex) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw ex;
        } finally { em.close(); }
    }
}
