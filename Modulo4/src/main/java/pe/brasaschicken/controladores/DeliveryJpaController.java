package pe.brasaschicken.controladores;

import pe.brasaschicken.conexion.ConnectionDriver;
import pe.brasaschicken.dto.DeliveryRowDTO;
import pe.brasaschicken.dto.RepartidorDTO;
import pe.brasaschicken.entidades.Empleado;
import pe.brasaschicken.entidades.Operacion;
import pe.brasaschicken.entidades.OperacionDelivery;
import pe.brasaschicken.entidades.Sede;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * MÓDULO 4 - Logistica de Despacho (capa de PERSISTENCIA JPA).
 * Todas las consultas son JPQL sobre las entidades mapeadas con
 * Hibernate; las escrituras usan EntityManager (persist / merge)
 * dentro de transacciones.
 */
public class DeliveryJpaController {

    /**
     * JPQL: recupera la entidad OperacionDelivery con su grafo
     * (Operacion -> Sede, Empleado -> Persona) mediante JOIN FETCH.
     */
    public List<OperacionDelivery> listarDespachosEntidades(int pagina, int tamanio) {
        EntityManager em = ConnectionDriver.getEmf().createEntityManager();
        try {
            TypedQuery<OperacionDelivery> q = em.createQuery(
                "SELECT d FROM OperacionDelivery d " +
                "JOIN FETCH d.operacion o " +
                "LEFT JOIN FETCH d.empleado " +
                "WHERE o.estadoOperacion <> :anulada " +
                "ORDER BY d.estadoDelivery, o.fechaCreacion",
                OperacionDelivery.class);
            q.setParameter("anulada", Operacion.EstadoOperacion.ANULADA);
            q.setFirstResult(Math.max(0, pagina - 1) * tamanio);
            q.setMaxResults(tamanio);
            return q.getResultList();
        } finally { em.close(); }
    }

    /** Convierte el grafo de entidades en filas para la vista. */
    public List<DeliveryRowDTO> listarDespachos(int pagina, int tamanio) {
        List<DeliveryRowDTO> lista = new ArrayList<DeliveryRowDTO>();
        for (OperacionDelivery d : listarDespachosEntidades(pagina, tamanio)) {
            DeliveryRowDTO dto = new DeliveryRowDTO();
            Operacion o = d.getOperacion();
            dto.setIdOperacion(d.getIdOperacion());
            dto.setIdSede(o.getSede() == null ? null : o.getSede().getIdSede());
            dto.setSede(o.getSede() == null ? "" : o.getSede().getNombre());
            dto.setCliente(o.getNombreCliente() == null ? "Cliente web" : o.getNombreCliente());
            dto.setDireccion(d.getDireccionDestino());
            dto.setReferencia(d.getReferencia());
            dto.setTelefono(d.getTelefonoContacto());
            dto.setTotal(o.getTotal());
            dto.setEstadoDelivery(d.getEstadoDelivery().name());
            if (d.getEmpleado() != null) {
                dto.setIdRepartidor(d.getEmpleado().getIdEmpleado());
                dto.setRepartidor(d.getEmpleado().getPersona().getNombreCompleto());
            }
            dto.setFechaCreacion(o.getFechaCreacion());
            lista.add(dto);
        }
        return lista;
    }

    public long contarDespachos() {
        EntityManager em = ConnectionDriver.getEmf().createEntityManager();
        try {
            return em.createQuery(
                "SELECT COUNT(d) FROM OperacionDelivery d " +
                "WHERE d.operacion.estadoOperacion <> :anulada",
                Long.class)
                .setParameter("anulada", Operacion.EstadoOperacion.ANULADA)
                .getSingleResult();
        } finally { em.close(); }
    }

    public long contarDespachosActivos() {
        EntityManager em = ConnectionDriver.getEmf().createEntityManager();
        try {
            return em.createQuery(
                "SELECT COUNT(d) FROM OperacionDelivery d " +
                "WHERE d.operacion.estadoOperacion <> :anulada " +
                "AND d.estadoDelivery <> :entregado",
                Long.class)
                .setParameter("anulada", Operacion.EstadoOperacion.ANULADA)
                .setParameter("entregado", OperacionDelivery.EstadoDelivery.ENTREGADO)
                .getSingleResult();
        } finally { em.close(); }
    }

