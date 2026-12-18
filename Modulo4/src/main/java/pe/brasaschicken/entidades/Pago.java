package pe.brasaschicken.entidades;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.*;

@Entity
@Table(name = "pago")
public class Pago implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idPago")
    private Integer idPago;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idOperacion")
    private Operacion operacion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idSesionCaja")
    private SesionCaja sesionCaja;

    @Column(name = "fecha")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fecha;

    @Enumerated(EnumType.STRING)
    @Column(name = "metodoPago")
    private MetodoPago metodoPago;

    @Column(name = "total", precision = 10, scale = 2)
    private BigDecimal total;

    @Column(name = "montoRecibido", precision = 10, scale = 2)
    private BigDecimal montoRecibido;

    @Column(name = "codigoTransaccion", length = 6)
    private String codigoTransaccion;

    @Column(name = "capturaPago", length = 255)
    private String capturaPago;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado")
    private EstadoPago estado;

    public enum EstadoPago { COBRADO, ANULADO }

    public Pago() {}

    public Integer getIdPago() { return idPago; }
    public void setIdPago(Integer v) { idPago = v; }
    public Operacion getOperacion() { return operacion; }
    public void setOperacion(Operacion v) { operacion = v; }
    public SesionCaja getSesionCaja() { return sesionCaja; }
    public void setSesionCaja(SesionCaja v) { sesionCaja = v; }
    public Date getFecha() { return fecha; }
    public void setFecha(Date v) { fecha = v; }
    public MetodoPago getMetodoPago() { return metodoPago; }
    public void setMetodoPago(MetodoPago v) { metodoPago = v; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal v) { total = v; }
    public BigDecimal getMontoRecibido() { return montoRecibido; }
    public void setMontoRecibido(BigDecimal v) { montoRecibido = v; }
    public String getCodigoTransaccion() { return codigoTransaccion; }
    public void setCodigoTransaccion(String v) { codigoTransaccion = v; }
    public String getCapturaPago() { return capturaPago; }
    public void setCapturaPago(String v) { capturaPago = v; }
    public EstadoPago getEstado() { return estado; }
    public void setEstado(EstadoPago v) { estado = v; }
}
