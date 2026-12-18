package pe.brasaschicken.entidades;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.*;

@Entity
@Table(name = "operacion")
public class Operacion implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idOperacion")
    private Integer idOperacion;

    /** Relacion JPA con Sede (@ManyToOne, Sesion 11). */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idSede")
    private Sede sede;

    @Column(name = "idCliente")
    private Integer idCliente;

    @Column(name = "idEmpleado")
    private Integer idEmpleado;

    @Column(name = "cuentaSolicitada", insertable=false, updatable=false)
    private Boolean cuentaSolicitada;

    public boolean requiereSolicitud() {
        return tipoOperacion != TipoOperacion.DELIVERY && idEmpleado != null && !Boolean.TRUE.equals(cuentaSolicitada);
    }

    @Column(name = "nombreCliente", length = 100)
    private String nombreCliente;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipoOperacion")
    private TipoOperacion tipoOperacion;

    @Enumerated(EnumType.STRING)
    @Column(name = "estadoOperacion")
    private EstadoOperacion estadoOperacion;

    @Column(name = "fechaCreacion")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaCreacion;

    @Column(name = "total", precision = 10, scale = 2)
    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    @Column(name = "metodoPago")
    private MetodoPago metodoPago;

    public Operacion() {}

    public enum TipoOperacion { SALON, DELIVERY, RECOJO }
    public enum EstadoOperacion { ABIERTA, PAGADA, ANULADA }

    public Integer getIdOperacion() { return idOperacion; }
    public void setIdOperacion(Integer v) { idOperacion = v; }
    public Sede getSede() { return sede; }
    public void setSede(Sede v) { sede = v; }
    public Integer getIdCliente() { return idCliente; }
    public void setIdCliente(Integer v) { idCliente = v; }
    public Integer getIdEmpleado() { return idEmpleado; }
    public void setIdEmpleado(Integer v) { idEmpleado = v; }
    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String v) { nombreCliente = v; }
    public TipoOperacion getTipoOperacion() { return tipoOperacion; }
    public void setTipoOperacion(TipoOperacion v) { tipoOperacion = v; }
    public EstadoOperacion getEstadoOperacion() { return estadoOperacion; }
    public void setEstadoOperacion(EstadoOperacion v) { estadoOperacion = v; }
    public Date getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(Date v) { fechaCreacion = v; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal v) { total = v; }
    public MetodoPago getMetodoPago() { return metodoPago; }
    public void setMetodoPago(MetodoPago v) { metodoPago = v; }
}