    /** Repartidores por sede (JPQL con JOIN de entidades y enumerado de rol). */
    public List<RepartidorDTO> listarRepartidores() {
        EntityManager em = ConnectionDriver.getEmf().createEntityManager();
        try {
            TypedQuery<Empleado> q = em.createQuery(
                "SELECT e FROM Empleado e JOIN FETCH e.persona p " +
                "WHERE p.rol.codigo = :rol AND e.idSede IS NOT NULL " +
                "ORDER BY e.idSede, p.nombre",
                Empleado.class);
            q.setParameter("rol", "REPARTIDOR");
            // nombre de la sede para el combo (JPQL sobre la entidad Sede)
            java.util.Map<Integer, String> sedes = new java.util.HashMap<Integer, String>();
            for (Sede s : em.createQuery("SELECT s FROM Sede s", Sede.class).getResultList())
                sedes.put(s.getIdSede(), s.getNombre());

            List<RepartidorDTO> lista = new ArrayList<RepartidorDTO>();
            for (Empleado e : q.getResultList()) {
                RepartidorDTO dto = new RepartidorDTO();
                dto.setIdEmpleado(e.getIdEmpleado());
                dto.setNombreCompleto(e.getPersona().getNombreCompleto());
                dto.setIdSede(e.getIdSede());
                dto.setSede(sedes.get(e.getIdSede()));
                dto.setTurno(e.getTurno());
                lista.add(dto);
            }
            return lista;
        } finally { em.close(); }
    }

    /** Asigna un repartidor a la operacion DELIVERY (persistencia via merge). */
    public void asignarRepartidor(Integer idOperacion, Integer idEmpleado) {
        EntityManager em = ConnectionDriver.getEmf().createEntityManager();
        try {
            em.getTransaction().begin();
            OperacionDelivery d = em.find(OperacionDelivery.class, idOperacion);
            if (d == null)
                throw new IllegalArgumentException("No existe la operacion delivery #" + idOperacion);
            if (d.getEstadoDelivery() != OperacionDelivery.EstadoDelivery.SIN_ASIGNAR)
                throw new IllegalArgumentException("El pedido ya tiene repartidor asignado");

            Empleado rep = em.find(Empleado.class, idEmpleado);
            if (rep == null)
                throw new IllegalArgumentException("No existe el repartidor #" + idEmpleado);
            if (rep.getPersona() == null || rep.getPersona().getRol() == null ||
                !"REPARTIDOR".equals(rep.getPersona().getRol().getCodigo()))
                throw new IllegalArgumentException("El empleado seleccionado no tiene rol REPARTIDOR");
            if (d.getOperacion() == null || d.getOperacion().getSede() == null ||
                !d.getOperacion().getSede().getIdSede().equals(rep.getIdSede()))
                throw new IllegalArgumentException("El repartidor debe pertenecer a la sede del despacho");
            d.setEmpleado(rep);                       // relacion JPA @ManyToOne
            d.setEstadoDelivery(OperacionDelivery.EstadoDelivery.ASIGNADO);
            em.merge(d);
            em.getTransaction().commit();
        } catch (RuntimeException ex) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw ex;
        } finally { em.close(); }
    }

    /**
     * Cambia el estado del despacho (transaccion JPA con merge).
     * Solo avanzan hacia adelante: ASIGNADO -> EN_RUTA -> ENTREGADO.
     */
    public void cambiarEstado(Integer idOperacion, String nuevoEstado) {
        EntityManager em = ConnectionDriver.getEmf().createEntityManager();
        try {
            em.getTransaction().begin();
            OperacionDelivery d = em.find(OperacionDelivery.class, idOperacion);
            if (d == null)
                throw new IllegalArgumentException("No existe la operacion delivery #" + idOperacion);

            OperacionDelivery.EstadoDelivery actual = d.getEstadoDelivery();
            OperacionDelivery.EstadoDelivery destino =
                OperacionDelivery.EstadoDelivery.valueOf(nuevoEstado);

            if (actual == OperacionDelivery.EstadoDelivery.SIN_ASIGNAR)
                throw new IllegalArgumentException("Primero asigne un repartidor al pedido");

            if (destino.ordinal() != actual.ordinal() + 1)
                throw new IllegalArgumentException("Transicion invalida: " + actual + " -> " + destino);

            if (destino == OperacionDelivery.EstadoDelivery.EN_RUTA) {
                d.setHoraSalida(new Date());
            } else if (destino == OperacionDelivery.EstadoDelivery.ENTREGADO) {
                if (d.getHoraSalida() == null) d.setHoraSalida(new Date());
                d.setHoraEntrega(new Date());
            }
            d.setEstadoDelivery(destino);
            em.merge(d);
            em.getTransaction().commit();
        } catch (RuntimeException ex) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw ex;
        } finally { em.close(); }
    }
}
